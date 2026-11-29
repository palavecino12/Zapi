package com.zapi.backend;

import com.zapi.backend.entity.Payment;
import com.zapi.backend.entity.Product;
import com.zapi.backend.entity.Role;
import com.zapi.backend.entity.Sale;
import com.zapi.backend.entity.SaleItem;
import com.zapi.backend.entity.SaleStatus;
import com.zapi.backend.entity.User;
import com.zapi.backend.integration.mercadopago.MercadoPagoClient;
import com.zapi.backend.repository.PaymentRepository;
import com.zapi.backend.repository.ProductRepository;
import com.zapi.backend.repository.SaleItemRepository;
import com.zapi.backend.repository.SaleRepository;
import com.zapi.backend.repository.UserRepository;
import com.zapi.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Base de los tests de integración.
 *
 *  - Levanta la aplicación completa (@SpringBootTest) con una base H2 en memoria (perfil "test").
 *  - MockMvc permite hacer peticiones HTTP a los controllers sin levantar un servidor real,
 *    pasando por los filtros de seguridad, validaciones y el manejo de errores.
 *  - Mercado Pago se reemplaza por un mock (@MockitoBean): los tests NUNCA llaman a la API real.
 *  - El reloj está fijo en 20/11/2026 12:00 hora de Argentina (15:00 UTC), un viernes.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(IntegrationTestSupport.FixedClockConfig.class)
public abstract class IntegrationTestSupport {

    /** "Ahora" en los tests: viernes 20/11/2026 15:00 UTC = 12:00 en Argentina. */
    public static final Instant NOW = Instant.parse("2026-11-20T15:00:00Z");

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected MercadoPagoClient mercadoPagoClient;

    @Autowired
    protected ProductRepository productRepository;
    @Autowired
    protected SaleRepository saleRepository;
    @Autowired
    protected SaleItemRepository saleItemRepository;
    @Autowired
    protected PaymentRepository paymentRepository;
    @Autowired
    protected UserRepository userRepository;
    @Autowired
    protected PasswordEncoder passwordEncoder;
    @Autowired
    protected JwtService jwtService;

    /** Cada test arranca con la base vacía (se borra respetando las claves foráneas). */
    @BeforeEach
    void cleanDatabase() {
        paymentRepository.deleteAll();
        saleItemRepository.deleteAll();
        saleRepository.deleteAll();
        productRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ---------- Helpers para crear datos de prueba ----------

    protected User createUser(String username, String password, Role role, boolean active) {
        User user = new User(username, passwordEncoder.encode(password), role);
        user.setIsActive(active);
        return userRepository.save(user);
    }

    protected String adminToken() {
        User admin = userRepository.findByUsername("admin")
                .orElseGet(() -> createUser("admin", "admin12345", Role.ADMIN, true));
        return "Bearer " + jwtService.generateToken(admin.getId(), Role.ADMIN);
    }

    protected String employeeToken() {
        User employee = userRepository.findByUsername("empleado")
                .orElseGet(() -> createUser("empleado", "empleado123", Role.EMPLOYEE, true));
        return "Bearer " + jwtService.generateToken(employee.getId(), Role.EMPLOYEE);
    }

    protected Product createProduct(String code, String name, String price, int stock, String category, boolean active) {
        Product product = new Product(code, name, new BigDecimal(price), stock, category);
        product.setIsActive(active);
        return productRepository.save(product);
    }

    /**
     * Crea una venta con fecha de creación en UTC (formato "2026-11-20T15:00:00").
     * Si el estado es PAID también crea su Payment con la misma fecha.
     */
    protected Sale createSale(SaleStatus status, String createdAtUtc, Object... productAndQuantity) {
        Sale sale = new Sale(BigDecimal.ZERO);
        sale.setStatus(status);
        sale.setCreatedAt(LocalDateTime.parse(createdAtUtc));

        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < productAndQuantity.length; i += 2) {
            Product product = (Product) productAndQuantity[i];
            int quantity = (Integer) productAndQuantity[i + 1];
            sale.addItem(new SaleItem(product, quantity, product.getPrice()));
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        }
        sale.setTotal(total);
        Sale saved = saleRepository.save(sale);

        if (status == SaleStatus.PAID) {
            Payment payment = new Payment("mp-" + saved.getId(), total, "account_money", saved);
            payment.setCreatedAt(LocalDateTime.parse(createdAtUtc));
            paymentRepository.save(payment);
        }
        return saved;
    }
}

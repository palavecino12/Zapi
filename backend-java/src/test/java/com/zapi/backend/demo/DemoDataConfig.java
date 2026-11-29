package com.zapi.backend.demo;

import com.zapi.backend.entity.Payment;
import com.zapi.backend.entity.Product;
import com.zapi.backend.entity.Role;
import com.zapi.backend.entity.Sale;
import com.zapi.backend.entity.SaleItem;
import com.zapi.backend.entity.SaleStatus;
import com.zapi.backend.entity.User;
import com.zapi.backend.repository.PaymentRepository;
import com.zapi.backend.repository.ProductRepository;
import com.zapi.backend.repository.SaleRepository;
import com.zapi.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Carga datos de demostración en la base H2 al iniciar TestBackendJavaApplication.
 *
 * Usuario de demo: admin / admin12345  (solo existe en esta base en memoria).
 * Productos de 4 categorías y ventas de todo el año hasta hoy (con semilla fija, así los
 * números son siempre los mismos y se pueden usar en la exposición).
 */
@TestConfiguration(proxyBeanMethods = false)
public class DemoDataConfig {

    private static final Logger log = LoggerFactory.getLogger(DemoDataConfig.class);
    private static final ZoneId ARGENTINA = ZoneId.of("America/Argentina/Mendoza");

    @Bean
    ApplicationRunner demoData(UserRepository users,
                               ProductRepository products,
                               SaleRepository sales,
                               PaymentRepository payments,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (users.count() > 0) {
                return;
            }

            users.save(new User("admin", passwordEncoder.encode("admin12345"), Role.ADMIN));
            users.save(new User("empleado", passwordEncoder.encode("empleado123"), Role.EMPLOYEE));

            List<Product> catalog = products.saveAll(List.of(
                    new Product("7790895000997", "Coca Cola 500ml", new BigDecimal("1800"), 40, "Bebidas"),
                    new Product("7790895001109", "Sprite 500ml", new BigDecimal("1700"), 25, "Bebidas"),
                    new Product("7798062540017", "Agua mineral 500ml", new BigDecimal("1100"), 4, "Bebidas"),
                    new Product("7790040133488", "Alfajor Jorgito", new BigDecimal("900"), 60, "Golosinas"),
                    new Product("7790580660000", "Chicle Beldent", new BigDecimal("600"), 0, "Golosinas"),
                    new Product("7790060023653", "Turrón Misky", new BigDecimal("450"), 35, "Golosinas"),
                    new Product("7790310984529", "Papas Lays 85g", new BigDecimal("2300"), 18, "Snacks"),
                    new Product("7790310001234", "Palitos salados", new BigDecimal("1500"), 3, "Snacks"),
                    new Product("7792170007561", "Galletitas Oreo", new BigDecimal("1900"), 22, "Snacks"),
                    new Product("7791234000011", "Sándwich de miga", new BigDecimal("2800"), 12, "Comidas"),
                    new Product("7791234000028", "Medialuna", new BigDecimal("700"), 0, "Comidas"),
                    new Product("7791234000035", "Café con leche", new BigDecimal("1600"), 50, "Comidas")
            ));

            Product hidden = new Product("7790000000000", "Producto discontinuado", new BigDecimal("500"), 0, "Golosinas");
            hidden.setIsActive(false);
            products.save(hidden);

            Random random = new Random(42);
            LocalDate today = LocalDate.now(ARGENTINA);
            LocalDate firstDay = today.withDayOfYear(1);
            String[] methods = {"account_money", "visa", "debmaster", "master"};
            int created = 0;

            for (LocalDate day = firstDay; !day.isAfter(today); day = day.plusDays(1)) {
                // Más movimiento en los últimos 60 días para que semana y mes tengan datos.
                boolean recent = day.isAfter(today.minusDays(60));
                int salesOfDay = recent ? random.nextInt(7) : (random.nextInt(4) == 0 ? 1 + random.nextInt(2) : 0);
                // Los fines de semana la universidad tiene menos gente.
                if (day.getDayOfWeek().getValue() >= 6) {
                    salesOfDay = salesOfDay / 3;
                }

                for (int i = 0; i < salesOfDay; i++) {
                    LocalTime time = LocalTime.of(8 + random.nextInt(13), random.nextInt(60));
                    if (day.equals(today) && time.isAfter(LocalTime.now(ARGENTINA))) {
                        time = LocalTime.now(ARGENTINA).minusMinutes(1 + random.nextInt(30));
                    }
                    LocalDateTime createdAtUtc = day.atTime(time).atZone(ARGENTINA)
                            .withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();

                    int roll = random.nextInt(100);
                    SaleStatus status = roll < 85 ? SaleStatus.PAID
                            : roll < 92 ? SaleStatus.PENDING
                            : roll < 97 ? SaleStatus.CANCELLED
                            : SaleStatus.EXPIRED;

                    Sale sale = new Sale(BigDecimal.ZERO);
                    sale.setStatus(status);
                    sale.setCreatedAt(createdAtUtc);

                    BigDecimal total = BigDecimal.ZERO;
                    List<Product> chosen = new ArrayList<>();
                    int itemCount = 1 + random.nextInt(3);
                    while (chosen.size() < itemCount) {
                        Product product = catalog.get(random.nextInt(catalog.size()));
                        if (!chosen.contains(product)) {
                            chosen.add(product);
                        }
                    }
                    for (Product product : chosen) {
                        int quantity = 1 + random.nextInt(3);
                        sale.addItem(new SaleItem(product, quantity, product.getPrice()));
                        total = total.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
                    }
                    sale.setTotal(total);
                    Sale saved = sales.save(sale);

                    if (status == SaleStatus.PAID) {
                        Payment payment = new Payment("demo-" + saved.getId(), total,
                                methods[random.nextInt(methods.length)], saved);
                        payment.setCreatedAt(createdAtUtc.plusMinutes(1));
                        payments.save(payment);
                    }
                    created++;
                }
            }

            log.info("Datos de demo cargados: {} productos, {} ventas. Usuario demo: admin", catalog.size() + 1, created);
        };
    }
}

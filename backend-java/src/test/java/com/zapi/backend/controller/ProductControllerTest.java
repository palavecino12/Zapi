package com.zapi.backend.controller;

import com.zapi.backend.IntegrationTestSupport;
import com.zapi.backend.entity.Product;
import com.zapi.backend.entity.SaleStatus;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * CRUD de productos, ocultar/restaurar, stock y revisión de stock físico.
 */
class ProductControllerTest extends IntegrationTestSupport {

    // ---------------- Cliente ----------------

    @Test
    void listaPublicaSoloMuestraProductosActivosConStock() throws Exception {
        createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        createProduct("222", "Agotado", "900", 0, "Golosinas", true);
        createProduct("333", "Oculto", "800", 5, "Golosinas", false);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("111"))
                .andExpect(jsonPath("$[0].price").value(1500))
                .andExpect(jsonPath("$[0].isActive").value(true))
                .andExpect(jsonPath("$[0].createdAt", endsWith("Z")));
    }

    @Test
    void buscarPorCodigoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Este producto no pertenece al negocio."));
    }

    @Test
    void buscarProductoOcultoPorCodigoDevuelve404() throws Exception {
        createProduct("333", "Oculto", "800", 5, "Golosinas", false);

        mockMvc.perform(get("/api/products/333"))
                .andExpect(status().isNotFound());
    }

    // ---------------- Administrador ----------------

    @Test
    void crearProductoDevuelve201() throws Exception {
        mockMvc.perform(post("/api/products")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "product": { "code": "7790001", "name": "Alfajor", "price": 900, "stock": 20, "category": "Golosinas" } }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Producto creado con éxito"))
                .andExpect(jsonPath("$.product.code").value("7790001"))
                .andExpect(jsonPath("$.product.isActive").value(true))
                .andExpect(jsonPath("$.product.id").isNumber());

        assertThat(productRepository.findByCode("7790001")).isPresent();
    }

    @Test
    void crearProductoSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "product": { "code": "1", "name": "A", "price": 1, "stock": 1, "category": "B" } }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("No autorizado"));
    }

    @Test
    void crearProductoConCodigoRepetidoDevuelve409() throws Exception {
        createProduct("111", "Coca Cola", "1500", 10, "Bebidas", false);

        mockMvc.perform(post("/api/products")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "product": { "code": "111", "name": "Otro", "price": 100, "stock": 1, "category": "Bebidas" } }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("El producto ya existe"));
    }

    @Test
    void crearProductoConPrecioInvalidoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/products")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "product": { "code": "1", "name": "A", "price": 0, "stock": 1, "category": "B" } }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El precio debe ser mayor a 0"));
    }

    @Test
    void crearProductoConJsonMalFormadoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/products")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ esto no es json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listarTodosEInactivos() throws Exception {
        createProduct("111", "Activo", "1500", 10, "Bebidas", true);
        createProduct("222", "Oculto", "900", 0, "Golosinas", false);

        mockMvc.perform(get("/api/products/all").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/products/inactive").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("222"));
    }

    @Test
    void editarProductoCambiaNombreYPrecio() throws Exception {
        createProduct("111", "Coca", "1500", 10, "Bebidas", true);

        mockMvc.perform(put("/api/products/111")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Coca Cola 500ml", "price": 1800.50 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Producto editado con éxito"))
                .andExpect(jsonPath("$.product.name").value("Coca Cola 500ml"))
                .andExpect(jsonPath("$.product.price").value(1800.50));
    }

    @Test
    void editarProductoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(put("/api/products/nada")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "X", "price": 10 }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("El producto no existe."));
    }

    @Test
    void ocultarYRestaurarProducto() throws Exception {
        createProduct("111", "Coca", "1500", 10, "Bebidas", true);

        mockMvc.perform(patch("/api/products/111").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Producto ocultado correctamente"))
                .andExpect(jsonPath("$.product.isActive").value(false));

        // Ya está oculto: ocultarlo de nuevo da 404
        mockMvc.perform(patch("/api/products/111").header("Authorization", adminToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("El producto no existe"));

        mockMvc.perform(patch("/api/products/111/restore").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Producto recuperado correctamente"))
                .andExpect(jsonPath("$.product.isActive").value(true));

        // Ya está activo: restaurarlo de nuevo da 404
        mockMvc.perform(patch("/api/products/111/restore").header("Authorization", adminToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("El producto no existe o ya está activo."));
    }

    @Test
    void eliminarProductoConVentasDevuelve409() throws Exception {
        Product product = createProduct("111", "Coca", "1500", 10, "Bebidas", true);
        createSale(SaleStatus.PAID, "2026-11-20T13:00:00", product, 1);

        mockMvc.perform(delete("/api/products/" + product.getId()).header("Authorization", adminToken()))
                .andExpect(status().isConflict());
    }

    @Test
    void eliminarProductoSinVentas() throws Exception {
        Product product = createProduct("111", "Coca", "1500", 10, "Bebidas", true);

        mockMvc.perform(delete("/api/products/" + product.getId()).header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Producto eliminado correctamente"));

        assertThat(productRepository.findById(product.getId())).isEmpty();
    }

    // ---------------- Stock ----------------

    @Test
    void sumarStock() throws Exception {
        createProduct("111", "Coca", "1500", 10, "Bebidas", true);

        mockMvc.perform(patch("/api/products/111/stock")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "quantity": 5 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Stock actualizado correctamente"))
                .andExpect(jsonPath("$.product.stock").value(15));
    }

    @Test
    void sumarStockConCantidadCeroDevuelve400() throws Exception {
        createProduct("111", "Coca", "1500", 10, "Bebidas", true);

        mockMvc.perform(patch("/api/products/111/stock")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "quantity": 0 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La cantidad debe ser mayor a 0"));
    }

    @Test
    void sumarStockAProductoInactivoDevuelve409() throws Exception {
        createProduct("111", "Coca", "1500", 10, "Bebidas", false);

        mockMvc.perform(patch("/api/products/111/stock")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "quantity": 3 }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("No se puede agregar stock a un producto inactivo."));
    }

    @Test
    void revisionDeStockCalculaDiferenciasYActualiza() throws Exception {
        createProduct("111", "Coca", "1500", 10, "Bebidas", true);
        createProduct("222", "Alfajor", "900", 5, "Golosinas", true);
        createProduct("333", "Agua", "700", 3, "Bebidas", true);

        mockMvc.perform(post("/api/products/review-stock")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "products": [
                                    { "code": "111", "physicalStock": 10 },
                                    { "code": "222", "physicalStock": 2 },
                                    { "code": "333", "physicalStock": 7 }
                                ] }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Revisión de stock completada."))
                .andExpect(jsonPath("$.results[0].status").value("correct"))
                .andExpect(jsonPath("$.results[1].status").value("missing"))
                .andExpect(jsonPath("$.results[1].difference").value(3))
                .andExpect(jsonPath("$.results[2].status").value("surplus"))
                .andExpect(jsonPath("$.results[2].product.name").value("Agua"));

        assertThat(productRepository.findByCode("222").orElseThrow().getStock()).isEqualTo(2);
        assertThat(productRepository.findByCode("333").orElseThrow().getStock()).isEqualTo(7);
    }

    @Test
    void revisionDeStockConCodigosRepetidosDevuelve400() throws Exception {
        createProduct("111", "Coca", "1500", 10, "Bebidas", true);

        mockMvc.perform(post("/api/products/review-stock")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "products": [ { "code": "111", "physicalStock": 1 }, { "code": "111", "physicalStock": 2 } ] }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("No puedes enviar productos repetidos."));
    }

    @Test
    void revisionDeStockConProductoInexistenteNoModificaNada() throws Exception {
        createProduct("111", "Coca", "1500", 10, "Bebidas", true);

        mockMvc.perform(post("/api/products/review-stock")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "products": [ { "code": "111", "physicalStock": 1 }, { "code": "nada", "physicalStock": 2 } ] }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Uno o más productos no existen o están inactivos."));

        assertThat(productRepository.findByCode("111").orElseThrow().getStock()).isEqualTo(10);
    }

    @Test
    void revisionDeStockConStockNegativoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/products/review-stock")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "products": [ { "code": "111", "physicalStock": -1 } ] }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El stock no puede ser negativo"));
    }
}

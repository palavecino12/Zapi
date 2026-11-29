-- =====================================================================
-- Datos de prueba para el backend Java de Zapi (MySQL).
--
-- USAR SOLO EN UNA BASE DE DESARROLLO / PRUEBAS, NUNCA EN PRODUCCIÓN.
-- Requiere la estructura creada por las migraciones de Prisma.
-- Las fechas son relativas al momento de ejecución y están en UTC (igual que Prisma),
-- así las estadísticas de "hoy", "7 días", "mes" y "año" siempre tienen datos.
--
-- Los usuarios NO se crean acá: usar el comando create-admin (ver docs/04-pruebas.md).
-- =====================================================================

-- ---------- Productos ----------
-- Códigos con prefijo 999 para no chocar con productos reales.
INSERT INTO Product (code, name, price, stock, createdAt, category, isActive) VALUES
('9990000000011', 'Coca Cola 500ml (prueba)',     1800.00, 40, UTC_TIMESTAMP(3), 'Bebidas',   true),
('9990000000028', 'Agua mineral 500ml (prueba)',  1100.00,  4, UTC_TIMESTAMP(3), 'Bebidas',   true),  -- stock bajo
('9990000000035', 'Alfajor (prueba)',              900.00, 60, UTC_TIMESTAMP(3), 'Golosinas', true),
('9990000000042', 'Chicle (prueba)',               600.00,  0, UTC_TIMESTAMP(3), 'Golosinas', true),  -- agotado
('9990000000059', 'Papas fritas (prueba)',        2300.00, 18, UTC_TIMESTAMP(3), 'Snacks',    true),
('9990000000066', 'Sándwich de miga (prueba)',    2800.00, 12, UTC_TIMESTAMP(3), 'Comidas',   true),
('9990000000073', 'Producto oculto (prueba)',      500.00,  0, UTC_TIMESTAMP(3), 'Golosinas', false); -- oculto

SET @coca    = (SELECT id FROM Product WHERE code = '9990000000011');
SET @agua    = (SELECT id FROM Product WHERE code = '9990000000028');
SET @alfajor = (SELECT id FROM Product WHERE code = '9990000000035');
SET @papas   = (SELECT id FROM Product WHERE code = '9990000000059');
SET @sandw   = (SELECT id FROM Product WHERE code = '9990000000066');

-- ---------- Ventas ----------
-- Procedimiento auxiliar: crea una venta con UN producto y, si está pagada, su Payment.
DROP PROCEDURE IF EXISTS zapi_seed_sale;
DELIMITER //
CREATE PROCEDURE zapi_seed_sale(IN p_status VARCHAR(10), IN p_days_ago INT, IN p_hour INT,
                                IN p_product INT, IN p_quantity INT)
BEGIN
    DECLARE v_price DECIMAL(10,2);
    DECLARE v_created DATETIME(3);
    DECLARE v_sale INT;

    SELECT price INTO v_price FROM Product WHERE id = p_product;
    -- p_hour es la hora de Argentina; en UTC son 3 horas más.
    SET v_created = TIMESTAMP(DATE(UTC_TIMESTAMP() - INTERVAL 3 HOUR) - INTERVAL p_days_ago DAY,
                              MAKETIME(p_hour, 15, 0)) + INTERVAL 3 HOUR;

    INSERT INTO Sale (total, status, createdAt) VALUES (v_price * p_quantity, p_status, v_created);
    SET v_sale = LAST_INSERT_ID();

    INSERT INTO SaleItem (quantity, priceAtSale, saleId, productId) VALUES (p_quantity, v_price, v_sale, p_product);

    IF p_status = 'PAID' THEN
        INSERT INTO Payment (providerPaymentId, amount, paymentMethod, saleId, createdAt)
        VALUES (CONCAT('seed-', v_sale), v_price * p_quantity, 'account_money', v_sale, v_created + INTERVAL 1 MINUTE);
    END IF;
END //
DELIMITER ;

-- Hoy (si se ejecuta muy temprano, la hora puede quedar en el futuro: no afecta las pruebas)
CALL zapi_seed_sale('PAID',      0,  9, @coca,    2);
CALL zapi_seed_sale('PAID',      0, 10, @alfajor, 3);
CALL zapi_seed_sale('PENDING',   0, 11, @papas,   1);
-- Últimos 7 días
CALL zapi_seed_sale('PAID',      1, 18, @sandw,   1);
CALL zapi_seed_sale('PAID',      1, 22, @agua,    2);   -- 22 hs AR = 01 hs UTC del día siguiente (borde de zona horaria)
CALL zapi_seed_sale('CANCELLED', 2, 12, @coca,    1);
CALL zapi_seed_sale('PAID',      3, 13, @papas,   2);
CALL zapi_seed_sale('PAID',      5,  8, @alfajor, 5);
CALL zapi_seed_sale('EXPIRED',   6, 16, @sandw,   1);
-- Resto del mes / año
CALL zapi_seed_sale('PAID',     12, 12, @coca,    4);
CALL zapi_seed_sale('PAID',     20, 15, @sandw,   3);
CALL zapi_seed_sale('PAID',     45, 11, @papas,   2);
CALL zapi_seed_sale('PAID',     90, 10, @alfajor, 6);
CALL zapi_seed_sale('PAID',    150, 17, @coca,    3);

DROP PROCEDURE zapi_seed_sale;

-- ---------- Para borrar estos datos ----------
-- DELETE p FROM Payment p JOIN Sale s ON s.id = p.saleId JOIN SaleItem i ON i.saleId = s.id JOIN Product pr ON pr.id = i.productId WHERE pr.code LIKE '999%';
-- DELETE i, s FROM SaleItem i JOIN Sale s ON s.id = i.saleId JOIN Product pr ON pr.id = i.productId WHERE pr.code LIKE '999%';
-- DELETE FROM Product WHERE code LIKE '999%';

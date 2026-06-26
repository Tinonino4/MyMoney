-- V5__Refactor_Categories_Taxonomy.sql
-- Refactorización completa de la taxonomía de categorías a una estructura de 4 pilares:
-- 👦 Nico, 👤 Personal Tino, 🏡 Conjunto, 💰 Ingresos / 🔄 Traspasos
-- Reclasifica los 564 movimientos existentes según la cuenta bancaria de origen.

DO $$
DECLARE
    v_user_id UUID;
    v_santander_id UUID := 'd208db23-95c7-4d85-82c8-2146487d2a8d';
    v_ing_id UUID := '79fdd141-d662-4216-848b-0b0a864c8f61';
BEGIN
    -- 1. Obtener el ID del usuario principal
    SELECT id INTO v_user_id FROM users WHERE email = 'prueba@mymoney.com';
    IF v_user_id IS NULL THEN
        RAISE NOTICE 'Usuario prueba@mymoney.com no encontrado. La migración se aplicará a todos los usuarios.';
        SELECT id INTO v_user_id FROM users LIMIT 1;
    END IF;

    IF v_user_id IS NOT NULL THEN
        RAISE NOTICE 'Iniciando migración de categorías para el usuario: %', v_user_id;

        -- 2. Insertar Categorías Padre (Pilares)
        -- Pilar 1: Nico
        INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon)
        VALUES ('c1000000-0000-0000-0000-000000000001', v_user_id, NULL, '👦 Nico', 'expense', '#4F46E5', '👦')
        ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, color_hex = EXCLUDED.color_hex, icon = EXCLUDED.icon;

        -- Pilar 2: Personal Tino
        INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon)
        VALUES ('c2000000-0000-0000-0000-000000000001', v_user_id, NULL, '👤 Personal Tino', 'expense', '#06B6D4', '👤')
        ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, color_hex = EXCLUDED.color_hex, icon = EXCLUDED.icon;

        -- Pilar 3: Conjunto
        INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon)
        VALUES ('c3000000-0000-0000-0000-000000000001', v_user_id, NULL, '🏡 Conjunto', 'expense', '#10B981', '🏡')
        ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, color_hex = EXCLUDED.color_hex, icon = EXCLUDED.icon;

        -- Pilar 4: Ingresos
        INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon)
        VALUES ('c4000000-0000-0000-0000-000000000001', v_user_id, NULL, '💰 Ingresos', 'income', '#F59E0B', '💰')
        ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, color_hex = EXCLUDED.color_hex, icon = EXCLUDED.icon;

        -- Pilar 5: Traspasos
        INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon)
        VALUES ('c5000000-0000-0000-0000-000000000001', v_user_id, NULL, '🔄 Traspasos', 'transfer', '#6B7280', '🔄')
        ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, color_hex = EXCLUDED.color_hex, icon = EXCLUDED.icon;


        -- 3. Insertar Subcategorías
        -- Subcategorías de 👦 Nico
        INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon) VALUES
            ('c1000000-0000-0000-0000-000000000011', v_user_id, 'c1000000-0000-0000-0000-000000000001', '📚 Colegio y Educación', 'expense', '#4F46E5', '📚'),
            ('c1000000-0000-0000-0000-000000000012', v_user_id, 'c1000000-0000-0000-0000-000000000001', '👕 Ropa y Calzado', 'expense', '#4F46E5', '👕'),
            ('c1000000-0000-0000-0000-000000000013', v_user_id, 'c1000000-0000-0000-0000-000000000001', '🧸 Juguetes y Ocio', 'expense', '#4F46E5', '🧸'),
            ('c1000000-0000-0000-0000-000000000014', v_user_id, 'c1000000-0000-0000-0000-000000000001', '💊 Salud Infantil', 'expense', '#4F46E5', '💊')
        ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, parent_id = EXCLUDED.parent_id, color_hex = EXCLUDED.color_hex, icon = EXCLUDED.icon;

        -- Subcategorías de 👤 Personal Tino
        INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon) VALUES
            ('c2000000-0000-0000-0000-000000000011', v_user_id, 'c2000000-0000-0000-0000-000000000001', '🎬 Ocio y Hobbies', 'expense', '#06B6D4', '🎬'),
            ('c2000000-0000-0000-0000-000000000012', v_user_id, 'c2000000-0000-0000-0000-000000000001', '🍽️ Restaurantes y Cafés', 'expense', '#06B6D4', '🍽️'),
            ('c2000000-0000-0000-0000-000000000013', v_user_id, 'c2000000-0000-0000-0000-000000000001', '🎓 Formación y Desarrollo', 'expense', '#06B6D4', '🎓'),
            ('c2000000-0000-0000-0000-000000000014', v_user_id, 'c2000000-0000-0000-0000-000000000001', '👕 Ropa y Cuidado', 'expense', '#06B6D4', '👕'),
            ('c2000000-0000-0000-0000-000000000015', v_user_id, 'c2000000-0000-0000-0000-000000000001', '🛍️ Compras Personales', 'expense', '#06B6D4', '🛍️'),
            ('c2000000-0000-0000-0000-000000000099', v_user_id, 'c2000000-0000-0000-0000-000000000001', '❓ Otros Gastos', 'expense', '#06B6D4', '❓')
        ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, parent_id = EXCLUDED.parent_id, color_hex = EXCLUDED.color_hex, icon = EXCLUDED.icon;

        -- Subcategorías de 🏡 Conjunto
        INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon) VALUES
            ('c3000000-0000-0000-0000-000000000011', v_user_id, 'c3000000-0000-0000-0000-000000000001', '🛒 Supermercado y Despensa', 'expense', '#10B981', '🛒'),
            ('c3000000-0000-0000-0000-000000000012', v_user_id, 'c3000000-0000-0000-0000-000000000001', '🍽️ Restaurantes en Familia', 'expense', '#10B981', '🍽️'),
            ('c3000000-0000-0000-0000-000000000013', v_user_id, 'c3000000-0000-0000-0000-000000000001', '🏠 Vivienda (Hipoteca/Alquiler)', 'expense', '#10B981', '🏠'),
            ('c3000000-0000-0000-0000-000000000014', v_user_id, 'c3000000-0000-0000-0000-000000000001', '🔌 Suministros', 'expense', '#10B981', '🔌'),
            ('c3000000-0000-0000-0000-000000000015', v_user_id, 'c3000000-0000-0000-0000-000000000001', '🚗 Vehículo y Transporte', 'expense', '#10B981', '🚗'),
            ('c3000000-0000-0000-0000-000000000016', v_user_id, 'c3000000-0000-0000-0000-000000000001', '🏛️ Seguros e Impuestos', 'expense', '#10B981', '🏛️'),
            ('c3000000-0000-0000-0000-000000000017', v_user_id, 'c3000000-0000-0000-0000-000000000001', '🛍️ Compras Compartidas', 'expense', '#10B981', '🛍️'),
            ('c3000000-0000-0000-0000-000000000018', v_user_id, 'c3000000-0000-0000-0000-000000000001', '👕 Ropa y Calzado', 'expense', '#10B981', '👕'),
            ('c3000000-0000-0000-0000-000000000099', v_user_id, 'c3000000-0000-0000-0000-000000000001', '❓ Otros Gastos', 'expense', '#10B981', '❓')
        ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, parent_id = EXCLUDED.parent_id, color_hex = EXCLUDED.color_hex, icon = EXCLUDED.icon;

        -- Subcategorías de 💰 Ingresos
        INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon) VALUES
            ('c4000000-0000-0000-0000-000000000011', v_user_id, 'c4000000-0000-0000-0000-000000000001', '💼 Nómina y Salario', 'income', '#F59E0B', '💼'),
            ('c4000000-0000-0000-0000-000000000012', v_user_id, 'c4000000-0000-0000-0000-000000000001', '📈 Otros Ingresos', 'income', '#F59E0B', '📈')
        ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, parent_id = EXCLUDED.parent_id, color_hex = EXCLUDED.color_hex, icon = EXCLUDED.icon;

        -- Subcategorías de 🔄 Traspasos
        INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon) VALUES
            ('c5000000-0000-0000-0000-000000000011', v_user_id, 'c5000000-0000-0000-0000-000000000001', '🐷 Ahorro', 'transfer', '#6B7280', '🐷'),
            ('c5000000-0000-0000-0000-000000000012', v_user_id, 'c5000000-0000-0000-0000-000000000001', '📈 Inversiones', 'transfer', '#6B7280', '📈'),
            ('c5000000-0000-0000-0000-000000000013', v_user_id, 'c5000000-0000-0000-0000-000000000001', '🔄 Transferencias Propias', 'transfer', '#6B7280', '🔄')
        ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, parent_id = EXCLUDED.parent_id, color_hex = EXCLUDED.color_hex, icon = EXCLUDED.icon;


        -- 4. Reclasificación de Transacciones
        -- Alimentación -> Supermercado y Despensa
        UPDATE transactions
        SET category_id = 'c3000000-0000-0000-0000-000000000011'
        WHERE category_id IN (SELECT id FROM categories WHERE name = '🛒 Alimentación' AND user_id = v_user_id);

        -- Restaurantes y Comida
        -- Santander -> Restaurantes y Cafés
        UPDATE transactions
        SET category_id = 'c2000000-0000-0000-0000-000000000012'
        WHERE category_id IN (SELECT id FROM categories WHERE name = '🍽️ Restaurantes y Comida' AND user_id = v_user_id)
          AND account_id = v_santander_id;

        -- ING -> Restaurantes en Familia
        UPDATE transactions
        SET category_id = 'c3000000-0000-0000-0000-000000000012'
        WHERE category_id IN (SELECT id FROM categories WHERE name = '🍽️ Restaurantes y Comida' AND user_id = v_user_id)
          AND account_id = v_ing_id;

        -- Ropa
        -- Santander -> Ropa y Cuidado (Personal)
        UPDATE transactions
        SET category_id = 'c2000000-0000-0000-0000-000000000014'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('👗 Ropa', 'Ropa') AND (parent_id IS NULL OR parent_id NOT IN (SELECT id FROM categories WHERE name = 'Niño')) AND user_id = v_user_id)
          AND account_id = v_santander_id;

        -- ING -> Ropa y Calzado (Conjunto)
        UPDATE transactions
        SET category_id = 'c3000000-0000-0000-0000-000000000018'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('👗 Ropa', 'Ropa') AND (parent_id IS NULL OR parent_id NOT IN (SELECT id FROM categories WHERE name = 'Niño')) AND user_id = v_user_id)
          AND account_id = v_ing_id;

        -- Compras / Compras Online / Amazon
        -- Santander -> Compras Personales
        UPDATE transactions
        SET category_id = 'c2000000-0000-0000-0000-000000000015'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('🛍️ Compras', '🛍️ Compras Online') AND user_id = v_user_id)
          AND account_id = v_santander_id;

        -- ING -> Compras Compartidas
        UPDATE transactions
        SET category_id = 'c3000000-0000-0000-0000-000000000017'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('🛍️ Compras', '🛍️ Compras Online') AND user_id = v_user_id)
          AND account_id = v_ing_id;

        -- Hogar / Préstamo / Hipoteca -> Vivienda (Hipoteca/Alquiler)
        UPDATE transactions
        SET category_id = 'c3000000-0000-0000-0000-000000000013'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('🏠 Hogar', '🏠 Préstamo / Hipoteca') AND user_id = v_user_id);

        -- Suministros / Teléfono -> Suministros (Conjunto)
        UPDATE transactions
        SET category_id = 'c3000000-0000-0000-0000-000000000014'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('🔌 Suministros', '📱 Teléfono') AND user_id = v_user_id);

        -- Transporte / Gasolina -> Vehículo y Transporte
        UPDATE transactions
        SET category_id = 'c3000000-0000-0000-0000-000000000015'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('🚗 Transporte', '⛽ Gasolina') AND user_id = v_user_id);

        -- Seguros / Impuestos / Seguridad Social -> Seguros e Impuestos
        UPDATE transactions
        SET category_id = 'c3000000-0000-0000-0000-000000000016'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('🏛️ Seguros e Impuestos', '🏛️ Seguros', '🏛️ Seguridad Social') AND user_id = v_user_id);

        -- Ocio / Cultura / PayPal / Suscripciones
        -- Santander -> Ocio y Hobbies
        UPDATE transactions
        SET category_id = 'c2000000-0000-0000-0000-000000000011'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('🎬 Ocio y Suscripciones', '🎉 Ocio y Viajes', '📦 PayPal / Suscripciones', '📚 Cultura') AND user_id = v_user_id)
          AND account_id = v_santander_id;

        -- ING -> Otros Gastos Conjuntos
        UPDATE transactions
        SET category_id = 'c3000000-0000-0000-0000-000000000099'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('🎬 Ocio y Suscripciones', '🎉 Ocio y Viajes', '📦 PayPal / Suscripciones', '📚 Cultura') AND user_id = v_user_id)
          AND account_id = v_ing_id;

        -- Nómina -> Nómina y Salario
        UPDATE transactions
        SET category_id = 'c4000000-0000-0000-0000-000000000011'
        WHERE category_id IN (SELECT id FROM categories WHERE name = '💰 Nómina' AND user_id = v_user_id);

        -- Otros Ingresos / Bizum Recibido -> Otros Ingresos
        UPDATE transactions
        SET category_id = 'c4000000-0000-0000-0000-000000000012'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('💚 Otros Ingresos', '💚 Bizum Recibido') AND user_id = v_user_id);

        -- Ahorro -> Ahorro
        UPDATE transactions
        SET category_id = 'c5000000-0000-0000-0000-000000000011'
        WHERE category_id IN (SELECT id FROM categories WHERE name = '🐷 Ahorro' AND user_id = v_user_id);

        -- Inversiones -> Inversiones
        UPDATE transactions
        SET category_id = 'c5000000-0000-0000-0000-000000000012'
        WHERE category_id IN (SELECT id FROM categories WHERE name = '📈 Inversiones' AND user_id = v_user_id);

        -- Transferencias / Traspaso a ING / Transferencia Propia / Traspaso Familiar -> Transferencias Propias
        UPDATE transactions
        SET category_id = 'c5000000-0000-0000-0000-000000000013'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('🔄 Transferencias', '🔄 Traspaso a ING', '🔄 Transferencia Propia', '🔄 Traspaso Familiar') AND user_id = v_user_id);

        -- Bizum Enviado / Otros / Otros Gastos
        -- Santander -> Otros Gastos Tino
        UPDATE transactions
        SET category_id = 'c2000000-0000-0000-0000-000000000099'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('👥 Bizum Enviado', '❓ Otros', '❓ Otros Gastos') AND user_id = v_user_id)
          AND account_id = v_santander_id;

        -- ING -> Otros Gastos Conjuntos
        UPDATE transactions
        SET category_id = 'c3000000-0000-0000-0000-000000000099'
        WHERE category_id IN (SELECT id FROM categories WHERE name IN ('👥 Bizum Enviado', '❓ Otros', '❓ Otros Gastos') AND user_id = v_user_id)
          AND account_id = v_ing_id;

        -- Salud
        -- Santander -> Otros Gastos Tino
        UPDATE transactions
        SET category_id = 'c2000000-0000-0000-0000-000000000099'
        WHERE category_id IN (SELECT id FROM categories WHERE name = '💊 Salud' AND user_id = v_user_id)
          AND account_id = v_santander_id;

        -- ING -> Otros Gastos Conjuntos
        UPDATE transactions
        SET category_id = 'c3000000-0000-0000-0000-000000000099'
        WHERE category_id IN (SELECT id FROM categories WHERE name = '💊 Salud' AND user_id = v_user_id)
          AND account_id = v_ing_id;

        -- Nico / Colegio / Ropa (Niño) / Ocio (Niño)
        -- Colegio -> Colegio y Educación
        UPDATE transactions
        SET category_id = 'c1000000-0000-0000-0000-000000000011'
        WHERE category_id IN (SELECT c.id FROM categories c JOIN categories p ON c.parent_id = p.id WHERE c.name = 'Colegio' AND p.name = 'Niño' AND c.user_id = v_user_id);

        -- Ropa (Niño) -> Ropa y Calzado (Nico)
        UPDATE transactions
        SET category_id = 'c1000000-0000-0000-0000-000000000012'
        WHERE category_id IN (SELECT c.id FROM categories c JOIN categories p ON c.parent_id = p.id WHERE c.name = 'Ropa' AND p.name = 'Niño' AND c.user_id = v_user_id);

        -- Ocio / Juguetes y Ocio (Niño) -> Juguetes y Ocio (Nico)
        UPDATE transactions
        SET category_id = 'c1000000-0000-0000-0000-000000000013'
        WHERE category_id IN (
            SELECT c.id FROM categories c JOIN categories p ON c.parent_id = p.id WHERE c.name IN ('Ocio', 'Juguetes y Ocio') AND p.name = 'Niño' AND c.user_id = v_user_id
        );

        -- Categoría Padre "Niño" en sí misma -> Juguetes y Ocio (Nico)
        UPDATE transactions
        SET category_id = 'c1000000-0000-0000-0000-000000000013'
        WHERE category_id IN (SELECT id FROM categories WHERE name = 'Niño' AND parent_id IS NULL AND user_id = v_user_id);


        -- 5. Purgar Categorías Antiguas
        -- Borrar subcategorías antiguas
        DELETE FROM categories
        WHERE user_id = v_user_id 
          AND id NOT IN (
              'c1000000-0000-0000-0000-000000000001', 'c2000000-0000-0000-0000-000000000001', 'c3000000-0000-0000-0000-000000000001', 'c4000000-0000-0000-0000-000000000001', 'c5000000-0000-0000-0000-000000000001',
              'c1000000-0000-0000-0000-000000000011', 'c1000000-0000-0000-0000-000000000012', 'c1000000-0000-0000-0000-000000000013', 'c1000000-0000-0000-0000-000000000014',
              'c2000000-0000-0000-0000-000000000011', 'c2000000-0000-0000-0000-000000000012', 'c2000000-0000-0000-0000-000000000013', 'c2000000-0000-0000-0000-000000000014', 'c2000000-0000-0000-0000-000000000015', 'c2000000-0000-0000-0000-000000000099',
              'c3000000-0000-0000-0000-000000000011', 'c3000000-0000-0000-0000-000000000012', 'c3000000-0000-0000-0000-000000000013', 'c3000000-0000-0000-0000-000000000014', 'c3000000-0000-0000-0000-000000000015', 'c3000000-0000-0000-0000-000000000016', 'c3000000-0000-0000-0000-000000000017', 'c3000000-0000-0000-0000-000000000018', 'c3000000-0000-0000-0000-000000000099',
              'c4000000-0000-0000-0000-000000000011', 'c4000000-0000-0000-0000-000000000012',
              'c5000000-0000-0000-0000-000000000011', 'c5000000-0000-0000-0000-000000000012', 'c5000000-0000-0000-0000-000000000013'
          );

        RAISE NOTICE 'Migración y limpieza de categorías completada con éxito.';
    END IF;
END $$;

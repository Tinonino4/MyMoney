-- =============================================================================
-- SEED: Categorías personales de usuario
-- Uso: Reemplaza <USER_EMAIL> con tu email de usuario antes de ejecutar.
-- Ejecutar: psql -U mymoney_user -d mymoney_db -f seed_categories.sql
-- =============================================================================

DO $$
DECLARE
    v_user_id     UUID;
    v_vivienda    UUID;
    v_aliment     UUID;
    v_patrimonio  UUID;
BEGIN
    -- 1. Obtener el ID del usuario por email
    SELECT id INTO v_user_id FROM users WHERE email = 'prueba@mymoney.com';

    IF v_user_id IS NULL THEN
        RAISE EXCEPTION 'Usuario no encontrado. Revisa el email en la variable.';
    END IF;

    RAISE NOTICE 'Procesando usuario: %', v_user_id;

    -- 2. Desreferenciar transacciones que usan categorías propias (evita FK error)
    UPDATE transactions
    SET category_id = NULL
    WHERE category_id IN (
        SELECT id FROM categories WHERE user_id = v_user_id
    );

    -- 3. Borrar subcategorías propias del usuario primero (respeta FK entre categorías)
    DELETE FROM categories
    WHERE user_id = v_user_id AND parent_id IS NOT NULL;

    -- 4. Borrar categorías padre propias del usuario
    DELETE FROM categories
    WHERE user_id = v_user_id AND parent_id IS NULL;

    -- 4. Insertar categorías padre
    INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon)
    VALUES (gen_random_uuid(), v_user_id, NULL, 'Vivienda',      'expense',  '#6366f1', '🏠')
    RETURNING id INTO v_vivienda;

    INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon)
    VALUES (gen_random_uuid(), v_user_id, NULL, 'Alimentación',  'expense',  '#f59e0b', '🍲')
    RETURNING id INTO v_aliment;

    INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon)
    VALUES (gen_random_uuid(), v_user_id, NULL, 'Patrimonio',    'transfer', '#10b981', '💰')
    RETURNING id INTO v_patrimonio;

    -- 5. Insertar subcategorías de Vivienda
    INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon) VALUES
        (gen_random_uuid(), v_user_id, v_vivienda, 'Hipoteca',       'expense',  '#6366f1', '🔑'),
        (gen_random_uuid(), v_user_id, v_vivienda, 'Limpieza y SS',  'expense',  '#6366f1', '🧹');

    -- 6. Insertar subcategorías de Alimentación
    INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon) VALUES
        (gen_random_uuid(), v_user_id, v_aliment, 'Supermercado', 'expense', '#f59e0b', '🛒'),
        (gen_random_uuid(), v_user_id, v_aliment, 'Mercado',      'expense', '#f59e0b', '🍎');

    -- 7. Insertar subcategorías de Patrimonio
    INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon) VALUES
        (gen_random_uuid(), v_user_id, v_patrimonio, 'Inversión Mía', 'transfer', '#10b981', '📈'),
        (gen_random_uuid(), v_user_id, v_patrimonio, 'Ahorro Común',  'transfer', '#10b981', '🐷');

    RAISE NOTICE 'Categorías creadas correctamente para usuario %', v_user_id;
END $$;

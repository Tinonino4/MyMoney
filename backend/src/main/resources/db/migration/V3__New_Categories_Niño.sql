-- V3__New_Categories_Niño.sql
-- Inserción de categoría Niño y sus subcategorías

DO $$
DECLARE
    v_user_id UUID;
    v_parent_id UUID;
BEGIN
    -- Obtenemos el usuario por defecto del sistema
    SELECT id INTO v_user_id FROM users WHERE email = 'prueba@mymoney.com';
    
    IF v_user_id IS NOT NULL THEN
        -- 1. Crear categoría Padre: Niño (👦)
        INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon) 
        VALUES (gen_random_uuid(), v_user_id, NULL, 'Niño', 'expense', '#4F46E5', '👦')
        ON CONFLICT DO NOTHING
        RETURNING id INTO v_parent_id;

        -- Si ya existe o se acaba de crear, aseguramos que tenemos el ID
        IF v_parent_id IS NULL THEN
            SELECT id INTO v_parent_id FROM categories WHERE name = 'Niño' AND user_id = v_user_id;
        END IF;

        IF v_parent_id IS NOT NULL THEN
            -- 2. Crear Subcategorías
            INSERT INTO categories (id, user_id, parent_id, name, type, color_hex, icon) VALUES 
                (gen_random_uuid(), v_user_id, v_parent_id, 'Colegio', 'expense', '#4F46E5', '📚'),
                (gen_random_uuid(), v_user_id, v_parent_id, 'Ropa', 'expense', '#4F46E5', '👕'),
                (gen_random_uuid(), v_user_id, v_parent_id, 'Ocio', 'expense', '#4F46E5', '🎬')
            ON CONFLICT DO NOTHING;
        END IF;
    END IF;
END $$;

-- V6__Remove_Emojis_From_Category_Names.sql
-- Elimina los emojis iniciales y sus espacios asociados de la columna name en la tabla categories.
-- Esto permite que el frontend renderice las categorías de manera limpia utilizando la columna 'icon' y 'name' por separado sin duplicidades.

UPDATE categories 
SET name = regexp_replace(name, '^[^a-zA-Z0-9áéíóúÁÉÍÓÚñÑüÜ\s\(\)/-]+\s*', '');

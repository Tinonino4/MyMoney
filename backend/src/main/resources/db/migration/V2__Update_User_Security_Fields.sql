-- V2__Update_User_Security_Fields.sql
-- Actualiza la tabla users para incluir los campos requeridos por Spring Security 7.x

ALTER TABLE users 
ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'USER',
ADD COLUMN enabled BOOLEAN NOT NULL DEFAULT TRUE,
ADD COLUMN account_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
ADD COLUMN account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,
ADD COLUMN credentials_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

-- Aseguramos que created_at no sea nulo si no lo estaba
ALTER TABLE users ALTER COLUMN created_at SET NOT NULL;

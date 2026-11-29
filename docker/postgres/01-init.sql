CREATE EXTENSION IF NOT EXISTS vector WITH SCHEMA public;
CREATE EXTENSION IF NOT EXISTS unaccent WITH SCHEMA public;

CREATE ROLE scaffold_migrator LOGIN PASSWORD 'scaffold_migrator_local';
CREATE ROLE scaffold_app LOGIN PASSWORD 'scaffold_app_local';

GRANT USAGE, CREATE ON SCHEMA public TO scaffold_migrator;
GRANT USAGE ON SCHEMA public TO scaffold_app;

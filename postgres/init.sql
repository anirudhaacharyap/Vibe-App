-- =============================================================
-- Vibe App — Database Initialization Script
-- =============================================================
-- This script runs ONCE automatically the very first time the
-- PostgreSQL container starts up. Docker looks inside the
-- /docker-entrypoint-initdb.d/ folder for .sql files and
-- executes them in alphabetical order.
--
-- What this script does:
--   1. Enables the PostGIS extension  (geospatial queries)
--   2. Enables the pgvector extension (AI / embedding search)
--   3. Prints a confirmation so you know it worked
-- =============================================================

-- -------------------------------------------------------
-- NOTE: We do NOT need "CREATE DATABASE vibeapp" here.
-- The environment variable POSTGRES_DB=vibeapp in
-- docker-compose.yml already tells PostgreSQL to create
-- the database for us. This script runs *inside* that
-- database automatically.
-- -------------------------------------------------------

-- PostGIS — adds geography/geometry column types and
-- spatial functions like ST_Distance, ST_Within, etc.
-- "IF NOT EXISTS" means: don't error out if someone
-- runs this script a second time.
CREATE EXTENSION IF NOT EXISTS postgis;

-- pgvector — adds the "vector" column type so you can
-- store AI embeddings and do similarity search with
-- operators like <-> (L2 distance) and <=> (cosine).
CREATE EXTENSION IF NOT EXISTS vector;

-- Print a confirmation to the Docker logs.
-- \echo only works in psql (the CLI client), which is
-- exactly what Docker uses to run this file.
DO $$
BEGIN
    RAISE NOTICE '=========================================';
    RAISE NOTICE 'Vibe App DB initialized successfully!';
    RAISE NOTICE 'PostGIS  extension: ENABLED';
    RAISE NOTICE 'pgvector extension: ENABLED';
    RAISE NOTICE '=========================================';
END
$$;

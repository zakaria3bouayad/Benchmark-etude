-- Benchmark dataset seeding script
-- --------------------------------
-- Generates:
--   * 2 000 categories  (codes CAT0001..CAT2000)
--   * 100 000 items     (~50 items/category)
--     - Half of the items carry ~0.5 KB descriptions
--     - Half carry ~5 KB descriptions
--
-- Execute from the repository root with:
--   psql "$JDBC_URL" -U "$JDBC_USER" -f docker/postgres/seed-benchmark-data.sql
-- or with docker compose:
--   docker compose exec -T postgres psql -U ${POSTGRES_USER} ${POSTGRES_DB} \
--     -f /docker-entrypoint-initdb.d/seed-benchmark-data.sql

BEGIN;

-- Ensure the optional description column exists to host heavy payloads.
ALTER TABLE IF EXISTS item
    ADD COLUMN IF NOT EXISTS description TEXT;

-- Remove previous benchmark data (keeps other rows intact).
DELETE FROM item WHERE sku LIKE 'SKU-BENCH-%';
DELETE FROM category WHERE code LIKE 'CAT%';

-- Insert 2 000 categories.
WITH cat_source AS (
    SELECT
        generate_series AS idx,
        format('CAT%04s', generate_series::text) AS code,
        format('Category %04s', generate_series::text) AS name
    FROM generate_series(1, 2000)
)
INSERT INTO category (code, name, updated_at)
SELECT code, name, NOW()
FROM cat_source
ORDER BY idx;

-- Map generated codes back to their database identifiers.
WITH ordered_categories AS (
    SELECT id,
           code,
           row_number() OVER (ORDER BY code) AS rn
    FROM category
    WHERE code LIKE 'CAT%'
)
-- Insert 100 000 items (50 per category).
INSERT INTO item (sku, name, price, stock, category_id, updated_at, description)
SELECT
    format('SKU-BENCH-%s', lpad(gs::text, 6, '0'))                AS sku,
    format('Benchmark Item %s', lpad(gs::text, 6, '0'))           AS name,
    round((random() * 950 + 50)::numeric, 2)                      AS price,
    (random() * 1000)::integer                                    AS stock,
    oc.id                                                         AS category_id,
    NOW()                                                         AS updated_at,
    CASE WHEN gs % 2 = 0
        -- Lightweight payload (~0.5 KB).
        THEN substr(repeat(md5(gs::text), 16), 1, 512)
        -- Heavy payload (~5 KB).
        ELSE substr(repeat(md5(gs::text), 160), 1, 5120)
    END                                                           AS description
FROM generate_series(1, 100000) AS gs
JOIN ordered_categories AS oc
  ON ((gs - 1) % 2000) + 1 = oc.rn
ORDER BY gs;

COMMIT;


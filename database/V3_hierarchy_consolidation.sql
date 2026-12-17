-- Optional manual migration for an existing PostgreSQL schema.
-- Run on the V3 test branch first. This does not assign a currency or a parent
-- to existing associations and does not create any financial transactions.
BEGIN;

ALTER TABLE associations ADD COLUMN IF NOT EXISTS parent_association_id BIGINT;
ALTER TABLE associations ADD COLUMN IF NOT EXISTS reference_currency VARCHAR(3);

-- Avoid duplicating an already-installed equivalent self-referencing foreign key.
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint c
        JOIN pg_attribute a ON a.attrelid = c.conrelid
            AND a.attname = 'parent_association_id'
        JOIN pg_attribute p ON p.attrelid = c.confrelid AND p.attname = 'id'
        WHERE c.contype = 'f'
            AND c.conrelid = 'associations'::regclass
            AND c.confrelid = 'associations'::regclass
            AND c.conkey = ARRAY[a.attnum]::smallint[]
            AND c.confkey = ARRAY[p.attnum]::smallint[]
    ) THEN
        ALTER TABLE associations
            ADD CONSTRAINT fk_associations_parent
            FOREIGN KEY (parent_association_id) REFERENCES associations(id)
            ON DELETE RESTRICT;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_associations_parent_id
    ON associations(parent_association_id);

-- Fail early rather than accepting a cyclic legacy hierarchy.
DO $$
BEGIN
    IF EXISTS (
        WITH RECURSIVE ancestry AS (
            SELECT id, parent_association_id, ARRAY[id] AS visited, false AS cyclic
            FROM associations
            UNION ALL
            SELECT a.id, a.parent_association_id, t.visited || a.id,
                a.id = ANY(t.visited)
            FROM ancestry t
            JOIN associations a ON a.id = t.parent_association_id
            WHERE NOT t.cyclic
        )
        SELECT 1 FROM ancestry WHERE cyclic
    ) THEN
        RAISE EXCEPTION 'Existing association hierarchy contains a cycle';
    END IF;
END $$;

COMMIT;

-- Optional diagnostic: choose the real currency for each legacy association
-- using its administrative settings; do not blindly default every row to XOF.
SELECT id, name FROM associations
WHERE reference_currency IS NULL OR btrim(reference_currency) = '';

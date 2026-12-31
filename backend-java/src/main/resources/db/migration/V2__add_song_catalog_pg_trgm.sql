CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE song_catalog (
    external_id      TEXT PRIMARY KEY,
    title         varchar(255)         NOT NULL,
    author        varchar(255)         NOT NULL,
    duration_seconds integer NOT NULL,
    album_cover_url text NOT NULL,
    music_provider music_provider NOT NULL,
    isrc varchar(12),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),

    -- Postgres maintains this automatically whenever title or author changes
    search_text   TEXT GENERATED ALWAYS AS (
        lower(title || ' ' || coalesce(author, ''))
    ) STORED
);

-- GIN trigram index accelerates both ILIKE '%...%' and the <% (word_similarity) operator
CREATE INDEX idx_song_catalog_search_trgm
    ON song_catalog
    USING GIN (search_text gin_trgm_ops);

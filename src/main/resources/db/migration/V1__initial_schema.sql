CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(40) NOT NULL UNIQUE,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    bio VARCHAR(500),
    profile_image VARCHAR(600),
    role VARCHAR(20) NOT NULL DEFAULT 'PRODUTOR' CHECK (role IN ('PRODUTOR', 'ADMIN')),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE user_musical_styles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    musical_style VARCHAR(60) NOT NULL,
    PRIMARY KEY (user_id, musical_style)
);

CREATE TABLE beats (
    id UUID PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    description VARCHAR(1200) NOT NULL,
    genre VARCHAR(60) NOT NULL,
    bpm INTEGER NOT NULL CHECK (bpm BETWEEN 30 AND 300),
    price NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    license_type VARCHAR(20) NOT NULL CHECK (license_type IN ('MP3', 'WAV', 'PREMIUM', 'EXCLUSIVA')),
    cover_url VARCHAR(700) NOT NULL,
    audio_url VARCHAR(700) NOT NULL,
    producer_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE services (
    id UUID PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    price NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    category VARCHAR(30) NOT NULL CHECK (category IN ('BEAT_PERSONALIZADO','MIXAGEM','MASTERIZACAO','TRILHA','LICENCIAMENTO','OUTRO')),
    producer_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE beat_likes (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    beat_id UUID NOT NULL REFERENCES beats(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_like_user_beat UNIQUE (user_id, beat_id)
);

CREATE TABLE comments (
    id UUID PRIMARY KEY,
    content VARCHAR(600) NOT NULL,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    beat_id UUID NOT NULL REFERENCES beats(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE contact_messages (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(160) NOT NULL,
    subject VARCHAR(160) NOT NULL,
    message VARCHAR(2000) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'NOVA' CHECK (status IN ('NOVA','EM_ANDAMENTO','RESPONDIDA','ARQUIVADA')),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_created_at ON users(created_at DESC);
CREATE INDEX idx_beats_producer ON beats(producer_id);
CREATE INDEX idx_beats_title ON beats(title);
CREATE INDEX idx_beats_genre ON beats(genre);
CREATE INDEX idx_beats_bpm ON beats(bpm);
CREATE INDEX idx_beats_price ON beats(price);
CREATE INDEX idx_beats_license ON beats(license_type);
CREATE INDEX idx_beats_created_at ON beats(created_at DESC);
CREATE INDEX idx_services_producer ON services(producer_id);
CREATE INDEX idx_services_category_active ON services(category, active);
CREATE INDEX idx_likes_beat ON beat_likes(beat_id);
CREATE INDEX idx_comments_beat_created ON comments(beat_id, created_at DESC);
CREATE INDEX idx_comments_user ON comments(user_id);
CREATE INDEX idx_contacts_status ON contact_messages(status);
CREATE INDEX idx_contacts_created_at ON contact_messages(created_at DESC);

CREATE TABLE spring_session (
    primary_id CHAR(36) NOT NULL PRIMARY KEY,
    session_id CHAR(36) NOT NULL,
    creation_time BIGINT NOT NULL,
    last_access_time BIGINT NOT NULL,
    max_inactive_interval INTEGER NOT NULL,
    expiry_time BIGINT NOT NULL,
    principal_name VARCHAR(100)
);
CREATE UNIQUE INDEX spring_session_ix1 ON spring_session(session_id);
CREATE INDEX spring_session_ix2 ON spring_session(expiry_time);
CREATE INDEX spring_session_ix3 ON spring_session(principal_name);

CREATE TABLE spring_session_attributes (
    session_primary_id CHAR(36) NOT NULL REFERENCES spring_session(primary_id) ON DELETE CASCADE,
    attribute_name VARCHAR(200) NOT NULL,
    attribute_bytes BYTEA NOT NULL,
    PRIMARY KEY (session_primary_id, attribute_name)
);

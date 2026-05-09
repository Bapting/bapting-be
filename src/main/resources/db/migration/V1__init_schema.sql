CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(40) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    token VARCHAR(500) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE restaurants (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    category VARCHAR(20) NOT NULL,
    address VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE chat_rooms (
    id BIGSERIAL PRIMARY KEY,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE match_requests (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    mode VARCHAR(20) NOT NULL,
    category VARCHAR(20),
    restaurant_id BIGINT,
    time_slot TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    relaxed BOOLEAN NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    matched_at TIMESTAMP,
    match_id BIGINT,
    chat_room_id BIGINT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE matches (
    id BIGSERIAL PRIMARY KEY,
    mode VARCHAR(20) NOT NULL,
    time_slot TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    matched_at TIMESTAMP NOT NULL,
    chat_room_id BIGINT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE match_participants (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL REFERENCES matches(id),
    user_id BIGINT NOT NULL REFERENCES users(id)
);

CREATE TABLE chat_room_members (
    id BIGSERIAL PRIMARY KEY,
    chat_room_id BIGINT NOT NULL REFERENCES chat_rooms(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    left_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE chat_messages (
    id BIGSERIAL PRIMARY KEY,
    chat_room_id BIGINT NOT NULL REFERENCES chat_rooms(id),
    sender_user_id BIGINT REFERENCES users(id),
    type VARCHAR(20) NOT NULL,
    content VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE reports (
    id BIGSERIAL PRIMARY KEY,
    chat_room_id BIGINT NOT NULL REFERENCES chat_rooms(id),
    reporter_user_id BIGINT NOT NULL REFERENCES users(id),
    target_user_id BIGINT,
    reason VARCHAR(1000) NOT NULL,
    details VARCHAR(2000),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

ALTER TABLE match_requests ADD CONSTRAINT fk_match_requests_match_id FOREIGN KEY (match_id) REFERENCES matches(id);
ALTER TABLE match_requests ADD CONSTRAINT fk_match_requests_chat_room_id FOREIGN KEY (chat_room_id) REFERENCES chat_rooms(id);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX idx_match_requests_user_status ON match_requests(user_id, status);
CREATE INDEX idx_match_requests_slot_status ON match_requests(time_slot, status);
CREATE INDEX idx_match_requests_expires ON match_requests(expires_at);
CREATE INDEX idx_match_participants_match_id ON match_participants(match_id);
CREATE INDEX idx_chat_room_members_room_user ON chat_room_members(chat_room_id, user_id);
CREATE INDEX idx_chat_messages_room_id ON chat_messages(chat_room_id);
CREATE INDEX idx_reports_room_id ON reports(chat_room_id);

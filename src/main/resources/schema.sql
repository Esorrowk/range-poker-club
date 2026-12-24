-- ============================================================
--  RANGE poker club — схема базы данных (SQLite)
--  Даты хранятся в формате ISO-8601: 'YYYY-MM-DD HH:MM:SS'
-- ============================================================

-- Пользователи (игроки и администраторы)
CREATE TABLE IF NOT EXISTS users (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    email         TEXT    NOT NULL UNIQUE,
    nickname      TEXT    NOT NULL UNIQUE,
    full_name     TEXT    NOT NULL,
    phone         TEXT,
    city          TEXT,
    password_hash TEXT    NOT NULL,          -- PBKDF2: iterations:salt:hash
    role          TEXT    NOT NULL DEFAULT 'PLAYER' CHECK (role IN ('PLAYER', 'ADMIN')),
    rating        INTEGER NOT NULL DEFAULT 1000,
    created_at    TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

-- Турниры
CREATE TABLE IF NOT EXISTS tournaments (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    title          TEXT    NOT NULL,
    format         TEXT    NOT NULL CHECK (format IN ('FREEZEOUT', 'KNOCKOUT', 'DEEPSTACK', 'TURBO')),
    start_at       TEXT    NOT NULL,
    price_rub      INTEGER NOT NULL CHECK (price_rub >= 0), -- цена билета, 0 — вход бесплатный
    starting_stack INTEGER NOT NULL,                        -- игровые фишки, одинаково у всех участников
    max_players    INTEGER NOT NULL CHECK (max_players >= 2),
    club_id        INTEGER REFERENCES clubs(id),
    status         TEXT    NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'FINISHED', 'CANCELLED')),
    description    TEXT
);

-- Билеты на турниры (покупка входа на сайте)
CREATE TABLE IF NOT EXISTS tickets (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id        INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    tournament_id  INTEGER NOT NULL REFERENCES tournaments(id) ON DELETE CASCADE,
    amount_rub     INTEGER NOT NULL CHECK (amount_rub >= 0),
    payment_method TEXT    NOT NULL CHECK (payment_method IN ('CARD', 'SBP', 'FREE')),
    card_last4     TEXT,
    status         TEXT    NOT NULL DEFAULT 'PAID' CHECK (status IN ('PAID', 'REFUNDED')),
    created_at     TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
    refunded_at    TEXT
);

-- Участники турниров (создаются при покупке билета) и их результаты
CREATE TABLE IF NOT EXISTS registrations (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    tournament_id INTEGER NOT NULL REFERENCES tournaments(id) ON DELETE CASCADE,
    user_id       INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    registered_at TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
    place         INTEGER,                    -- занятое место (после турнира)
    knockouts     INTEGER NOT NULL DEFAULT 0, -- выбитые соперники
    points        INTEGER NOT NULL DEFAULT 0, -- начисленные очки рейтинга
    UNIQUE (tournament_id, user_id)
);

-- Клубы сети (адреса для страницы контактов и франшизы)
CREATE TABLE IF NOT EXISTS clubs (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    city     TEXT NOT NULL,
    address  TEXT NOT NULL,
    phone    TEXT NOT NULL,
    hours    TEXT NOT NULL,
    is_main  INTEGER NOT NULL DEFAULT 0,
    is_franchise INTEGER NOT NULL DEFAULT 0
);

-- Заявки на франшизу
CREATE TABLE IF NOT EXISTS franchise_requests (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    name       TEXT NOT NULL,
    phone      TEXT NOT NULL,
    email      TEXT NOT NULL,
    city       TEXT NOT NULL,
    package    TEXT NOT NULL,
    message    TEXT,
    status     TEXT NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'IN_WORK', 'DONE')),
    created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
);

-- Сообщения с формы обратной связи
CREATE TABLE IF NOT EXISTS feedback (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    name       TEXT NOT NULL,
    email      TEXT NOT NULL,
    topic      TEXT NOT NULL,
    message    TEXT NOT NULL,
    is_read    INTEGER NOT NULL DEFAULT 0,
    created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
);

CREATE INDEX IF NOT EXISTS idx_reg_user       ON registrations(user_id);
CREATE INDEX IF NOT EXISTS idx_reg_tournament ON registrations(tournament_id);
CREATE INDEX IF NOT EXISTS idx_tickets_user   ON tickets(user_id);
CREATE UNIQUE INDEX IF NOT EXISTS ux_ticket_paid ON tickets(tournament_id, user_id) WHERE status = 'PAID';
CREATE INDEX IF NOT EXISTS idx_tourn_start    ON tournaments(start_at);

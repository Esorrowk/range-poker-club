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
    chip_balance  INTEGER NOT NULL DEFAULT 0 CHECK (chip_balance >= 0),
    rating        INTEGER NOT NULL DEFAULT 1000,
    created_at    TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

-- Пакеты фишек, которые можно приобрести на сайте
CREATE TABLE IF NOT EXISTS chip_packages (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT    NOT NULL,
    chips       INTEGER NOT NULL CHECK (chips > 0),
    bonus_chips INTEGER NOT NULL DEFAULT 0,
    price_rub   INTEGER NOT NULL CHECK (price_rub > 0),
    description TEXT,
    popular     INTEGER NOT NULL DEFAULT 0,
    active      INTEGER NOT NULL DEFAULT 1
);

-- Заказы (покупки фишек)
CREATE TABLE IF NOT EXISTS orders (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id        INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    package_id     INTEGER NOT NULL REFERENCES chip_packages(id),
    chips          INTEGER NOT NULL,
    amount_rub     INTEGER NOT NULL,
    payment_method TEXT    NOT NULL CHECK (payment_method IN ('CARD', 'SBP')),
    card_last4     TEXT,
    status         TEXT    NOT NULL DEFAULT 'PAID' CHECK (status IN ('PAID', 'CANCELLED')),
    created_at     TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

-- Журнал движения фишек (пополнения, взносы, возвраты)
CREATE TABLE IF NOT EXISTS chip_transactions (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id     INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    amount      INTEGER NOT NULL,             -- >0 пополнение, <0 списание
    type        TEXT    NOT NULL CHECK (type IN ('PURCHASE', 'BUYIN', 'REFUND', 'BONUS', 'ADMIN')),
    description TEXT,
    created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

-- Турниры
CREATE TABLE IF NOT EXISTS tournaments (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    title          TEXT    NOT NULL,
    format         TEXT    NOT NULL CHECK (format IN ('FREEZEOUT', 'KNOCKOUT', 'DEEPSTACK', 'TURBO')),
    start_at       TEXT    NOT NULL,
    buy_in         INTEGER NOT NULL CHECK (buy_in >= 0),   -- взнос в клубных фишках
    starting_stack INTEGER NOT NULL,
    max_players    INTEGER NOT NULL CHECK (max_players >= 2),
    club_id        INTEGER REFERENCES clubs(id),
    status         TEXT    NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'FINISHED', 'CANCELLED')),
    description    TEXT
);

-- Регистрации игроков на турниры и их результаты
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
CREATE INDEX IF NOT EXISTS idx_tx_user        ON chip_transactions(user_id);
CREATE INDEX IF NOT EXISTS idx_orders_user    ON orders(user_id);
CREATE INDEX IF NOT EXISTS idx_tourn_start    ON tournaments(start_at);

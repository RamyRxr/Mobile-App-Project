-- Evently — Event Booking & Management (Android / SQLite)
-- Database creation script (version 1)
-- Can be executed with: sqlite3 evently.db < database/schema.sql

PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS events;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE COLLATE NOCASE,
    phone TEXT NOT NULL DEFAULT '',
    password_hash TEXT NOT NULL,
    password_salt TEXT NOT NULL,
    role TEXT NOT NULL CHECK(role IN ('ADMIN','ORGANIZER','CLIENT')),
    created_at INTEGER NOT NULL
);

CREATE TABLE events (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    category TEXT NOT NULL,
    location TEXT NOT NULL,
    event_date INTEGER NOT NULL,
    capacity INTEGER NOT NULL CHECK(capacity > 0),
    price REAL NOT NULL CHECK(price >= 0),
    status TEXT NOT NULL CHECK(status IN ('DRAFT','PUBLISHED','CANCELLED')),
    organizer_id INTEGER NOT NULL,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    FOREIGN KEY (organizer_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE bookings (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    event_id INTEGER NOT NULL,
    user_id INTEGER NOT NULL,
    status TEXT NOT NULL CHECK(status IN ('CONFIRMED','CANCELLED')),
    booked_at INTEGER NOT NULL,
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE(event_id, user_id)
);

CREATE INDEX idx_events_date ON events(event_date);
CREATE INDEX idx_events_category ON events(category);
CREATE INDEX idx_events_status ON events(status);
CREATE INDEX idx_events_organizer ON events(organizer_id);
CREATE INDEX idx_bookings_event_status ON bookings(event_id, status);
CREATE INDEX idx_bookings_user ON bookings(user_id);

-- Demo accounts (PBKDF2WithHmacSHA256, 210 000 iterations, 256-bit key)
-- admin@evently.app      / Admin123!
-- organizer@evently.app  / Organizer123!
-- client@evently.app     / Client123!

INSERT INTO users (id, full_name, email, phone, password_hash, password_salt, role, created_at) VALUES
(1, 'Salma Benali', 'admin@evently.app', '+212 600 00 00 01',
 '9a8v9X1Fc21izYj3IbTQS2wBfeYOKg5iMHtk1fOrzas=', 'c2FsdC1hZG1pbi1ldmVudGx5', 'ADMIN', strftime('%s','now') * 1000),
(2, 'Youssef Amrani', 'organizer@evently.app', '+212 600 00 00 02',
 'Z22qGS1OQuCLzDaakjgowJ593Mic4h4ZhH8BptYtCE4=', 'c2FsdC1vcmdhbml6ZXItZXZlbnRseQ==', 'ORGANIZER', strftime('%s','now') * 1000),
(3, 'Nadia Idrissi', 'client@evently.app', '+212 600 00 00 03',
 'KtphA6ljYyJpsz1OpClbgI7e5AAkeWtGrKOnRSpUgmI=', 'c2FsdC1jbGllbnQtZXZlbnRseQ==', 'CLIENT', strftime('%s','now') * 1000);

INSERT INTO events (id, title, description, category, location, event_date, capacity, price, status, organizer_id, created_at, updated_at) VALUES
(1, 'Sommet Innovation & IA', 'Conférence sur l''intelligence artificielle appliquée aux entreprises, avec des intervenants internationaux.',
 'Conférence', 'Rabat — Palais des Congrès', (strftime('%s','now') + 3 * 86400) * 1000, 120, 0.0, 'PUBLISHED', 2, strftime('%s','now') * 1000, strftime('%s','now') * 1000),
(2, 'Atelier Design d''Interfaces', 'Session pratique sur les principes de design mobile, la typographie et les micro-interactions.',
 'Atelier', 'Casablanca — Tech Hub', (strftime('%s','now') + 7 * 86400) * 1000, 30, 150.0, 'PUBLISHED', 2, strftime('%s','now') * 1000, strftime('%s','now') * 1000),
(3, 'Nuit Jazz au Théâtre', 'Concert acoustique avec le quartet Atlas et des invités surprises.',
 'Concert', 'Marrakech — Théâtre Municipal', (strftime('%s','now') + 12 * 86400) * 1000, 200, 220.0, 'PUBLISHED', 2, strftime('%s','now') * 1000, strftime('%s','now') * 1000),
(4, 'Marathon Urbain 10 km', 'Course ouverte à tous les niveaux avec parcours dans le centre-ville et retrait de dossard.',
 'Sport', 'Tanger — Corniche', (strftime('%s','now') + 18 * 86400) * 1000, 300, 50.0, 'PUBLISHED', 1, strftime('%s','now') * 1000, strftime('%s','now') * 1000),
(5, 'Exposition Art Contemporain', 'Découverte d''œuvres d''artistes marocains et internationaux, avec visites guidées.',
 'Exposition', 'Fès — Galerie Al Andalus', (strftime('%s','now') + 25 * 86400) * 1000, 80, 40.0, 'DRAFT', 2, strftime('%s','now') * 1000, strftime('%s','now') * 1000),
(6, 'Dégustation Cuisine Méditerranéenne', 'Soirée gastronomique animée par trois chefs et accords mets-vins.',
 'Gastronomie', 'Agadir — Marina', (strftime('%s','now') + 35 * 86400) * 1000, 60, 320.0, 'CANCELLED', 1, strftime('%s','now') * 1000, strftime('%s','now') * 1000);

INSERT INTO bookings (id, event_id, user_id, status, booked_at) VALUES
(1, 1, 3, 'CONFIRMED', strftime('%s','now') * 1000),
(2, 2, 3, 'CONFIRMED', strftime('%s','now') * 1000);

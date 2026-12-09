# KaHaa Backend Relational Schema & REST API Contract

Dokumen ini menjadi kontrak bersama antara aplikasi Android (Kotlin + Retrofit) dan backend REST API + database relasional.

## 1. Skema Database Relasional (7 Tabel)

```sql
-- 1. question_banks
CREATE TABLE question_banks (
    id VARCHAR(64) PRIMARY KEY,
    bank_name VARCHAR(150) NOT NULL,
    description TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. questions
CREATE TABLE questions (
    id VARCHAR(64) PRIMARY KEY,
    bank_id VARCHAR(64) NOT NULL,
    category VARCHAR(100) NOT NULL,
    question TEXT NOT NULL,
    option_a TEXT NOT NULL,
    option_b TEXT NOT NULL,
    option_c TEXT NOT NULL,
    option_d TEXT NOT NULL,
    correct_answer CHAR(1) NOT NULL CHECK (correct_answer IN ('A', 'B', 'C', 'D')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_questions_bank FOREIGN KEY (bank_id)
        REFERENCES question_banks(id) ON DELETE CASCADE
);

-- 3. events
CREATE TABLE events (
    id VARCHAR(64) PRIMARY KEY,
    event_name VARCHAR(180) NOT NULL,
    description TEXT NOT NULL DEFAULT '',
    bank_id VARCHAR(64) NOT NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('UPCOMING', 'ACTIVE', 'FINISHED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_events_bank FOREIGN KEY (bank_id)
        REFERENCES question_banks(id) ON DELETE RESTRICT,
    CONSTRAINT chk_event_dates CHECK (end_date >= start_date)
);

-- 4. leaderboard
CREATE TABLE leaderboard (
    id VARCHAR(64) PRIMARY KEY,
    event_id VARCHAR(64) NOT NULL,
    player_name VARCHAR(100) NOT NULL,
    normalized_player_name VARCHAR(100) NOT NULL,
    score INT NOT NULL,
    correct_answers INT NOT NULL,
    completion_time INT NOT NULL, -- dalam detik, hanya sebagai tie-breaker
    completed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_leaderboard_event FOREIGN KEY (event_id)
        REFERENCES events(id) ON DELETE CASCADE,
    CONSTRAINT uq_leaderboard_event_player UNIQUE (event_id, normalized_player_name)
);

-- Index untuk urutan leaderboard: skor tertinggi, lalu waktu tercepat
CREATE INDEX idx_leaderboard_ranking
    ON leaderboard (event_id, score DESC, completion_time ASC);

-- 5. normal_quiz_attempts
CREATE TABLE normal_quiz_attempts (
    id VARCHAR(64) PRIMARY KEY,
    player_name VARCHAR(100) NOT NULL,
    normalized_player_name VARCHAR(100) NOT NULL,
    category VARCHAR(100) NOT NULL,
    score INT NOT NULL,
    total_questions INT NOT NULL,
    correct_answers INT NOT NULL,
    played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_normal_attempts_player
    ON normal_quiz_attempts (normalized_player_name, played_at ASC);

-- 6. normal_quiz_category_stats (agregasi per kategori tiap attempt Normal Quiz)
CREATE TABLE normal_quiz_category_stats (
    id VARCHAR(64) PRIMARY KEY,
    attempt_id VARCHAR(64) NOT NULL,
    normalized_player_name VARCHAR(100) NOT NULL,
    category VARCHAR(100) NOT NULL,
    total_questions INT NOT NULL,
    correct_answers INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cat_stats_attempt FOREIGN KEY (attempt_id)
        REFERENCES normal_quiz_attempts(id) ON DELETE CASCADE
);

CREATE INDEX idx_cat_stats_player
    ON normal_quiz_category_stats (normalized_player_name, category);

-- 7. admins
CREATE TABLE admins (
    id VARCHAR(64) PRIMARY KEY,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

---

## 2. Format Blueprint JSON (Upload & Download Template Bank Soal)

```json
{
  "bankName": "Bank Soal Indonesia",
  "description": "Kumpulan soal pengetahuan umum, budaya, makanan, sejarah, dan geografi.",
  "questions": [
    {
      "category": "Pengetahuan Umum",
      "question": "Apa semboyan resmi negara Republik Indonesia?",
      "options": [
        "Bhinneka Tunggal Ika",
        "Merdeka atau Mati",
        "Tut Wuri Handayani",
        "Pancasila Sakti"
      ],
      "correctAnswer": "A"
    }
  ]
}
```

---

## 3. Daftar Endpoint REST API

### Auth Admin (Person 3)
- `POST /api/auth/admin/login` — Body: `{ email, password }` -> `{ token, admin: { id, email, name } }`

### Normal Quiz & Home (Person 1)
- `GET /api/normal-quiz/questions?limit=10` — Mengembalikan 10 soal acak campuran (2 soal per kategori).
- `POST /api/normal-quiz/attempts` — Menyimpan attempt baru + breakdown `categoryStats` ke DB.
- `GET /api/home/summary?player_name=...` — Mengembalikan jumlah kuis yang dimainkan pemain & event aktif saat ini.

### Events & Leaderboard (Person 1)
- `GET /api/events` — Daftar semua event (status dihitung server berdasarkan waktu sekarang terhadap `start_date`..`end_date`).
- `GET /api/events/{id}?player_name=...` — Detail event + status apakah pemain sudah berpartisipasi.
- `GET /api/events/{id}/start?player_name=...` — Validasi waktu server & cek duplikasi peserta, mengembalikan daftar soal deterministik untuk event tersebut.
- `POST /api/events/{id}/submit` — Validasi server, simpan ke `leaderboard` (gagal `409 Conflict` jika peserta sudah terdaftar), kembalikan hasil & peringkat.
- `GET /api/events/{id}/leaderboard` — Leaderboard terurut `score DESC, completion_time ASC`.

### Profile (Person 2)
- `GET /api/profile/stats?player_name=...` — Mengembalikan riwayat skor setiap percobaan dari `normal_quiz_attempts` dan statistik penguasaan kategori dari `normal_quiz_category_stats`.

### Admin Panel: Bank Soal & Event (Person 3)
- `GET /api/admin/question-banks`
- `POST /api/admin/question-banks`
- `PUT /api/admin/question-banks/{id}`
- `DELETE /api/admin/question-banks/{id}`
- `GET /api/admin/question-banks/{bankId}/questions`
- `POST /api/admin/questions`
- `PUT /api/admin/questions/{id}`
- `DELETE /api/admin/questions/{id}`
- `POST /api/admin/question-banks/{bankId}/import-json` *(Transaksional: gagal 1 soal = rollback seluruh batch)*
- `GET /api/admin/events`
- `POST /api/admin/events`
- `PUT /api/admin/events/{id}`
- `DELETE /api/admin/events/{id}`

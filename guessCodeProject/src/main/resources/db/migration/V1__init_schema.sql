-- -- =============================================
-- -- V1__init_schema.sql
-- -- Codegle Initial Database Schema
-- -- =============================================
--
-- -- Users table
-- CREATE TABLE users (
--                        id          BIGINT AUTO_INCREMENT PRIMARY KEY,
--                        username    VARCHAR(50)  NOT NULL UNIQUE,
--                        email       VARCHAR(100) NOT NULL UNIQUE,
--                        password    VARCHAR(255) NOT NULL,
--                        role        VARCHAR(20)  NOT NULL DEFAULT 'USER',
--                        created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
--                        enabled     BOOLEAN      NOT NULL DEFAULT TRUE
-- );
--
-- -- Code challenges table
-- CREATE TABLE code_challenges (
--                                  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
--                                  title           VARCHAR(200)  NOT NULL,
--                                  language        VARCHAR(50)   NOT NULL,
--                                  difficulty      VARCHAR(20)   NOT NULL,
--                                  buggy_code      TEXT          NOT NULL,
--                                  fixed_code      TEXT          NOT NULL,
--                                  bug_description TEXT          NOT NULL,
--                                  bug_line        INT,
--                                  hint1           VARCHAR(500),
--                                  hint2           VARCHAR(500),
--                                  hint3           VARCHAR(500),
--                                  category        VARCHAR(100),
--                                  scheduled_date  DATE          UNIQUE,
--                                  created_at      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
-- );
--
-- -- Game sessions (both anonymous and authenticated)
-- CREATE TABLE game_sessions (
--                                id               BIGINT AUTO_INCREMENT PRIMARY KEY,
--                                user_id          BIGINT,
--                                session_token    VARCHAR(100) UNIQUE,
--                                challenge_id     BIGINT       NOT NULL,
--                                play_date        DATE         NOT NULL,
--                                solved           BOOLEAN      NOT NULL DEFAULT FALSE,
--                                attempts         INT          NOT NULL DEFAULT 0,
--                                hints_used       INT          NOT NULL DEFAULT 0,
--                                time_seconds     INT,
--                                score            INT          NOT NULL DEFAULT 0,
--                                completed_at     TIMESTAMP,
--                                created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
--                                FOREIGN KEY (user_id) REFERENCES users(id),
--                                FOREIGN KEY (challenge_id) REFERENCES code_challenges(id)
-- );
--
-- -- Guesses/attempts within a session
-- CREATE TABLE guesses (
--                          id              BIGINT AUTO_INCREMENT PRIMARY KEY,
--                          session_id      BIGINT       NOT NULL,
--                          guessed_line    INT          NOT NULL,
--                          is_correct      BOOLEAN      NOT NULL DEFAULT FALSE,
--                          feedback        VARCHAR(50)  NOT NULL,
--                          guessed_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
--                          FOREIGN KEY (session_id) REFERENCES game_sessions(id)
-- );
--
-- -- Leaderboard view (computed)
-- CREATE TABLE leaderboard_entries (
--                                      id              BIGINT AUTO_INCREMENT PRIMARY KEY,
--                                      user_id         BIGINT       NOT NULL UNIQUE,
--                                      total_solved    INT          NOT NULL DEFAULT 0,
--                                      total_score     INT          NOT NULL DEFAULT 0,
--                                      current_streak  INT          NOT NULL DEFAULT 0,
--                                      max_streak      INT          NOT NULL DEFAULT 0,
--                                      avg_attempts    DOUBLE       NOT NULL DEFAULT 0,
--                                      last_played     DATE,
--                                      updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
--                                      FOREIGN KEY (user_id) REFERENCES users(id)
-- );
--
-- -- Indexes
-- CREATE INDEX idx_challenges_date ON code_challenges(scheduled_date);
-- CREATE INDEX idx_sessions_user   ON game_sessions(user_id);
-- CREATE INDEX idx_sessions_date   ON game_sessions(play_date);
-- CREATE INDEX idx_sessions_token  ON game_sessions(session_token);
-- CREATE INDEX idx_leaderboard_score ON leaderboard_entries(total_score DESC);

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       username VARCHAR(50) NOT NULL UNIQUE,
                       email VARCHAR(100) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL DEFAULT 'USER',
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE code_challenges (
                                 id BIGSERIAL PRIMARY KEY,
                                 title VARCHAR(200) NOT NULL,
                                 language VARCHAR(50) NOT NULL,
                                 difficulty VARCHAR(20) NOT NULL,
                                 buggy_code TEXT NOT NULL,
                                 fixed_code TEXT NOT NULL,
                                 bug_description TEXT NOT NULL,
                                 bug_line INT,
                                 hint1 VARCHAR(500),
                                 hint2 VARCHAR(500),
                                 hint3 VARCHAR(500),
                                 category VARCHAR(100),
                                 scheduled_date DATE UNIQUE,
                                 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE game_sessions (
                               id BIGSERIAL PRIMARY KEY,
                               user_id BIGINT,
                               session_token VARCHAR(100) UNIQUE,
                               challenge_id BIGINT NOT NULL,
                               play_date DATE NOT NULL,
                               solved BOOLEAN NOT NULL DEFAULT FALSE,
                               attempts INT NOT NULL DEFAULT 0,
                               hints_used INT NOT NULL DEFAULT 0,
                               time_seconds INT,
                               score INT NOT NULL DEFAULT 0,
                               completed_at TIMESTAMP,
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (user_id) REFERENCES users(id),
                               FOREIGN KEY (challenge_id) REFERENCES code_challenges(id)
);

CREATE TABLE guesses (
                         id BIGSERIAL PRIMARY KEY,
                         session_id BIGINT NOT NULL,
                         guessed_line INT NOT NULL,
                         is_correct BOOLEAN NOT NULL DEFAULT FALSE,
                         feedback VARCHAR(50) NOT NULL,
                         guessed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         FOREIGN KEY (session_id) REFERENCES game_sessions(id)
);

CREATE TABLE leaderboard_entries (
                                     id BIGSERIAL PRIMARY KEY,
                                     user_id BIGINT NOT NULL UNIQUE,
                                     total_solved INT NOT NULL DEFAULT 0,
                                     total_score INT NOT NULL DEFAULT 0,
                                     current_streak INT NOT NULL DEFAULT 0,
                                     max_streak INT NOT NULL DEFAULT 0,
                                     avg_attempts DOUBLE PRECISION NOT NULL DEFAULT 0,
                                     last_played DATE,
                                     updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_challenges_date ON code_challenges(scheduled_date);
CREATE INDEX idx_sessions_user ON game_sessions(user_id);
CREATE INDEX idx_sessions_date ON game_sessions(play_date);
CREATE INDEX idx_sessions_token ON game_sessions(session_token);
CREATE INDEX idx_leaderboard_score ON leaderboard_entries(total_score);
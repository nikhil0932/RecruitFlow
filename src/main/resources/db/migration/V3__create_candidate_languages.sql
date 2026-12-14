CREATE TABLE candidate_languages (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    language_name VARCHAR(100) NOT NULL,
    proficiency_level VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_candidate_languages_candidate FOREIGN KEY (candidate_id)
        REFERENCES candidates(id) ON DELETE CASCADE
);

CREATE INDEX idx_candidate_languages_candidate ON candidate_languages(candidate_id);
CREATE INDEX idx_candidate_languages_name ON candidate_languages(language_name);

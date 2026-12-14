CREATE TABLE candidate_preferences (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL,
    preferred_roles VARCHAR(500),
    minimum_salary DECIMAL(12,2),
    maximum_salary DECIMAL(12,2),
    willing_to_relocate BOOLEAN NOT NULL,
    notice_period_days INTEGER,
    available_from_date DATE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_candidate_preferences_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE
);
CREATE INDEX idx_candidate_preferences_candidate ON candidate_preferences(candidate_id);

CREATE TABLE candidate_locations (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL,
    location_name VARCHAR(255) NOT NULL,
    is_current_location BOOLEAN NOT NULL,
    preference_order INTEGER NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_candidate_locations_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE
);
CREATE INDEX idx_candidate_locations_candidate ON candidate_locations(candidate_id);

CREATE TABLE candidate_experience (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL,
    company_name VARCHAR(255) NOT NULL,
    designation VARCHAR(255) NOT NULL,
    employment_type VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    is_current_job BOOLEAN NOT NULL,
    job_description TEXT,
    location VARCHAR(255),
    technologies_used VARCHAR(1000),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_candidate_experience_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE
);
CREATE INDEX idx_candidate_experience_candidate ON candidate_experience(candidate_id);

CREATE TABLE candidate_education (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL,
    institution_name VARCHAR(255) NOT NULL,
    degree VARCHAR(100) NOT NULL,
    major_field VARCHAR(255),
    passing_year INTEGER,
    grade_score VARCHAR(50),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_candidate_education_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE
);
CREATE INDEX idx_candidate_education_candidate ON candidate_education(candidate_id);

CREATE TABLE candidate_recognitions (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL,
    recognition_type VARCHAR(20) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    issuer_name VARCHAR(255),
    issued_date DATE,
    expiry_date DATE,
    credential_url VARCHAR(500),
    certificate_file_url VARCHAR(500),
    is_verified BOOLEAN NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_candidate_recognitions_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE
);
CREATE INDEX idx_candidate_recognitions_candidate ON candidate_recognitions(candidate_id);

CREATE TABLE candidate_online_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL,
    platform_name VARCHAR(100) NOT NULL,
    profile_url VARCHAR(500) NOT NULL,
    profile_username VARCHAR(255),
    is_verified BOOLEAN NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_candidate_online_profiles_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE,
    CONSTRAINT uq_candidate_platform UNIQUE (candidate_id, platform_name)
);
CREATE TABLE candidate_recommendations (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL,
    recommended_by VARCHAR(255),
    recommendation_text TEXT NOT NULL,
    relationship VARCHAR(20) NOT NULL,
    rating INTEGER NOT NULL,
    is_verified BOOLEAN NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_candidate_recommendations_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE
);
CREATE INDEX idx_candidate_recommendations_candidate ON candidate_recommendations(candidate_id);

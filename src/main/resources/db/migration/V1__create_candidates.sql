CREATE TABLE candidates (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    gender VARCHAR(20) NOT NULL,
    profile_picture_url VARCHAR(500),
    email_verified BOOLEAN NOT NULL,
    phone_verified BOOLEAN NOT NULL,
    email_verified_at DATETIME(6),
    phone_verified_at DATETIME(6),
    willing_to_work BOOLEAN NOT NULL,
    notice_period_days INTEGER NOT NULL,
    willing_to_relocate BOOLEAN NOT NULL,
    willing_to_travel_percentage INTEGER NOT NULL,
    current_company VARCHAR(255),
    current_designation VARCHAR(255),
    current_location VARCHAR(255),
    current_salary DECIMAL(12,2),
    current_industry VARCHAR(255),
    minimum_expected_salary DECIMAL(12,2),
    preferred_role VARCHAR(255),
    total_experience_years INTEGER,
    profile_summary TEXT,
    resume_file_url VARCHAR(500),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    last_active_at DATETIME(6)
);

CREATE INDEX idx_phone ON candidates(phone);
CREATE INDEX idx_current_company ON candidates(current_company);
CREATE INDEX idx_preferred_role ON candidates(preferred_role);
CREATE INDEX idx_experience ON candidates(total_experience_years);
CREATE INDEX idx_willing_to_work ON candidates(willing_to_work);

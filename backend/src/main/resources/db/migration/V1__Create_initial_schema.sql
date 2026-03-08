-- V1__Create_initial_schema.sql
-- Create risks table
CREATE TABLE risks (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    level VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    probability INTEGER NOT NULL CHECK(probability >= 1 AND probability <= 5),
    impact INTEGER NOT NULL CHECK(impact >= 1 AND impact <= 5),
    risk_score INTEGER,
    created_by VARCHAR(255),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified_by VARCHAR(255),
    last_modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create mitigations table
CREATE TABLE mitigations (
    id SERIAL PRIMARY KEY,
    risk_id INTEGER NOT NULL REFERENCES risks(id) ON DELETE CASCADE,
    strategy VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    status VARCHAR(50) NOT NULL,
    owner VARCHAR(255),
    due_date TIMESTAMP,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_risks_status ON risks(status);
CREATE INDEX idx_risks_level ON risks(level);
CREATE INDEX idx_risks_risk_score ON risks(risk_score);
CREATE INDEX idx_mitigations_risk_id ON mitigations(risk_id);
CREATE INDEX idx_mitigations_status ON mitigations(status);

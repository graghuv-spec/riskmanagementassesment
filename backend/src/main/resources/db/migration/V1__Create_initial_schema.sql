-- V1__Create_initial_schema.sql
-- Create institutions table
CREATE TABLE institutions (
    institution_id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    license_number VARCHAR(100) UNIQUE NOT NULL,
    contact_email VARCHAR(100),
    subscription_plan VARCHAR(50) DEFAULT 'BASIC',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create users table
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    institution_id INTEGER NOT NULL REFERENCES institutions(institution_id),
    name VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    role VARCHAR(50) NOT NULL CHECK (role IN ('ADMIN', 'LOAN_OFFICER', 'RISK_MANAGER', 'AUDITOR')),
    password_hash VARCHAR(255) NOT NULL,
    mfa_enabled BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

-- Create borrowers table
CREATE TABLE borrowers (
    borrower_id SERIAL PRIMARY KEY,
    institution_id INTEGER NOT NULL REFERENCES institutions(institution_id),
    full_name VARCHAR(255) NOT NULL,
    national_id VARCHAR(50) NOT NULL,
    gender VARCHAR(10),
    age INTEGER,
    location VARCHAR(255),
    business_sector VARCHAR(100),
    monthly_income DECIMAL(15,2),
    collateral_value DECIMAL(15,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(institution_id, national_id)
);

-- Create loans table
CREATE TABLE loans (
    loan_id SERIAL PRIMARY KEY,
    borrower_id INTEGER NOT NULL REFERENCES borrowers(borrower_id),
    institution_id INTEGER NOT NULL REFERENCES institutions(institution_id),
    loan_amount DECIMAL(15,2) NOT NULL,
    interest_rate DECIMAL(5,2) NOT NULL,
    tenure_months INTEGER NOT NULL,
    disbursement_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL CHECK (status IN ('ACTIVE', 'CLOSED', 'DEFAULTED')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create repayments table
CREATE TABLE repayments (
    repayment_id SERIAL PRIMARY KEY,
    loan_id INTEGER NOT NULL REFERENCES loans(loan_id),
    due_date DATE NOT NULL,
    payment_date DATE,
    amount_due DECIMAL(15,2) NOT NULL,
    amount_paid DECIMAL(15,2) DEFAULT 0,
    days_past_due INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create risk_scores table
CREATE TABLE risk_scores (
    risk_id SERIAL PRIMARY KEY,
    loan_id INTEGER NOT NULL UNIQUE REFERENCES loans(loan_id),
    risk_score DECIMAL(5,2),
    probability_default DECIMAL(5,2),
    risk_grade VARCHAR(10),
    recommended_limit DECIMAL(15,2),
    model_version VARCHAR(50),
    explanation_json TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create portfolio_metrics table
CREATE TABLE portfolio_metrics (
    metric_id SERIAL PRIMARY KEY,
    institution_id INTEGER NOT NULL REFERENCES institutions(institution_id),
    par_30 DECIMAL(5,2),
    par_90 DECIMAL(5,2),
    sector_concentration DECIMAL(5,2),
    region_risk_index DECIMAL(5,2),
    forecast_default_rate DECIMAL(5,2),
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create audit_logs table
CREATE TABLE audit_logs (
    log_id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(user_id),
    action VARCHAR(255) NOT NULL,
    entity_type VARCHAR(100),
    entity_id INTEGER,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(50)
);

-- Create indexes for better query performance
CREATE INDEX idx_users_institution ON users(institution_id);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_borrowers_institution ON borrowers(institution_id);
CREATE INDEX idx_borrowers_sector ON borrowers(business_sector);
CREATE INDEX idx_loans_borrower ON loans(borrower_id);
CREATE INDEX idx_loans_institution ON loans(institution_id);
CREATE INDEX idx_loans_status ON loans(status);
CREATE INDEX idx_repayments_loan ON repayments(loan_id);
CREATE INDEX idx_repayments_due_date ON repayments(due_date);
CREATE INDEX idx_risk_scores_loan ON risk_scores(loan_id);
CREATE INDEX idx_risk_scores_grade ON risk_scores(risk_grade);
CREATE INDEX idx_portfolio_metrics_institution ON portfolio_metrics(institution_id);
CREATE INDEX idx_audit_logs_user ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_timestamp ON audit_logs(timestamp);

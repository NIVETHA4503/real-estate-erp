-- Seed global application configuration
INSERT INTO application_config (config_key, config_value, description, value_type, editable, created_by, modified_by)
VALUES
    ('GST_ENABLED', 'true', 'Enable GST calculations', 'BOOLEAN', TRUE, 'SYSTEM', 'SYSTEM'),
    ('DEFAULT_CURRENCY', 'INR', 'Default currency code', 'STRING', TRUE, 'SYSTEM', 'SYSTEM'),
    ('DEFAULT_TIMEZONE', 'Asia/Kolkata', 'Default timezone', 'STRING', TRUE, 'SYSTEM', 'SYSTEM'),
    ('SMTP_HOST', 'localhost', 'SMTP host', 'STRING', TRUE, 'SYSTEM', 'SYSTEM'),
    ('SMTP_PORT', '587', 'SMTP port', 'NUMBER', TRUE, 'SYSTEM', 'SYSTEM'),
    ('SMTP_USERNAME', '', 'SMTP username', 'STRING', TRUE, 'SYSTEM', 'SYSTEM'),
    ('OTP_EXPIRY_SECONDS', '300', 'OTP expiry in seconds', 'NUMBER', TRUE, 'SYSTEM', 'SYSTEM'),
    ('MAX_LOGIN_ATTEMPTS', '5', 'Maximum failed login attempts', 'NUMBER', TRUE, 'SYSTEM', 'SYSTEM'),
    ('PASSWORD_RESET_EXPIRY_MINUTES', '30', 'Password reset token expiry', 'NUMBER', TRUE, 'SYSTEM', 'SYSTEM');

-- Seed countries
INSERT INTO country (code, name, phone_code, currency_code, created_by, modified_by)
VALUES
    ('IN', 'India', '+91', 'INR', 'SYSTEM', 'SYSTEM'),
    ('US', 'United States', '+1', 'USD', 'SYSTEM', 'SYSTEM'),
    ('AE', 'United Arab Emirates', '+971', 'AED', 'SYSTEM', 'SYSTEM');

-- Seed Indian states (sample)
INSERT INTO state (country_id, code, name, created_by, modified_by)
SELECT c.id, s.code, s.name, 'SYSTEM', 'SYSTEM'
FROM country c
CROSS JOIN (VALUES
    ('KA', 'Karnataka'),
    ('MH', 'Maharashtra'),
    ('TN', 'Tamil Nadu'),
    ('DL', 'Delhi'),
    ('TG', 'Telangana')
) AS s(code, name)
WHERE c.code = 'IN';

-- Seed districts (sample for Karnataka)
INSERT INTO district (state_id, code, name, created_by, modified_by)
SELECT st.id, d.code, d.name, 'SYSTEM', 'SYSTEM'
FROM state st
JOIN country c ON c.id = st.country_id
CROSS JOIN (VALUES
    ('BLR', 'Bengaluru Urban'),
    ('MYS', 'Mysuru'),
    ('MNG', 'Mangaluru')
) AS d(code, name)
WHERE c.code = 'IN' AND st.code = 'KA';

-- Seed lookup values
INSERT INTO lookup_value (category, code, name, sort_order, system_defined, created_by, modified_by)
VALUES
    ('GENDER', 'MALE', 'Male', 1, TRUE, 'SYSTEM', 'SYSTEM'),
    ('GENDER', 'FEMALE', 'Female', 2, TRUE, 'SYSTEM', 'SYSTEM'),
    ('GENDER', 'OTHER', 'Other', 3, TRUE, 'SYSTEM', 'SYSTEM'),
    ('DOCUMENT_TYPE', 'AADHAAR', 'Aadhaar', 1, TRUE, 'SYSTEM', 'SYSTEM'),
    ('DOCUMENT_TYPE', 'PAN', 'PAN Card', 2, TRUE, 'SYSTEM', 'SYSTEM'),
    ('DOCUMENT_TYPE', 'PASSPORT', 'Passport', 3, TRUE, 'SYSTEM', 'SYSTEM'),
    ('DOCUMENT_TYPE', 'DRIVING_LICENSE', 'Driving License', 4, TRUE, 'SYSTEM', 'SYSTEM'),
    ('PAYMENT_MODE', 'CASH', 'Cash', 1, TRUE, 'SYSTEM', 'SYSTEM'),
    ('PAYMENT_MODE', 'UPI', 'UPI', 2, TRUE, 'SYSTEM', 'SYSTEM'),
    ('PAYMENT_MODE', 'NEFT', 'NEFT/RTGS', 3, TRUE, 'SYSTEM', 'SYSTEM'),
    ('PAYMENT_MODE', 'CHEQUE', 'Cheque', 4, TRUE, 'SYSTEM', 'SYSTEM'),
    ('PAYMENT_MODE', 'CARD', 'Card', 5, TRUE, 'SYSTEM', 'SYSTEM');

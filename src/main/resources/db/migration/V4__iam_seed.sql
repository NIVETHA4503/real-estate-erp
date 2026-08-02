-- =============================================================================
-- IAM seed: demo tenant, roles, permissions, bootstrap admin
-- Password for admin user: ChangeMe@123
-- =============================================================================

INSERT INTO company (
    company_code, company_name, email, mobile, timezone, currency,
    subscription_plan, subscription_start_date, status,
    created_by, modified_by
) VALUES (
    'DEMO001', 'Demo Real Estate Co', 'admin@demo-realty.com', '9999999999',
    'Asia/Kolkata', 'INR', 'FREE', CURRENT_DATE, 'TRIAL',
    'SYSTEM', 'SYSTEM'
);

INSERT INTO permission (code, name, module, description, created_by, modified_by) VALUES
    ('IAM_USER_READ', 'View users', 'IAM', 'View company users', 'SYSTEM', 'SYSTEM'),
    ('IAM_USER_WRITE', 'Manage users', 'IAM', 'Create/update users', 'SYSTEM', 'SYSTEM'),
    ('IAM_ROLE_READ', 'View roles', 'IAM', 'View roles', 'SYSTEM', 'SYSTEM'),
    ('IAM_ROLE_WRITE', 'Manage roles', 'IAM', 'Manage roles and permissions', 'SYSTEM', 'SYSTEM'),
    ('COMPANY_READ', 'View company', 'COMPANY', 'View company profile', 'SYSTEM', 'SYSTEM'),
    ('COMPANY_WRITE', 'Manage company', 'COMPANY', 'Update company profile', 'SYSTEM', 'SYSTEM');

INSERT INTO role (code, name, description, system_role, created_by, modified_by) VALUES
    ('SUPER_ADMIN', 'Super Admin', 'Platform super administrator', TRUE, 'SYSTEM', 'SYSTEM'),
    ('COMPANY_ADMIN', 'Company Admin', 'Tenant administrator', TRUE, 'SYSTEM', 'SYSTEM'),
    ('COMPANY_USER', 'Company User', 'Standard tenant user', TRUE, 'SYSTEM', 'SYSTEM');

-- SUPER_ADMIN gets all permissions
INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM role r CROSS JOIN permission p
WHERE r.code = 'SUPER_ADMIN' AND r.deleted_at IS NULL AND p.deleted_at IS NULL;

-- COMPANY_ADMIN gets IAM + company permissions
INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM role r
JOIN permission p ON p.code IN (
    'IAM_USER_READ', 'IAM_USER_WRITE', 'IAM_ROLE_READ', 'COMPANY_READ', 'COMPANY_WRITE'
)
WHERE r.code = 'COMPANY_ADMIN' AND r.deleted_at IS NULL AND p.deleted_at IS NULL;

-- COMPANY_USER read-only company
INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM role r
JOIN permission p ON p.code IN ('COMPANY_READ', 'IAM_USER_READ')
WHERE r.code = 'COMPANY_USER' AND r.deleted_at IS NULL AND p.deleted_at IS NULL;

-- Bootstrap admin for DEMO001
INSERT INTO app_user (
    company_id, username, email, password_hash, first_name, last_name, mobile, status,
    created_by, modified_by
)
SELECT c.id, 'admin', 'admin@demo-realty.com',
       '$2a$10$kkSVnsbRP6nwMfsRJcsThuijmncutknUzuuPUbVu5LSCdpp4MQx.O',
       'Demo', 'Admin', '9999999999', 'ACTIVE', 'SYSTEM', 'SYSTEM'
FROM company c
WHERE c.company_code = 'DEMO001' AND c.deleted_at IS NULL;

INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id
FROM app_user u
JOIN company c ON c.id = u.company_id
JOIN role r ON r.code = 'COMPANY_ADMIN' AND r.deleted_at IS NULL
WHERE c.company_code = 'DEMO001' AND u.username = 'admin' AND u.deleted_at IS NULL;

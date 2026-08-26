-- Seed data for local development / demo. All seeded users share the password: password
-- BCrypt hash below is a well-known test hash for "password".
INSERT INTO app_users (employee_id, name, email, phone, password_hash, department, role, status, performance, avatar_url, joined_date) VALUES
('LIR-001', 'Krishna', 'krishna@lira.com', '9876543210', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Management', 'Project Manager', 'Active', 96, '/uploads/avatar1.jpg', '2026-01-10'),
('LIR-002', 'Asha Rao', 'asha.rao@lira.com', '9876500001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Development', 'Developer', 'Active', 88, NULL, '2026-02-01'),
('LIR-003', 'Rahul Iyer', 'rahul.iyer@lira.com', '9876500002', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Development', 'Developer', 'Active', 79, NULL, '2026-02-15'),
('LIR-004', 'Meera Nair', 'meera.nair@lira.com', '9876500003', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Design', 'UI/UX Designer', 'On Leave', 91, NULL, '2026-03-01');

INSERT INTO projects (name, code, description, status, progress, owner_id, manager_id, due_date) VALUES
('Velores Residence', 'VEL-001', 'Residential workspace delivery and readiness tracking.', 'In Progress', 82, 1, 1, '2026-09-25'),
('Harbor Analytics', 'HAR-002', 'Internal analytics platform for delivery metrics.', 'In Progress', 45, 1, 1, '2026-10-15'),
('Orion Mobile App', 'ORI-003', 'Cross-platform mobile companion app.', 'Delayed', 30, 2, 1, '2026-09-05'),
('Nimbus Migration', 'NIM-004', 'Cloud infrastructure migration project.', 'Completed', 100, 1, 1, '2026-07-01');

INSERT INTO project_members (project_id, user_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4),
(2, 1), (2, 2),
(3, 2), (3, 3),
(4, 1), (4, 4);

INSERT INTO tasks (project_id, developer_id, title, description, status, priority, start_date, due_date) VALUES
(1, 2, 'Build dashboard UI', 'Create the responsive dashboard experience.', 'In Progress', 'High', '2026-08-18', '2026-08-28'),
(1, 3, 'Wire up task board API', 'Connect Kanban board to backend endpoints.', 'To Do', 'Medium', '2026-08-25', '2026-09-03'),
(1, 4, 'Readiness metrics UI', 'Design readiness widgets for the readiness page.', 'MR Review', 'Medium', '2026-08-10', '2026-08-22'),
(1, 2, 'Fix login redirect bug', 'Resolve redirect loop after token refresh.', 'Done', 'High', '2026-08-01', '2026-08-05'),
(2, 2, 'Set up analytics schema', 'Design initial schema for metrics ingestion.', 'In Progress', 'High', '2026-08-15', '2026-09-01'),
(3, 3, 'Onboarding screen redesign', 'Refresh onboarding flow for the mobile app.', 'To Do', 'Low', '2026-08-20', '2026-09-10');

INSERT INTO notifications (user_id, icon, tone, title, message, read_at) VALUES
(1, 'fa-solid fa-circle-check', 'success', 'Task completed', 'Login module has been completed.', NULL),
(1, 'fa-solid fa-circle-exclamation', 'warning', 'Task overdue', 'Wire up task board API is past its due date.', NULL),
(1, 'fa-solid fa-user-plus', 'info', 'New team member', 'Meera Nair joined Velores Residence.', CURRENT_TIMESTAMP);

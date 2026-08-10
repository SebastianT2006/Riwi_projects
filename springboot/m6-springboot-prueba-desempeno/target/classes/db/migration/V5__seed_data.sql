INSERT INTO users (email, password_hash, full_name, role) VALUES
  ('admin@talentboard.com',     '$2a$10$qMR54p/ER/RZWsHCD3Q2i.zftoLl8nXG0GOU/S4.z6N6X7yat62Iq', 'Admin User',     'ADMIN'),
  ('recruiter@talentboard.com', '$2a$10$qMR54p/ER/RZWsHCD3Q2i.zftoLl8nXG0GOU/S4.z6N6X7yat62Iq', 'Jane Recruiter', 'RECRUITER'),
  ('candidate@talentboard.com', '$2a$10$qMR54p/ER/RZWsHCD3Q2i.zftoLl8nXG0GOU/S4.z6N6X7yat62Iq', 'John Candidate', 'CANDIDATE')
ON CONFLICT (email) DO NOTHING;
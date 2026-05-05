-- Create database
CREATE DATABASE notification_db;

-- Connect to database
\c notification_db;

-- Create table
CREATE TABLE workout_reminders (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL UNIQUE,
    reminder_hour INT NOT NULL CHECK (reminder_hour >= 0 AND reminder_hour <= 23),
    reminder_minute INT NOT NULL CHECK (reminder_minute >= 0 AND reminder_minute <= 59),
    is_enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_reminder_time ON workout_reminders(reminder_hour, reminder_minute, is_enabled);
CREATE INDEX idx_user_id ON workout_reminders(user_id);

-- Insert sample data
INSERT INTO workout_reminders (user_id, reminder_hour, reminder_minute, is_enabled) VALUES
('user-test-1', 8, 0, true),   -- 8h sáng
('user-test-2', 18, 30, true), -- 6h30 chiều
('user-test-3', 20, 0, false); -- 8h tối (disabled)

-- Query to check
SELECT * FROM workout_reminders;

-- Query to find reminders for specific time
SELECT * FROM workout_reminders 
WHERE reminder_hour = 8 AND reminder_minute = 0 AND is_enabled = true;

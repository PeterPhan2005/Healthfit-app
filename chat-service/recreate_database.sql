-- Drop and recreate chat database
DROP DATABASE IF EXISTS healthfit_chat;
CREATE DATABASE healthfit_chat;

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE healthfit_chat TO healthfit_user;

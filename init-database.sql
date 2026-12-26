CREATE USER event_db_user WITH PASSWORD 'event_secret_pwd';
CREATE DATABASE event_db OWNER event_db_user ;
\connect event_db
GRANT ALL ON SCHEMA public TO event_db_user;

CREATE USER booking_db_user WITH PASSWORD 'booking_secret_pwd';
CREATE DATABASE booking_db OWNER booking_db_user;
\connect booking_db
GRANT ALL ON SCHEMA public TO booking_db_user;

CREATE USER notification_db_user WITH PASSWORD 'notification_secret_pwd';
CREATE DATABASE notification_db OWNER notification_db_user;
\connect notification_db
GRANT ALL ON SCHEMA public TO notification_db_user;
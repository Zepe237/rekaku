-- Numéro de la référence du spectacle (EV-2027-000001)
CREATE SEQUENCE event_reference_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE event (
                       id               UUID         PRIMARY KEY,
                       reference        VARCHAR(20)  NOT NULL UNIQUE,
                       title            VARCHAR(150) NOT NULL,
                       description      TEXT,
                       category         VARCHAR(20)  NOT NULL,
                       venue_name       VARCHAR(255) NOT NULL,
                       city             VARCHAR(255) NOT NULL,
                       start_at         TIMESTAMP WITH TIME ZONE NOT NULL,
                       duration_minutes INTEGER      NOT NULL CHECK (duration_minutes BETWEEN 1 AND 600),
                       status           VARCHAR(20)  NOT NULL,
                       created_at       TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE seat (
                      id          UUID          PRIMARY KEY,
                      event_id    UUID          NOT NULL,
                      section     VARCHAR(50)   NOT NULL,
                      seat_row    VARCHAR(2)    NOT NULL,
                      seat_number INTEGER       NOT NULL CHECK (seat_number >= 1),
                      price       NUMERIC(10,2) NOT NULL CHECK (price >= 0),
                      CONSTRAINT fk_seat_event FOREIGN KEY (event_id) REFERENCES event (id) ON DELETE CASCADE,
                      CONSTRAINT uk_seat_position UNIQUE (event_id, section, seat_row, seat_number)
);
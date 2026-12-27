-- 1. Ajouter la colonne, nullable pour l'instant
ALTER TABLE event ADD COLUMN end_at TIMESTAMP WITH TIME ZONE;

-- 2. Remplir les spectacles qui existent déjà
UPDATE event
SET end_at = start_at + make_interval(mins => duration_minutes);

-- 3. Rendre la colonne obligatoire et cohérente
ALTER TABLE event ALTER COLUMN end_at SET NOT NULL;
ALTER TABLE event ADD CONSTRAINT ck_event_end_after_start CHECK (end_at > start_at);

-- 4. Index pour la recherche de conflits dans une salle
CREATE INDEX idx_event_venue_period ON event (venue_name, city, start_at, end_at);
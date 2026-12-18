-- Migration a executer une seule fois sur une base ProjectHub existante.
USE gestion_projets;

ALTER TABLE parametre
    ADD COLUMN date_limite_sujets DATETIME NULL;

ALTER TABLE groupe
    ADD COLUMN note DECIMAL(4,2) NULL,
    ADD COLUMN note_enseignant_id BIGINT UNSIGNED NULL,
    ADD CONSTRAINT chk_note_groupe
        CHECK (note IS NULL OR note BETWEEN 0 AND 20),
    ADD CONSTRAINT fk_note_enseignant
        FOREIGN KEY (note_enseignant_id)
        REFERENCES utilisateur(id)
        ON UPDATE CASCADE
        ON DELETE SET NULL;

ALTER TABLE sujet
    DROP INDEX uq_sujet_groupe;

CREATE TABLE fonctionnalite (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    groupe_id BIGINT UNSIGNED NOT NULL,
    nom VARCHAR(200) NOT NULL,
    terminee BOOLEAN NOT NULL DEFAULT FALSE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fonctionnalite_groupe
        FOREIGN KEY (groupe_id)
        REFERENCES groupe(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE = InnoDB;

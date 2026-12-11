-- ==========================================================
-- Projet : plateforme JEE de gestion des projets étudiants
-- SGBD   : MySQL 8+
-- Base   : gestion_projets
-- ==========================================================

-- Supprimer cette ligne si vous ne voulez pas recréer la base
CREATE DATABASE IF NOT EXISTS gestion_projets
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestion_projets;

-- ==========================================================
-- 1. TABLE UTILISATEUR
-- Contient l'enseignant et les étudiants
-- ==========================================================

CREATE TABLE utilisateur (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,

    identifiant_etudiant VARCHAR(30) NULL,

    nom VARCHAR(80) NOT NULL,
    prenom VARCHAR(80) NOT NULL,

    email VARCHAR(150) NOT NULL,
    mot_de_passe_hash VARCHAR(255) NOT NULL,

    role ENUM('ENSEIGNANT', 'ETUDIANT') NOT NULL,

    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_utilisateur_email
        UNIQUE (email),

    CONSTRAINT uq_identifiant_etudiant
        UNIQUE (identifiant_etudiant),

    CONSTRAINT chk_identifiant_selon_role
        CHECK (
            (role = 'ENSEIGNANT' AND identifiant_etudiant IS NULL)
            OR
            (role = 'ETUDIANT' AND identifiant_etudiant IS NOT NULL)
        )
) ENGINE = InnoDB;


-- ==========================================================
-- 2. TABLE GROUPE
-- Le numéro sera généré par l'application : 1, 2, 3...
-- ==========================================================

CREATE TABLE groupe (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,

    numero INT UNSIGNED NOT NULL,

    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_groupe_numero
        UNIQUE (numero),

    CONSTRAINT chk_numero_groupe
        CHECK (numero >= 1)
) ENGINE = InnoDB;


-- ==========================================================
-- 3. TABLE MEMBRE_GROUPE
-- Association entre un étudiant et son groupe
-- ==========================================================

CREATE TABLE membre_groupe (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,

    groupe_id BIGINT UNSIGNED NOT NULL,
    etudiant_id BIGINT UNSIGNED NOT NULL,

    date_adhesion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Un étudiant ne peut appartenir qu'à un seul groupe
    CONSTRAINT uq_membre_etudiant
        UNIQUE (etudiant_id),

    CONSTRAINT fk_membre_groupe
        FOREIGN KEY (groupe_id)
        REFERENCES groupe(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_membre_etudiant
        FOREIGN KEY (etudiant_id)
        REFERENCES utilisateur(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE INDEX idx_membre_groupe_groupe
    ON membre_groupe(groupe_id);


-- ==========================================================
-- 4. TABLE PARAMETRE
-- Une seule ligne doit exister : id = 1
-- ==========================================================

CREATE TABLE parametre (
    id TINYINT UNSIGNED PRIMARY KEY,

    nombre_max_membres TINYINT UNSIGNED NOT NULL DEFAULT 4,

    CONSTRAINT chk_parametre_unique
        CHECK (id = 1),

    CONSTRAINT chk_nombre_max_membres
        CHECK (nombre_max_membres BETWEEN 2 AND 10)
) ENGINE = InnoDB;

-- Paramètre initial : 4 membres maximum
INSERT INTO parametre (
    id,
    nombre_max_membres
)
VALUES (
    1,
    4
);


-- ==========================================================
-- 5. TABLE SUJET
-- Un seul sujet par groupe
-- ==========================================================

CREATE TABLE sujet (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,

    groupe_id BIGINT UNSIGNED NOT NULL,

    titre VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,

    statut ENUM(
        'EN_ATTENTE',
        'VALIDE',
        'REFUSE'
    ) NOT NULL DEFAULT 'EN_ATTENTE',

    date_soumission TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    date_modification TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    -- Un groupe possède un seul sujet
    CONSTRAINT uq_sujet_groupe
        UNIQUE (groupe_id),

    CONSTRAINT fk_sujet_groupe
        FOREIGN KEY (groupe_id)
        REFERENCES groupe(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE = InnoDB;


-- ==========================================================
-- 6. TABLE LIVRABLE
-- Un seul enregistrement de livrables par groupe
-- ==========================================================

CREATE TABLE livrable (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,

    groupe_id BIGINT UNSIGNED NOT NULL,

    chemin_rapport VARCHAR(500) NULL,
    lien_github VARCHAR(500) NULL,

    date_depot TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    -- Un seul ensemble de livrables par groupe
    CONSTRAINT uq_livrable_groupe
        UNIQUE (groupe_id),

    CONSTRAINT fk_livrable_groupe
        FOREIGN KEY (groupe_id)
        REFERENCES groupe(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE = InnoDB;


-- ==========================================================
-- 7. COMPTE ENSEIGNANT INITIAL
-- Le mot de passe doit être un hash BCrypt
-- ==========================================================

INSERT INTO utilisateur (
    identifiant_etudiant,
    nom,
    prenom,
    email,
    mot_de_passe_hash,
    role
)
VALUES (
    NULL,
    'Enseignant',
    'Principal',
    'enseignant@univ.tn',
    '$2a$12$aEewropFs/Mkg6yLDAUEfuNF4jdaIbTY0mXSyqQswxSf2Fdq7tN5u',
    'ENSEIGNANT'
);

-- Le hash ci-dessus correspond au mot de passe de démonstration :
-- password
-- Il doit être changé avant une utilisation réelle.


-- ==========================================================
-- 8. ÉTUDIANTS D'EXEMPLE
-- Mot de passe de démonstration : password
-- ==========================================================

INSERT INTO utilisateur (
    identifiant_etudiant,
    nom,
    prenom,
    email,
    mot_de_passe_hash,
    role
)
VALUES
(
    'ETU001',
    'Ahmed',
    'Sami',
    'sami.ahmed@etudiant.tn',
    '$2a$12$aEewropFs/Mkg6yLDAUEfuNF4jdaIbTY0mXSyqQswxSf2Fdq7tN5u',
    'ETUDIANT'
),
(
    'ETU002',
    'Ben Salem',
    'Amine',
    'amine.bensalem@etudiant.tn',
    '$2a$12$aEewropFs/Mkg6yLDAUEfuNF4jdaIbTY0mXSyqQswxSf2Fdq7tN5u',
    'ETUDIANT'
),
(
    'ETU003',
    'Mansour',
    'Nour',
    'nour.mansour@etudiant.tn',
    '$2a$12$aEewropFs/Mkg6yLDAUEfuNF4jdaIbTY0mXSyqQswxSf2Fdq7tN5u',
    'ETUDIANT'
);


-- ==========================================================
-- 9. UTILISATEUR MYSQL POUR DOCKER
-- À exécuter avec un compte administrateur MySQL
-- ==========================================================

CREATE USER IF NOT EXISTS 'projecthub'@'%'
IDENTIFIED BY 'projecthub123';

GRANT SELECT, INSERT, UPDATE, DELETE
ON gestion_projets.*
TO 'projecthub'@'%';

FLUSH PRIVILEGES;
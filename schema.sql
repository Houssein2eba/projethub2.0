-- ==========================================================
-- Projet : Plateforme JEE de gestion des projets etudiants
-- SGBD : MySQL 8+
-- Base : gestion_projets
-- Schema complet fusionne (nouvelle installation)
-- ==========================================================

CREATE DATABASE IF NOT EXISTS gestion_projets
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_projets;

-- 1. UTILISATEUR
CREATE TABLE utilisateur (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    identifiant_etudiant VARCHAR(30) NULL,
    nom VARCHAR(80) NOT NULL,
    prenom VARCHAR(80) NOT NULL,
    email VARCHAR(150) NOT NULL,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    role ENUM('ENSEIGNANT', 'ETUDIANT') NOT NULL,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_utilisateur_email UNIQUE (email),
    CONSTRAINT uq_identifiant_etudiant UNIQUE (identifiant_etudiant),
    CONSTRAINT chk_identifiant_selon_role CHECK (
        (role = 'ENSEIGNANT' AND identifiant_etudiant IS NULL)
        OR (role = 'ETUDIANT' AND identifiant_etudiant IS NOT NULL)
    )
) ENGINE = InnoDB;

-- 2. GROUPE : notation integree
CREATE TABLE groupe (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    numero INT UNSIGNED NOT NULL,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    note DECIMAL(4,2) NULL,
    note_enseignant_id BIGINT UNSIGNED NULL,
    CONSTRAINT uq_groupe_numero UNIQUE (numero),
    CONSTRAINT chk_numero_groupe CHECK (numero >= 1),
    CONSTRAINT chk_note_groupe CHECK (note IS NULL OR note BETWEEN 0 AND 20),
    CONSTRAINT fk_note_enseignant FOREIGN KEY (note_enseignant_id)
        REFERENCES utilisateur(id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE = InnoDB;

-- 3. MEMBRE_GROUPE
CREATE TABLE membre_groupe (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    groupe_id BIGINT UNSIGNED NOT NULL,
    etudiant_id BIGINT UNSIGNED NOT NULL,
    date_adhesion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_membre_etudiant UNIQUE (etudiant_id),
    CONSTRAINT fk_membre_groupe FOREIGN KEY (groupe_id)
        REFERENCES groupe(id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_membre_etudiant FOREIGN KEY (etudiant_id)
        REFERENCES utilisateur(id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB;
CREATE INDEX idx_membre_groupe_groupe ON membre_groupe(groupe_id);

-- 4. PARAMETRE : date limite integree
CREATE TABLE parametre (
    id TINYINT UNSIGNED PRIMARY KEY,
    nombre_max_membres TINYINT UNSIGNED NOT NULL DEFAULT 4,
    date_limite_sujets DATETIME NULL,
    CONSTRAINT chk_parametre_unique CHECK (id = 1),
    CONSTRAINT chk_nombre_max_membres CHECK (nombre_max_membres BETWEEN 2 AND 10)
) ENGINE = InnoDB;
INSERT INTO parametre (id, nombre_max_membres) VALUES (1, 4);

-- 5. SUJET : plusieurs propositions possibles par groupe
-- Pas de contrainte UNIQUE sur groupe_id
CREATE TABLE sujet (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    groupe_id BIGINT UNSIGNED NOT NULL,
    titre VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    statut ENUM('EN_ATTENTE', 'VALIDE', 'REFUSE') NOT NULL DEFAULT 'EN_ATTENTE',
    date_soumission TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_sujet_groupe FOREIGN KEY (groupe_id)
        REFERENCES groupe(id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB;

-- 6. FONCTIONNALITE : suivi de progression
CREATE TABLE fonctionnalite (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    groupe_id BIGINT UNSIGNED NOT NULL,
    nom VARCHAR(200) NOT NULL,
    terminee BOOLEAN NOT NULL DEFAULT FALSE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fonctionnalite_groupe FOREIGN KEY (groupe_id)
        REFERENCES groupe(id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB;

-- 7. LIVRABLE
CREATE TABLE livrable (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    groupe_id BIGINT UNSIGNED NOT NULL,
    chemin_rapport VARCHAR(500) NULL,
    lien_github VARCHAR(500) NULL,
    date_depot TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_livrable_groupe UNIQUE (groupe_id),
    CONSTRAINT fk_livrable_groupe FOREIGN KEY (groupe_id)
        REFERENCES groupe(id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB;

-- 8. COMPTE ENSEIGNANT DE DEMONSTRATION
-- Remplacer le mot de passe et ses informations avant mise en production.
INSERT INTO utilisateur (identifiant_etudiant, nom, prenom, email, mot_de_passe_hash, role)
VALUES (NULL, 'Enseignant', 'Principal', 'enseignant@univ.tn',
        '$2a$12$aEewropFs/Mkg6yLDAUEfuNF4jdaIbTY0mXSyqQswxSf2Fdq7tN5u', 'ENSEIGNANT');

-- 9. ETUDIANTS DE DEMONSTRATION
INSERT INTO utilisateur (identifiant_etudiant, nom, prenom, email, mot_de_passe_hash, role)
VALUES
('ETU001', 'Ahmed', 'Sami', 'sami.ahmed@etudiant.tn',
 '$2a$12$aEewropFs/Mkg6yLDAUEfuNF4jdaIbTY0mXSyqQswxSf2Fdq7tN5u', 'ETUDIANT'),
('ETU002', 'Ben Salem', 'Amine', 'amine.bensalem@etudiant.tn',
 '$2a$12$aEewropFs/Mkg6yLDAUEfuNF4jdaIbTY0mXSyqQswxSf2Fdq7tN5u', 'ETUDIANT'),
('ETU003', 'Mansour', 'Nour', 'nour.mansour@etudiant.tn',
 '$2a$12$aEewropFs/Mkg6yLDAUEfuNF4jdaIbTY0mXSyqQswxSf2Fdq7tN5u', 'ETUDIANT');

-- 10. UTILISATEUR MYSQL POUR DOCKER
-- A executer avec un compte administrateur MySQL.
-- Changer ce mot de passe de demonstration avant toute exposition reseau.
CREATE USER IF NOT EXISTS 'projecthub'@'%' IDENTIFIED BY 'projecthub123';
GRANT SELECT, INSERT, UPDATE, DELETE ON gestion_projets.* TO 'projecthub'@'%';
FLUSH PRIVILEGES;

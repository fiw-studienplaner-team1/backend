-- Reihenfolge ist wichtig (Subselects brauchen die Zeilen, die vorher eingefuegt wurden):
-- 1. Semester  2. Testkonten und ihre Rollen, Semesterplan der Test-Studentin
-- 3. Module + Beschreibungen  4. Modulangebote
-- 5. Belegung (braucht Plan und Modulangebot)  6. Voraussetzungen
-- Alle INSERTs sind wiederholbar (ON CONFLICT DO NOTHING).

/* TODO: Semester entstehen kuenftig ueber die App (config/StartupPreparation, SemesterService.getOrCreate).
   Diese Zeilen entfernen, sobald die Beispieldaten nicht mehr als Testdatenbank dienen. */
INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('WISE', 2025, '2025-10-01', '2026-03-31') ON CONFLICT DO NOTHING;
INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('SOSE', 2026, '2026-04-01', '2026-09-30') ON CONFLICT DO NOTHING;
INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('WISE', 2026, '2026-10-01', '2027-03-31') ON CONFLICT DO NOTHING;

-- Test-Studentin (nur fuer die Entwicklung): Login test@studyplanner.de / Passwort test1234 (Passwort als BCrypt-Hash)
INSERT INTO users (email_address, username, password, created_at) VALUES ('test@studyplanner.de', 'Test Studentin', '$2a$10$0nn4kRg3Agy3IAA2v3qTXuVNdRy8GAOX8DIeFQvXwFeO7xhItUfTe', NOW()) ON CONFLICT DO NOTHING;
INSERT INTO students (fk_user_id, study_mode, matriculation_semester) VALUES ((SELECT id FROM users WHERE email_address = 'test@studyplanner.de'), 'VOLLZEIT', (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2025)) ON CONFLICT DO NOTHING;
INSERT INTO semester_plans (target_ects, target_weekly_hours, fk_user_id, fk_semester_id, locked, semester_plan_type) VALUES (NULL, NULL, (SELECT id FROM users WHERE email_address = 'test@studyplanner.de'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026), FALSE, 'REGULAER') ON CONFLICT DO NOTHING;

-- Weitere Testkonten (nur fuer die Entwicklung), Passwort wie bei der Test-Studentin.
-- Ohne Eintrag in students, weil sie nicht studieren.
-- TODO: Vor dem Live-Gang alle Testkonten entfernen, das Passwort steht im oeffentlichen Repo.
INSERT INTO users (email_address, username, password, created_at) VALUES ('lehrende@studyplanner.de', 'Test Lehrende', '$2a$10$0nn4kRg3Agy3IAA2v3qTXuVNdRy8GAOX8DIeFQvXwFeO7xhItUfTe', NOW()) ON CONFLICT DO NOTHING;
INSERT INTO users (email_address, username, password, created_at) VALUES ('admin@studyplanner.de', 'Test Admin', '$2a$10$0nn4kRg3Agy3IAA2v3qTXuVNdRy8GAOX8DIeFQvXwFeO7xhItUfTe', NOW()) ON CONFLICT DO NOTHING;
INSERT INTO users (email_address, username, password, created_at) VALUES ('lehrende-admin@studyplanner.de', 'Test Lehrende und Admin', '$2a$10$0nn4kRg3Agy3IAA2v3qTXuVNdRy8GAOX8DIeFQvXwFeO7xhItUfTe', NOW()) ON CONFLICT DO NOTHING;

-- Rollen der Testkonten
INSERT INTO user_roles (fk_user_id, role, assigned_at) VALUES ((SELECT id FROM users WHERE email_address = 'lehrende@studyplanner.de'), 'LECTURER', NOW()) ON CONFLICT DO NOTHING;
INSERT INTO user_roles (fk_user_id, role, assigned_at) VALUES ((SELECT id FROM users WHERE email_address = 'admin@studyplanner.de'), 'ADMIN', NOW()) ON CONFLICT DO NOTHING;
INSERT INTO user_roles (fk_user_id, role, assigned_at) VALUES ((SELECT id FROM users WHERE email_address = 'lehrende-admin@studyplanner.de'), 'LECTURER', NOW()) ON CONFLICT DO NOTHING;
INSERT INTO user_roles (fk_user_id, role, assigned_at) VALUES ((SELECT id FROM users WHERE email_address = 'lehrende-admin@studyplanner.de'), 'ADMIN', NOW()) ON CONFLICT DO NOTHING;

-- Alle Konten ohne Rolle (Test-Studentin und aeltere Konten) bekommen STUDENT, sonst schlaegt ihr Login fehl.
-- Muss nach den Rollen der Testkonten stehen.
INSERT INTO user_roles (fk_user_id, role, assigned_at)
SELECT id, 'STUDENT', NOW() FROM users WHERE id NOT IN (SELECT fk_user_id FROM user_roles);

INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Programmierung 1','Prog1','B11',1,6,'PFLICHT',6,'WISE','SL_PCÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Rechnerarchitektur/Betriebssysteme','RABS','B12',1,5,'PFLICHT',4,'WISE','SL_PCÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Grundlegende Konzepte der Informatik','GKI','B13',1,5,'PFLICHT',4,'WISE','SL', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('BWL 1: Grundlagen der BWL','BWL1','B14',1,5,'PFLICHT',4,'WISE','SL', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Mathematik 1','Mathe1','B15',1,5,'PFLICHT',4,'WISE','SL_PÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('1. Fremdsprache 1','Sprache1','B16',1,4,'WAHLPFLICHT',4,'WISE','PÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Programmierung 2','Prog2','B21',2,5,'PFLICHT',4,'SOSE','SL_PCÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Mathematik 2','Mathe2','B22',2,6,'PFLICHT',4,'SOSE','SL_PÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Software-Engineering 1','SWE1','B23',2,5,'PFLICHT',4,'SOSE','SL_PCÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Webtechnologien','WebTech','B24',2,5,'PFLICHT',4,'SOSE','SL_PCÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('BWL 2: Rechnungswesen','BWL2','B25',2,5,'PFLICHT',4,'SOSE','SL_PÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('1. Fremdsprache 2','Sprache2','B26',2,4,'PFLICHT',4,'SOSE','PÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Data-Science','DS','B31',3,5,'PFLICHT',4,'WISE','SL_PCÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Software-Engineering 2','SWE2','B32',3,5,'PFLICHT',4,'WISE','SL_PCÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Datenbanksysteme','DB','B33',3,5,'PFLICHT',4,'WISE','SL_PCÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Softwareentwicklungsprojekt','Projekt','B34',3,10,'WAHLPFLICHT',0,'WISE','PS', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, weekly_hours, cycle, module_form, gradable) VALUES ('Softwareentwicklungsprojekt','Projekt','B34.1',3,0,4,'WISE','PS', false) ON CONFLICT DO NOTHING; -- TODO: bewertbar?
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, weekly_hours, cycle, module_form, gradable) VALUES ('Arbeitswelt IT','AWelt','B34.2',3,0,2,'WISE','PS', false) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, gradable) VALUES ('Projektmanagement','PM','B35',3,5,'PFLICHT',0,'WISE', false) ON CONFLICT DO NOTHING; -- TODO: bewertbar?
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, weekly_hours, cycle, module_form, gradable) VALUES ('Agiles Projektmanagement','Agile PM','B35.1',3,0,2,'WISE','PÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, weekly_hours, cycle, module_form, gradable) VALUES ('Konfliktmanagement und Mediation','Mediation','B35.2',3,0,2,'WISE','PÜ', false) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Wahlpflichtmodul (Wirtschafts-)Informatik 1','WP1','B41',4,5,'WAHLPFLICHT',4,'SONST','PCÜ', false) ON CONFLICT DO NOTHING; -- TODO: bewertbar?
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Wissenschaftliches Schreiben','WiSchr','B42',4,5,'PFLICHT',2,'SOSE','PÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, module_form, gradable) VALUES ('Fachpraktikum','Praktikum','B43',4,20,'WAHLPFLICHT',0,'PRAKTIKUM', false) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Human Computer Interaction','HCI','B51',5,5,'PFLICHT',4,'WISE','SL_PCÜ', false) ON CONFLICT DO NOTHING; -- TODO: bewertbar?
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Verteilte Systeme','VS','B52',5,5,'PFLICHT',4,'WISE','SL_PCÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Datenschutz und Datensicherheit','DaSchu','B53',5,5,'PFLICHT',4,'WISE','SL_PCÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Wahlpflichtmodul (Wirtschafts-)Informatik 2','WP2','B54',5,5,'WAHLPFLICHT',4,'SONST','PCÜ', false) ON CONFLICT DO NOTHING; -- TODO: bewertbar?
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Informatik und Gesellschaft','Info&Ges','B55',5,5,'PFLICHT',4,'WISE','SL', false) ON CONFLICT DO NOTHING; -- TODO: bewertbar?
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Projekte in der Wirtschaft','PidW','B56',5,6,'WAHLPFLICHT',4,'WISE','PS', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('Modellierung von Informationssystemen','MvI','B61',6,5,'PFLICHT',4,'SOSE','SL_PCÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form, gradable) VALUES ('BWL 3: Berufspraxis IT-Wirtschaft','BWL3','B62',6,5,'PFLICHT',2,'SOSE','PÜ', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, module_form, gradable) VALUES ('AWE-Modul 1','AWE1','B63',6,2,'WAHLPFLICHT',2,'PÜ', false) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, module_form, gradable) VALUES ('AWE-Modul 2','AWE2','B64',6,2,'WAHLPFLICHT',2,'PÜ', false) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, module_form, gradable) VALUES ('Bachelorseminar und Abschlusskolloquium','BA.Sem&Kol','B65',6,3,'PFLICHT',0,'BA', true) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, weekly_hours, module_form, gradable) VALUES ('Bachelorseminar','BA.Sem','B65.1',6,0,1,'PS', false) ON CONFLICT DO NOTHING; -- TODO: bewertbar?
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, module_form, gradable) VALUES ('Bachelorarbeit','BA','B66',6,12,'PFLICHT',0,'BA', true) ON CONFLICT DO NOTHING;

/* Modulbeschreibungen nach StuPO 2024 (aufbereitet). Stichpunkte durch Zeilenumbrueche getrennt. */
UPDATE modules SET
                   learning_content = 'Die Grundbausteine jedes Programms: Variablen, Datentypen, Schleifen, Bedingungen und Methoden
Objektorientierung: Programme aus Klassen und Objekten aufbauen, Code mit Vererbung wiederverwenden und Daten mit Kapselung schützen
Einfache Datenstrukturen wie Arrays (Listen fester Länge) und Collections (flexible Listen und Mengen)
Was ein Algorithmus ist und wie man einschätzt, ob er schnell oder langsam ist',
                   tools = 'Java
Eine Entwicklungsumgebung (IDE)
Debugger zum Fehlersuchen',
                   practical_skills = 'Eigene Programme schreiben, die Aufgaben lösen oder automatisieren
Fehler im Programm finden und so abfangen, dass es nicht abstürzt',
                   methodological_competence = 'Ein Problem in einzelne Schritte zerlegen und daraus einen Algorithmus machen
Systematisch nach Fehlern suchen (Debugging)'
WHERE module_number = 'B11';
UPDATE modules SET
                   learning_content = 'Woraus ein Computer besteht (Prozessor, Arbeitsspeicher, Festplatte, Ein- und Ausgabegeräte) und wie die Teile zusammenarbeiten
Was ein Betriebssystem macht: Programme starten und verwalten, Speicher verteilen, Dateien organisieren
Wie ein Betriebssystem schützt, wer worauf zugreifen darf',
                   tools = 'Echte PC-Hardware',
                   practical_skills = 'Einen PC auseinander- und wieder zusammenbauen
Herausfinden, ob ein Problem an der Hardware oder an der Software liegt, und es beheben',
                   methodological_competence = 'Ein Problem Schritt für Schritt eingrenzen, bis die Ursache klar ist
Verschiedene Lösungen vergleichen und Vor- und Nachteile abwägen'
WHERE module_number = 'B12';
UPDATE modules SET
                   learning_content = 'Die theoretischen Grundlagen der Informatik: Logik, Graphen (Punkte und Verbindungen, z. B. ein Straßennetz), formale Sprachen und Automaten (einfache Rechenmodelle)
Wie man Aussagen über Programme und Systeme beweist
Welche Probleme ein Computer grundsätzlich nicht lösen kann',
                   tools = NULL,
                   practical_skills = 'Ein Problem aus der Praxis exakt (formal) beschreiben
Mit dieser Beschreibung zeigen, dass ein System bestimmte Eigenschaften hat
Ausrechnen, wie viel Aufwand ein einfacher Algorithmus hat',
                   methodological_competence = 'Erkennen, zu welcher Art von Problem eine Aufgabe gehört, und sie mit der passenden Methode lösen
Algorithmen danach vergleichen, wie schnell sie sind'
WHERE module_number = 'B13';
UPDATE modules SET
                   learning_content = 'Wie Unternehmen und Märkte funktionieren: Angebot und Nachfrage, Konjunktur, Wirtschaftspolitik
Wie Unternehmen aufgebaut und organisiert sind
Führung und Management: Welche Führungsstile es gibt und was dahintersteckt
Personal, Investition und Finanzierung
Wie in Produktion, Logistik und Dienstleistung Werte entstehen
Grundlagen des Marketings',
                   tools = NULL,
                   practical_skills = 'Theorie aus dem Lehrbuch mit echten Beispielen und Studien verbinden',
                   methodological_competence = 'Im Team arbeiten
Wissenschaftlich recherchieren
Sich Wissen selbst erarbeiten und anderen erklären'
WHERE module_number = 'B14';
UPDATE modules SET
                   learning_content = 'Mengen, Relationen und Abbildungen: die Sprache, in der Mathe und Informatik Dinge beschreiben
Logik und Beweise, z. B. die vollständige Induktion (eine Aussage für alle Zahlen beweisen)
Teilbarkeit und Rechnen mit Resten, die Grundlage vieler Verschlüsselungen
Lineare Algebra: Vektoren und Matrizen
Wo Mathe in der Informatik steckt, z. B. in der RSA-Verschlüsselung',
                   tools = NULL,
                   practical_skills = 'Mathe nutzen, um Algorithmen und Datenstrukturen zu entwickeln und zu bewerten
Verstehen, wie Verschlüsselung mathematisch funktioniert
Vektoren und Matrizen für Aufgaben aus Grafik und Datenverarbeitung einsetzen',
                   methodological_competence = 'Sauber beweisen und logisch argumentieren'
WHERE module_number = 'B15';
UPDATE modules SET
                   learning_content = 'Die Fachsprache für Technik oder Wirtschaft in einer Fremdsprache
Niveau je nach Sprache: Englisch B2.1 (Technik); Französisch, Russisch oder Spanisch B1.2 (Wirtschaft); Deutsch als Fremdsprache B2.2 (Technik oder Wirtschaft, nur mit ausländischer Hochschulzugangsberechtigung)',
                   tools = NULL,
                   practical_skills = 'Fachtexte lesen und verstehen
Gespräche führen
Fachtexte schreiben
Über Fachthemen sprechen und präsentieren',
                   methodological_competence = 'Den eigenen Standpunkt zu einem Fachthema begründen und vertreten'
WHERE module_number = 'B16';
UPDATE modules SET
                   learning_content = 'Exceptions: wie Programme mit Fehlern umgehen, statt abzustürzen
Abstrakte Klassen und Interfaces: Baupläne, die festlegen, was eine Klasse können muss
Testen, vor allem Unit-Tests (kleine automatische Tests für einzelne Teile des Codes)
Grafische Benutzeroberflächen: Buttons, Fenster und was passiert, wenn man klickt',
                   tools = NULL,
                   practical_skills = 'Eigene Exceptions schreiben, damit das Programm robuster wird
Interfaces entwerfen und umsetzen
Eine komplette Anwendung mit Oberfläche planen, programmieren und testen',
                   methodological_competence = 'Programme systematisch testen'
WHERE module_number = 'B21';
UPDATE modules SET
                   learning_content = 'Wahrscheinlichkeitsrechnung: wie wahrscheinlich etwas ist und wie man das berechnet
Statistik: Daten auswerten und beschreiben
Grundlagen der Differentialrechnung (Ableitungen)',
                   tools = NULL,
                   practical_skills = 'Messdaten statistisch auswerten und mit Wahrscheinlichkeiten beschreiben
Mathe auf echte Fragen aus Data Science, Machine Learning und Wirtschaftsinformatik anwenden',
                   methodological_competence = 'Komplexe Probleme mit einem mathematischen Modell lösen
Daten statistisch auswerten und richtig deuten
Mathematisch argumentieren und beweisen'
WHERE module_number = 'B22';
UPDATE modules SET
                   learning_content = 'Wie Software entsteht: von der Idee über Planung, Bau und Test bis zur Wartung
Anforderungen: herausfinden, was eine Software können soll und für wen (Stakeholder)
Software entwerfen: erst grob, dann im Detail
Was gute Software ausmacht und warum sich Ziele manchmal widersprechen (z. B. schnell vs. sicher)',
                   tools = NULL,
                   practical_skills = 'Anforderungen sammeln, prüfen und sauber aufschreiben
Modelle zeichnen, die zeigen, wie eine Software aufgebaut ist und wie sie abläuft (z. B. UML)
Eine Software in sinnvolle Teile zerlegen
Testfälle formulieren',
                   methodological_competence = 'Agil mit Scrum entwickeln
Vorgehensmodelle vergleichen und das passende auswählen
Bewährte Lösungen für typische Probleme erkennen und nutzen (Entwurfsmuster)'
WHERE module_number = 'B23';
UPDATE modules SET
                   learning_content = 'Wie Internet und Web funktionieren
Client-Server-Prinzip: Der Browser (Client) fragt, der Server antwortet
Single-Page-Applications: Webseiten, die sich wie Apps anfühlen
REST-APIs: wie Frontend und Backend miteinander sprechen
Daten im Backend speichern, lesen, ändern und löschen (CRUD)',
                   tools = 'HTML, CSS und JavaScript
Angular
Node.js und Express.js
Datenbanken wie MongoDB',
                   practical_skills = 'Eine komplette Webanwendung mit Frontend, Backend und Datenbank programmieren
Webanwendungen für Laptop und Handy bereitstellen',
                   methodological_competence = 'Bestehende Webanwendungen systematisch untersuchen und testen'
WHERE module_number = 'B24';
UPDATE modules SET
                   learning_content = 'Buchführung: wie ein Unternehmen jede Einnahme und Ausgabe festhält
Jahresabschluss: die Bilanz am Ende des Jahres
Kostenrechnung: was etwas wirklich kostet
Controlling: wie Unternehmen ihre Zahlen steuern',
                   tools = NULL,
                   practical_skills = 'Buchungen aus verschiedenen Bereichen eines Unternehmens selbst machen
Beratungsleistungen in der Softwareentwicklung richtig verbuchen
Einen einfachen Jahresabschluss erstellen
Kosten berechnen, z. B. was die Herstellung eines Produkts kostet',
                   methodological_competence = 'Jahresabschlüsse lesen und verstehen
Die passende Methode wählen, um Kosten zu berechnen'
WHERE module_number = 'B25';
UPDATE modules SET
                   learning_content = 'Vertiefung der Fachsprache aus Fremdsprache 1, in derselben Sprache
Niveau je nach Sprache: Englisch B2.2 (Technik); Französisch, Russisch oder Spanisch B2.1 (Wirtschaft); Deutsch als Fremdsprache C1.1 (Technik oder Wirtschaft)',
                   tools = NULL,
                   practical_skills = 'Auch schwierige Fachtexte lesen und verstehen
In Fachdiskussionen mitreden
Klar gegliederte Fachtexte schreiben
Fachthemen präsentieren',
                   methodological_competence = 'Den eigenen Standpunkt vertreten und Vor- und Nachteile verschiedener Ansätze benennen'
WHERE module_number = 'B26';
UPDATE modules SET
                   learning_content = 'Was Data Science ist: aus Daten Wissen gewinnen
Machine Learning: Algorithmen, die aus Daten lernen
Statistische Methoden, um Daten zu analysieren und Vorhersagen zu treffen',
                   tools = 'Python',
                   practical_skills = 'Daten sammeln, aufräumen, umwandeln und auswerten
Ein Data-Science-Projekt von den Rohdaten bis zum Ergebnis durchziehen
Machine-Learning-Algorithmen auf echte Daten anwenden',
                   methodological_competence = 'Ergebnisse präsentieren und erklären
Kritisch prüfen, wie gut Daten und Modelle sind
Einschätzen, welche ethischen Folgen eine Datenanalyse haben kann'
WHERE module_number = 'B31';
UPDATE modules SET
                   learning_content = 'Moderne Software-Architekturen, z. B. Microservices (eine große Anwendung aus vielen kleinen Diensten)
Entwurfsmuster wie Singleton, Factory und Observer
Refactoring: Code verbessern, ohne dass sich sein Verhalten ändert
CI/CD und DevOps: Code automatisch testen und ausliefern
Login und Rechte: wer sich anmelden darf und was er dann darf',
                   tools = 'CI/CD-Pipelines
Cloud-Anbieter wie AWS oder Azure
Docker und Kubernetes (Software in Containern verpacken und betreiben)',
                   practical_skills = 'Neue Software entwerfen, programmieren und testen
Bestehende Software auf eine neue Architektur umbauen
Mit einer CI/CD-Pipeline arbeiten
Software in der Cloud und in Containern bereitstellen',
                   methodological_competence = 'Bestehenden Code analysieren und verbessern
Nach DevOps-Prinzipien arbeiten (Entwicklung und Betrieb gehen Hand in Hand)'
WHERE module_number = 'B32';
UPDATE modules SET
                   learning_content = 'Was Datenbanken sind und was sie können
ER-Diagramme: Daten und ihre Beziehungen als Bild planen
Relationale Algebra: die Mathe hinter Datenbankabfragen
Transaktionen: warum Daten auch bei Fehlern nicht kaputtgehen (ACID)',
                   tools = 'SQL
Ein modernes Datenbankmanagementsystem',
                   practical_skills = 'Eine Datenbank als ER-Diagramm planen und in Tabellen übersetzen
Tabellen anlegen und Daten einfügen, abfragen und ändern
Regeln festlegen, damit nur gültige Daten in die Datenbank kommen (Constraints)',
                   methodological_competence = 'Tabellen so aufbauen, dass nichts doppelt gespeichert wird (Normalformen)
Abfragen logisch aufbauen'
WHERE module_number = 'B33';
UPDATE modules SET
                   learning_content = 'Den kompletten Weg einer Software im Team: Anforderungen, Planung, Programmieren, Testen
Eine Anwendung mit Frontend, Backend und Datenbank entwerfen
Die eigene Software und ihre Schnittstellen dokumentieren
Agil im Team arbeiten',
                   tools = 'Team-Chats und Boards
Moderne Frameworks',
                   practical_skills = 'Im Team eine echte Anwendung bauen, testen und online stellen
Eine REST-API dokumentieren
Eure Ergebnisse präsentieren und verteidigen',
                   methodological_competence = 'Teamregeln aufstellen und mit Feedback und Retros verbessern
Fragen im Team diskutieren und Lösungen gemeinsam abwägen
Aufgaben und Zuständigkeiten transparent auf einem Board pflegen'
WHERE module_number = 'B34';
UPDATE modules SET
                   learning_content = 'Wie Arbeiten in der IT wirklich aussieht: bei Exkursionen in Unternehmen
Kontakte knüpfen: bei IT-Meetups, Konferenzen oder Treffen der Gesellschaft für Informatik
Von Menschen aus der IT-Branche lernen, z. B. durch Begleiten oder ein Interview
Abgleichen, was man im Studium lernt und was in der Praxis gebraucht wird (Technik, Abläufe, Methoden)',
                   tools = NULL,
                   practical_skills = 'Verschiedene Arbeitsfelder und Projekte in der IT einschätzen
Typische Karrierewege kennen und Ideen für die eigene Karriere entwickeln',
                   methodological_competence = 'Ein eigenes berufliches Netzwerk aufbauen und pflegen'
WHERE module_number = 'B34.2';
UPDATE modules SET
                   learning_content = 'Agile Methoden wie Scrum im Vergleich
Das agile Manifest, agile Prinzipien und den Scrum Guide
Welche Rollen es in agilen Projekten gibt (z. B. Product Owner, Scrum Master)
Anforderungen agil verwalten: Vorteile und typische Probleme
Lean: Verschwendung im Projekt erkennen und vermeiden
Motivation und Disziplin im Team
Meetings moderieren
Feedback geben und annehmen, gemeinsam zurückblicken (Reflexion)
Professionell mit Konflikten umgehen',
                   tools = 'Werkzeuge, um Anforderungen zu erfassen
Boards und Kollaborations-Tools',
                   practical_skills = 'Eine Vision und Ziele formulieren und prüfen, ob sie erreichbar sind
Anforderungen als Epics und User Stories aufschreiben und ordnen
Aufgaben und Zuständigkeiten auf einem Board pflegen',
                   methodological_competence = 'Agile Methoden wie Scrum anwenden
Teamregeln aufstellen und weiterentwickeln
Das eigene Handeln reflektieren und mit Feedback verbessern'
WHERE module_number = 'B35';
UPDATE modules SET
                   learning_content = 'Ein Thema nach Wahl vertiefen
Zur Wahl stehen: Machine Learning, Deep Learning, Datenbanken und Datenstrukturen, Datenschutz und Datensicherheit, IT-Security, Programmierung mit Python, DevOps, Cloud Computing, Microservice-Architekturen, Ethik in der Informatik, Business Intelligence, Design Patterns, Progressive Web Apps, Besondere Kapitel der (Wirtschafts-)Informatik
Pro Semester werden je zwei dieser Themen angeboten',
                   tools = NULL,
                   practical_skills = 'Schwierigere Probleme analysieren und Lösungswege entwickeln
Das Gelernte auf neue Fragen aus Praxis und Forschung anwenden',
                   methodological_competence = 'Die passenden Methoden und Werkzeuge kritisch auswählen
Selbst recherchieren, Wissen aufbereiten und präsentieren
Neue Trends kritisch einordnen'
WHERE module_number = 'B41';
UPDATE modules SET
                   learning_content = 'Wie wissenschaftliches Arbeiten funktioniert
Wie eine Bachelorarbeit aufgebaut ist
Forschungsmethoden wie Interviews und Umfragen',
                   tools = 'LaTeX (Textsatz für wissenschaftliche Arbeiten)
Literaturverwaltung (Programme, die Quellen sammeln und Zitate erstellen)',
                   practical_skills = 'Ein Ziel, eine Forschungsfrage und Hypothesen formulieren
Eine Idee für die Bachelorarbeit entwickeln und als Exposé (Plan der Arbeit) aufschreiben
Literatur gezielt suchen und richtig zitieren
Interviews und Umfragen planen, durchführen und auswerten
Klare wissenschaftliche Texte schreiben',
                   methodological_competence = 'Die eigene Arbeit und den Schreibprozess organisieren
Eigene Texte mit Feedback überarbeiten
Wissenschaftliche Präsentationen vorbereiten und halten'
WHERE module_number = 'B42';
UPDATE modules SET
                   learning_content = 'Wo und wie Informatik in Unternehmen eingesetzt wird
Typische Berufe in der Informatik
Wie technische, organisatorische, wirtschaftliche und soziale Abläufe in einem Betrieb zusammenhängen',
                   tools = NULL,
                   practical_skills = 'In einem echten Projekt im Unternehmen mitarbeiten',
                   methodological_competence = 'Mit Kundinnen und Kunden an konkreten Themen zusammenarbeiten'
WHERE module_number = 'B43';
UPDATE modules SET
                   learning_content = 'Wie Menschen mit Computern und Apps umgehen
Wie man testet, ob eine Oberfläche gut bedienbar ist, und welcher Test wann passt
Human-Centered Design: Software von Anfang an für die Menschen planen, die sie nutzen',
                   tools = 'Prototyping-Tools',
                   practical_skills = 'Eine gut bedienbare Oberfläche entwerfen und als Prototyp (klickbarer Entwurf) bauen
Oberflächen mit Nutzertests prüfen',
                   methodological_competence = 'Den passenden Test für eine Oberfläche auswählen
Nach Human-Centered Design vorgehen'
WHERE module_number = 'B51';
UPDATE modules SET
                   learning_content = 'Verteilte Systeme: Anwendungen, die auf vielen Rechnern gleichzeitig laufen
Wie diese Rechner miteinander kommunizieren
Wie sie sich abstimmen, z. B. wer was zuerst gemacht hat
Daten auf mehrere Rechner kopieren (Replikation) und trotzdem überall gleich halten (Konsistenz)
Grundlagen der Cloud am Beispiel eines Anbieters',
                   tools = 'Ein Cloud-Anbieter und seine Dienste',
                   practical_skills = 'Software auf mehreren Rechnern installieren, betreiben und verbessern
Cloud-Ressourcen einrichten und verwalten
Ein verteiltes System planen und umsetzen',
                   methodological_competence = 'Die passende Art der Kommunikation für eine Anforderung auswählen
Technische und organisatorische Probleme erkennen und lösen'
WHERE module_number = 'B52';
UPDATE modules SET
                   learning_content = 'Was IT-Sicherheit schützen soll: Vertraulichkeit, Integrität und Verfügbarkeit
Wie man Software von Anfang an sicher plant
Zugriffsrechte im Betriebssystem (Unix)
Verschlüsselung
Typische Angriffe auf Webanwendungen
Datenschutz nach DSGVO: Regeln für personenbezogene Daten',
                   tools = 'Antivirenprogramme',
                   practical_skills = 'Einfache Sicherheitslücken finden, die über Umwege Informationen verraten (Seitenkanäle)
Einschätzen, ob ein Antivirenprogramm gegen eine bestimmte Schadsoftware hilft',
                   methodological_competence = 'Sicherheitsrisiken einschätzen
Erkennen, was in Organisationen der IT-Sicherheit im Weg steht'
WHERE module_number = 'B53';
UPDATE modules SET
                   learning_content = 'Ein Thema nach Wahl vertiefen
Zur Wahl stehen: Machine Learning, Deep Learning, Datenbanken und Datenstrukturen, Datenschutz und Datensicherheit, IT-Security, Programmierung mit Python, DevOps, Cloud Computing, Microservice-Architekturen, Ethik in der Informatik, Business Intelligence, Design Patterns, Progressive Web Apps, Besondere Kapitel der (Wirtschafts-)Informatik
Pro Semester werden je zwei dieser Themen angeboten',
                   tools = NULL,
                   practical_skills = 'Schwierigere Probleme analysieren und Lösungswege entwickeln
Das Gelernte auf neue Fragen aus Praxis und Forschung anwenden',
                   methodological_competence = 'Die passenden Methoden und Werkzeuge kritisch auswählen
Selbst recherchieren, Wissen aufbereiten und präsentieren
Neue Trends kritisch einordnen'
WHERE module_number = 'B54';
UPDATE modules SET
                   learning_content = 'Wo Informatik und Gesellschaft heute aneinandergeraten und wie darüber diskutiert wird
Wie die Digitalisierung das Leben Einzelner und der Gesellschaft verändert
Berufsethik und Recht in der Informatik',
                   tools = NULL,
                   practical_skills = 'Über die gesellschaftliche Bedeutung von IT mitdiskutieren
Beim Entwickeln mitdenken, welche Folgen eine Software haben kann',
                   methodological_competence = 'Kritisch bewerten und diskutieren
Die eigene Rolle und Verantwortung als Informatiker*in reflektieren'
WHERE module_number = 'B55';
UPDATE modules SET
                   learning_content = 'Den kompletten Weg einer Software, diesmal für echte Kundinnen und Kunden
Anspruchsvollere Software-Architekturen entwerfen
Software und Schnittstellen dokumentieren
Verstehen, was Kundinnen und Kunden wirklich brauchen',
                   tools = 'Moderne Frameworks',
                   practical_skills = 'Mit einem externen Partner eine Software bauen, testen und ausliefern
Anforderungen an den Bedürfnissen der Kundschaft ausrichten
Eure Ergebnisse präsentieren und verteidigen',
                   methodological_competence = 'Professionell mit externen Partnern kommunizieren
Agil im Team entwickeln'
WHERE module_number = 'B56';
UPDATE modules SET
                   learning_content = 'Was Modellierung ist: Abläufe und Systeme als Diagramm darstellen
Verschiedene Modellierungstechniken und wofür man sie nutzt
Woran man erkennt, ob ein Prozessmodell korrekt ist',
                   tools = 'BPMN (Standard-Notation, um Geschäftsprozesse zu zeichnen)',
                   practical_skills = 'Geschäftsprozesse mit BPMN modellieren
Nachweisen, dass ein Prozessmodell richtig funktioniert',
                   methodological_competence = 'Die passende Modellierungstechnik auswählen
Prozessmodelle bewerten'
WHERE module_number = 'B61';
UPDATE modules SET
                   learning_content = 'Die eigene Karriere in der IT planen
Einschätzen, wie ein Arbeitgeber wirklich tickt (Unternehmenskultur und Werte)',
                   tools = NULL,
                   practical_skills = 'Bewerbungsunterlagen für unterschiedliche Arbeitgeber erstellen
Das eigene Profil reflektieren und erkennen, wo man sich weiterentwickeln kann',
                   methodological_competence = 'Eigene Ziele selbstbewusst vertreten
Netzwerken
Das eigene Kommunikations- und Verhandlungsverhalten reflektieren'
WHERE module_number = 'B62';
UPDATE modules SET
                   learning_content = 'Wie andere Fächer denken und arbeiten: Geistes-, Kommunikations-, Gesellschafts- und Kulturwissenschaften
Chancen und Probleme, wenn Menschen aus verschiedenen Fächern zusammenarbeiten',
                   tools = NULL,
                   practical_skills = NULL,
                   methodological_competence = 'Soziale und kommunikative Fähigkeiten stärken
Andere Kulturen besser verstehen'
WHERE module_number = 'B63';
UPDATE modules SET
                   learning_content = 'Wie andere Fächer denken und arbeiten: Geistes-, Kommunikations-, Gesellschafts- und Kulturwissenschaften
Chancen und Probleme, wenn Menschen aus verschiedenen Fächern zusammenarbeiten',
                   tools = NULL,
                   practical_skills = NULL,
                   methodological_competence = 'Soziale und kommunikative Fähigkeiten stärken
Andere Kulturen besser verstehen'
WHERE module_number = 'B64';
UPDATE modules SET
                   learning_content = 'Wie man eine wissenschaftliche Arbeit erstellt und verteidigt',
                   tools = NULL,
                   practical_skills = 'Ein Informatik-Thema aus der Praxis wissenschaftlich darstellen
Das eigene Vorgehen und die Ergebnisse präsentieren',
                   methodological_competence = 'Die eigenen Ergebnisse überzeugend begründen
Vorgehen und Ergebnisse bewerten und kritisch diskutieren'
WHERE module_number = 'B65';
UPDATE modules SET
                   learning_content = 'Ein eigenes Thema aus der Praxis eigenständig und wissenschaftlich bearbeiten',
                   tools = NULL,
                   practical_skills = 'Eine klar abgegrenzte Fragestellung aus der Praxis selbstständig lösen',
                   methodological_competence = 'Alles, was man im Studium gelernt hat, mit wissenschaftlichem Anspruch anwenden'
WHERE module_number = 'B66';

/* Modulangebote: WISE-Module im WiSe 2026/27, SOSE-Module im SoSe 2026 */
/* TODO: Modulangebote soll es hier eigentlich nicht geben, sie entstehen ueber
   ModuleOfferingService.ensureOfferings (beim Start fuer alle Semester). Entfernen, sobald die
   Beispieldaten nicht mehr als Testdatenbank dienen. Zusaetzliche Angebote ergaenzt der Start automatisch. */
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B11'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B12'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B13'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B14'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B15'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B16'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B23'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B24'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B25'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B26'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B32'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B33'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B34'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B34.1'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B34.2'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B35'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B35.1'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B35.2'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B42'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B51'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B52'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B53'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B55'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B56'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B61'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B62'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES ('Klausur', (SELECT id FROM modules WHERE module_number = 'B21'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES ('Klausur', (SELECT id FROM modules WHERE module_number = 'B22'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026)) ON CONFLICT DO NOTHING;
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES ('Hausarbeit oder Hackathon und Klausur', (SELECT id FROM modules WHERE module_number = 'B31'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;

-- Belegungen (Beispiel: Semesterplan 1)
INSERT INTO enrollments (fk_semester_plan_id, fk_module_offering_id) VALUES ((SELECT id FROM semester_plans WHERE fk_user_id = (SELECT id FROM users WHERE email_address = 'test@studyplanner.de') AND fk_semester_id = (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)), (SELECT id FROM module_offerings WHERE fk_module_id = (SELECT id FROM modules WHERE module_number = 'B12') AND fk_semester_id = (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026))) ON CONFLICT DO NOTHING;

INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B21','B11','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B21','B13','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B22','B15','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B23','B11','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B23','B13','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B24','B11','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B25','B14','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B26','B16','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B31','B13','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B31','B22','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B32','B23','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B33','B24','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B34','B11','NOTWENDIG') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B34','B21','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B34','B24','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B35','B23','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B51','B32','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B52','B24','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B52','B31','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B53','B12','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B53','B31','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B55','B42','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B56','B34','NOTWENDIG') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B56','B21','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B61','B33','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B61','B51','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B62','B14','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B62','B25','EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B65','B66','NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT') ON CONFLICT DO NOTHING;

INSERT INTO module_ects_prerequisites (fk_module_number, minimum_ects, prerequisite_mode) VALUES ('B43', 60, 'NOTWENDIG') ON CONFLICT DO NOTHING;
INSERT INTO module_ects_prerequisites (fk_module_number, minimum_ects, prerequisite_mode) VALUES ('B66', 141, 'NOTWENDIG') ON CONFLICT DO NOTHING;
INSERT INTO module_ects_prerequisites (fk_module_number, minimum_ects, prerequisite_mode) VALUES ('B66', 151, 'EMPFOHLEN') ON CONFLICT DO NOTHING;
INSERT INTO module_ects_prerequisites (fk_module_number, minimum_ects, prerequisite_mode) VALUES ('B65', 177, 'NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT') ON CONFLICT DO NOTHING;

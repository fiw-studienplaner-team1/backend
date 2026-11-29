INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('WISE', 2025, '2025-10-01', '2026-03-31') ON CONFLICT DO NOTHING;
INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('SOSE', 2026, '2026-04-01', '2026-09-30') ON CONFLICT DO NOTHING;
INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('WISE', 2026, '2026-10-01', '2027-03-31') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Programmierung 1','B11',1,6,'PFLICHT',6,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Rechnerarchitektur/Betriebssysteme','B12',1,5,'PFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Grundlegende Konzepte der Informatik','B13',1,5,'PFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('BWL 1: Grundlagen der BWL','B14',1,5,'PFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Mathematik 1','B15',1,5,'PFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('1. Fremdsprache 1','B16',1,4,'WAHLPFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Programmierung 2','B21',2,5,'PFLICHT',4,'SOSE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Mathematik 2','B22',2,6,'PFLICHT',4,'SOSE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Software-Engineering 1','B23',2,5,'PFLICHT',4,'SOSE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Webtechnologien','B24',2,5,'PFLICHT',4,'SOSE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('BWL 2: Rechnungswesen','B25',2,5,'PFLICHT',4,'SOSE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('1. Fremdsprache 2','B26',2,4,'PFLICHT',4,'SOSE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Data-Science','B31',3,5,'PFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Software-Engineering 2','B32',3,5,'PFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Datenbanksysteme','B33',3,5,'PFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Softwareentwicklungsprojekt','B34',3,10,'WAHLPFLICHT',0,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, weekly_hours, cycle) VALUES ('Softwareentwicklungsprojekt','B34.1',3,0,4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, weekly_hours, cycle) VALUES ('Arbeitswelt IT','B34.2',3,0,2,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Projektmanagement','B35',3,5,'PFLICHT',0,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, weekly_hours, cycle) VALUES ('Agiles Projektmanagement','B35.1',3,0,2,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, weekly_hours, cycle) VALUES ('Konfliktmanagement und Mediation','B35.2',3,0,2,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Wahlpflichtmodul (Wirtschafts-)Informatik 1','B41',4,5,'WAHLPFLICHT',4,'SONST') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Wissenschaftliches Schreiben','B42',4,5,'PFLICHT',2,'SOSE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours) VALUES ('Fachpraktikum','B43',4,20,'WAHLPFLICHT',0) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Human Computer Interaction','B51',5,5,'PFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Verteilte Systeme','B52',5,5,'PFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Datenschutz und Datensicherheit','B53',5,5,'PFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Wahlpflichtmodul (Wirtschafts-)Informatik 2','B54',5,5,'WAHLPFLICHT',4,'SONST') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Informatik und Gesellschaft','B55',5,5,'PFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Projekte in der Wirtschaft','B56',5,6,'WAHLPFLICHT',4,'WISE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Modellierung von Informationssystemen','B61',6,5,'PFLICHT',4,'SOSE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('BWL 3: Berufspraxis IT-Wirtschaft','B62',6,5,'PFLICHT',2,'SOSE') ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours) VALUES ('AWE-Modul 1','B63',6,2,'WAHLPFLICHT',2) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours) VALUES ('AWE-Modul 2','B64',6,2,'WAHLPFLICHT',2) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours) VALUES ('Bachelorseminar und Abschlusskolloquium','B65',6,3,'PFLICHT',0) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, weekly_hours) VALUES ('Bachelorseminar','B65.1',6,0,1) ON CONFLICT DO NOTHING;
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours) VALUES ('Bachelorarbeit','B66',6,12,'PFLICHT',0) ON CONFLICT DO NOTHING;
-- Test-Studentin (nur fuer die Entwicklung): Login test@studyplanner.de / Passwort test1234 (Passwort als BCrypt-Hash)
INSERT INTO users (email_address, username, password, created_at) VALUES ('test@studyplanner.de', 'Test Studentin', '$2a$10$0nn4kRg3Agy3IAA2v3qTXuVNdRy8GAOX8DIeFQvXwFeO7xhItUfTe', NOW()) ON CONFLICT DO NOTHING;
INSERT INTO students (fk_user_id, study_mode, matriculation_semester) VALUES ((SELECT id FROM users WHERE email_address = 'test@studyplanner.de'), 'Vollzeit', (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2025)) ON CONFLICT DO NOTHING;
INSERT INTO semester_plans (target_ects, target_weekly_hours, fk_user_id, fk_semester_id) VALUES (NULL, NULL, (SELECT id FROM users WHERE email_address = 'test@studyplanner.de'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)) ON CONFLICT DO NOTHING;
/* TODO: Semester entstehen kuenftig ueber die App (config/StartupPreparation, SemesterService.getOrCreate).
   Diese Zeilen entfernen, sobald die Beispieldaten nicht mehr als Testdatenbank dienen. */
INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('WISE', 2025, '2025-10-01', '2026-03-31');
INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('SOSE', 2026, '2026-04-01', '2026-09-30');
INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('WISE', 2026, '2026-10-01', '2027-03-31');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Programmierung 1','Prog1','B11',1,6,'PFLICHT',6,'WISE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Rechnerarchitektur/Betriebssysteme','RABS','B12',1,5,'PFLICHT',4,'WISE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Grundlegende Konzepte der Informatik','GKI','B13',1,5,'PFLICHT',4,'WISE','SL');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('BWL 1: Grundlagen der BWL','BWL1','B14',1,5,'PFLICHT',4,'WISE','SL');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Mathematik 1','Mathe1','B15',1,5,'PFLICHT',4,'WISE','SL_PÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('1. Fremdsprache 1','Sprache1','B16',1,4,'WAHLPFLICHT',4,'WISE','PÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Programmierung 2','Prog2','B21',2,5,'PFLICHT',4,'SOSE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Mathematik 2','Mathe2','B22',2,6,'PFLICHT',4,'SOSE','SL_PÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Software-Engineering 1','SWE1','B23',2,5,'PFLICHT',4,'SOSE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Webtechnologien','WebTech','B24',2,5,'PFLICHT',4,'SOSE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('BWL 2: Rechnungswesen','BWL2','B25',2,5,'PFLICHT',4,'SOSE','SL_PÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('1. Fremdsprache 2','Sprache2','B26',2,4,'PFLICHT',4,'SOSE','PÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Data-Science','DS','B31',3,5,'PFLICHT',4,'WISE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Software-Engineering 2','SWE2','B32',3,5,'PFLICHT',4,'WISE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Datenbanksysteme','DB','B33',3,5,'PFLICHT',4,'WISE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Softwareentwicklungsprojekt','Projekt','B34',3,10,'WAHLPFLICHT',0,'WISE','PS');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, weekly_hours, cycle, module_form) VALUES ('Softwareentwicklungsprojekt','Projekt','B34.1',3,0,4,'WISE','PS');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, weekly_hours, cycle, module_form) VALUES ('Arbeitswelt IT','AWelt','B34.2',3,0,2,'WISE','PS');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Projektmanagement','PM','B35',3,5,'PFLICHT',0,'WISE');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, weekly_hours, cycle, module_form) VALUES ('Agiles Projektmanagement','Agile PM','B35.1',3,0,2,'WISE','PÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, weekly_hours, cycle, module_form) VALUES ('Konfliktmanagement und Mediation','Mediation','B35.2',3,0,2,'WISE','PÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Wahlpflichtmodul (Wirtschafts-)Informatik 1','WP1','B41',4,5,'WAHLPFLICHT',4,'SONST','PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Wissenschaftliches Schreiben','WiSchr','B42',4,5,'PFLICHT',2,'SOSE','PÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, module_form) VALUES ('Fachpraktikum','Praktikum','B43',4,20,'WAHLPFLICHT',0,'PRAKTIKUM');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Human Computer Interaction','HCI','B51',5,5,'PFLICHT',4,'WISE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Verteilte Systeme','VS','B52',5,5,'PFLICHT',4,'WISE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Datenschutz und Datensicherheit','DaSchu','B53',5,5,'PFLICHT',4,'WISE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Wahlpflichtmodul (Wirtschafts-)Informatik 2','WP2','B54',5,5,'WAHLPFLICHT',4,'SONST','PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Informatik und Gesellschaft','Info&Ges','B55',5,5,'PFLICHT',4,'WISE','SL');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Projekte in der Wirtschaft','PidW','B56',5,6,'WAHLPFLICHT',4,'WISE','PS');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('Modellierung von Informationssystemen','MvI','B61',6,5,'PFLICHT',4,'SOSE','SL_PCÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle, module_form) VALUES ('BWL 3: Berufspraxis IT-Wirtschaft','BWL3','B62',6,5,'PFLICHT',2,'SOSE','PÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, module_form) VALUES ('AWE-Modul 1','AWE1','B63',6,2,'WAHLPFLICHT',2,'PÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, module_form) VALUES ('AWE-Modul 2','AWE2','B64',6,2,'WAHLPFLICHT',2,'PÜ');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, module_form) VALUES ('Bachelorseminar und Abschlusskolloquium','BA.Sem&Kol','B65',6,3,'PFLICHT',0,'BA');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, weekly_hours, module_form) VALUES ('Bachelorseminar','BA.Sem','B65.1',6,0,1,'PS');
INSERT INTO modules (name, short_name, module_number, recommended_semester, ects, module_type, weekly_hours, module_form) VALUES ('Bachelorarbeit','BA','B66',6,12,'PFLICHT',0,'BA');

/* Modulbeschreibungen nach StuPO 2024 (aufbereitet). Stichpunkte durch Zeilenumbrueche getrennt. */
UPDATE modules SET
                   learning_content = 'Grundkonzepte des Programmierens: Variablen, Datentypen, Schleifen, Bedingungen und Methoden
Objektorientierung: Klassen, Objekte, Vererbung, Datenkapselung und Polymorphie
Grundlegende Datenstrukturen wie Arrays und Collections
Algorithmen und wie man ihre Effizienz einschätzt',
                   tools = 'Java
Entwicklungsumgebung (IDE)
Debugging-Tools',
                   practical_skills = 'Eigene Programme schreiben, die Probleme lösen und Aufgaben automatisieren
Fehler im Programm finden und behandeln, damit es robust läuft',
                   methodological_competence = 'Probleme in Algorithmen übersetzen und effizient lösen
Systematisch Fehler suchen (Debugging)'
WHERE module_number = 'B11';
UPDATE modules SET
                   learning_content = 'Aufbau eines Computers: CPU, Hauptspeicher, Ein-/Ausgabegeräte und Speichermedien und wie sie zusammenspielen
Wie Betriebssysteme arbeiten: Prozess-, Speicher- und Dateiverwaltung
Sicherheit im Betriebssystem: Zugriffskontrolle, Authentifizierung und Datenschutz',
                   tools = 'PC-Hardware',
                   practical_skills = 'Einen Standard-PC auseinander- und wieder zusammenbauen
Hardware- und Softwareprobleme diagnostizieren und beheben',
                   methodological_competence = 'Probleme systematisch eingrenzen und ihre Ursache finden
Betriebssystemkonzepte und Architekturentscheidungen vergleichen und Vor- und Nachteile abwägen'
WHERE module_number = 'B12';
UPDATE modules SET
                   learning_content = 'Grundbegriffe aus Graphentheorie, Logik, formalen Sprachen, Automatentheorie und Berechenbarkeit
Beschreibungs-, Analyse- und Beweisverfahren aus Aussagenlogik, Graphentheorie und formalen Sprachen
Wo die Grenzen der Berechenbarkeit und Entscheidbarkeit liegen',
                   tools = NULL,
                   practical_skills = 'Anwendungsprobleme formal beschreiben
Eigenschaften von Systemen anhand formaler Beschreibungen nachweisen
Den Aufwand einfacher Algorithmen mathematisch berechnen',
                   methodological_competence = 'Typische Problemklassen erkennen und systematisch lösen
Algorithmen nach ihrem Aufwand einordnen und vergleichen'
WHERE module_number = 'B13';
UPDATE modules SET
                   learning_content = 'Grundmodelle wirtschaftlichen Handelns
Volkswirtschaftliche Grundbegriffe: Angebot und Nachfrage, Markt, Marktmodelle, Konjunktur und Wirtschaftspolitik
Aufbau- und Ablauforganisation von Unternehmen
Management, Führungsstile und Führungstheorien
Personalwirtschaft
Investition und Finanzierung
Wertschöpfung in Produktion, Logistik und Dienstleistung
Grundlagen des Marketings',
                   tools = NULL,
                   practical_skills = 'Theorie aus dem Lehrbuch mit Studien und Praxisbeispielen verknüpfen',
                   methodological_competence = 'Im Team arbeiten
Wissenschaftlich recherchieren
Sich Wissen selbst aneignen und anderen erklären'
WHERE module_number = 'B14';
UPDATE modules SET
                   learning_content = 'Mengenlehre, Relationen und Abbildungen
Logik und formale Beweise: Peano-Axiome, Deduktion und vollständige Induktion
Teilbarkeit, Restklassen und algebraische Strukturen wie Körper
Lineare Algebra: Vektoren, Matrizen und Vektorräume
Wo Mathe in der Informatik steckt, z. B. in der RSA-Verschlüsselung',
                   tools = NULL,
                   practical_skills = 'Mathematische Konzepte nutzen, um Algorithmen und Datenstrukturen zu entwickeln und zu bewerten
Kryptographische Verfahren mit Zahlentheorie analysieren
Lineare Algebra und Mengenlehre auf Probleme aus Computergrafik und Datenverarbeitung anwenden',
                   methodological_competence = 'Formal beweisen und logisch argumentieren'
WHERE module_number = 'B15';
UPDATE modules SET
                   learning_content = 'Einstieg in die Fachsprache Technik bzw. Wirtschaft
Niveau je nach Sprache: Englisch B2.1 Technik, Französisch/Russisch/Spanisch B1.2 Wirtschaft, Deutsch als Fremdsprache B2.2 Technik oder Wirtschaft (nur für Studierende mit ausländischer Hochschulzugangsberechtigung)',
                   tools = NULL,
                   practical_skills = 'Fachtexte lesen und verstehen
Gespräche führen
Fachtexte schreiben
Über Fachthemen sprechen und präsentieren',
                   methodological_competence = 'Den eigenen Standpunkt zu einem fachlichen Thema vertreten'
WHERE module_number = 'B16';
UPDATE modules SET
                   learning_content = 'Exceptions und Fehlerbehandlung
Abstrakte Klassen und Interfaces
Testarten, vor allem Unit-Tests
Grafische Benutzeroberflächen: Steuerelemente, Container und Ereignisbehandlung',
                   tools = NULL,
                   practical_skills = 'Eigene Exception-Klassen schreiben, damit Programme robuster werden
Interfaces entwerfen und implementieren
Eine vollständige Anwendung mit grafischer Oberfläche entwerfen, umsetzen und testen',
                   methodological_competence = 'Programme systematisch testen'
WHERE module_number = 'B21';
UPDATE modules SET
                   learning_content = 'Grundbegriffe von Stochastik, Statistik und Differentialrechnung
Zentrale Begriffe und Sätze der Wahrscheinlichkeitsrechnung',
                   tools = NULL,
                   practical_skills = 'Messdaten statistisch auswerten und mit Wahrscheinlichkeiten modellieren
Mathe auf Praxisprobleme aus Data Science, Machine Learning und Wirtschaftsinformatik anwenden',
                   methodological_competence = 'Komplexe Probleme mit mathematischen Modellen lösen
Daten statistisch analysieren und interpretieren
Mathematisch beweisen und argumentieren'
WHERE module_number = 'B22';
UPDATE modules SET
                   learning_content = 'Lebenszyklus von Software und Grundprinzipien des Software-Engineerings
Analyse: Vision, Stakeholder, Ziele, Arten von Anforderungen und Prototyping
Design (Grob- und Feinentwurf) und Test
Eigenschaften von Softwarearchitekturen
Qualitätsmerkmale von Software und typische Zielkonflikte',
                   tools = NULL,
                   practical_skills = 'Anforderungen erheben, prüfen und formal beschreiben
Statische und dynamische Modelle erstellen
Subsysteme, Komponenten und Module entwerfen
Testfälle formulieren',
                   methodological_competence = 'Agile Entwicklung mit Scrum
Vorgehensmodelle beurteilen und passend auswählen
Designprinzipien und Entwurfsmuster erkennen und einsetzen'
WHERE module_number = 'B23';
UPDATE modules SET
                   learning_content = 'Prinzipien von Internet und World Wide Web
Client-Server-Architekturen
Single-Page-Applications
REST-APIs
Datenbankanbindung im Backend (CRUD)',
                   tools = 'HTML, CSS und JavaScript
Angular
Node.js und Express.js
Datenbanken wie MongoDB',
                   practical_skills = 'Komplexe Webanwendungen nach dem Client-Server-Prinzip programmieren
Webanwendungen für Desktop und Mobilgeräte bereitstellen',
                   methodological_competence = 'Bestehende Webanwendungen systematisch analysieren und testen'
WHERE module_number = 'B24';
UPDATE modules SET
                   learning_content = 'Grundlagen von Buchführung, Jahresabschluss und Kostenrechnung
Aufbau eines Kostenrechnungssystems
Prozesse im Controlling',
                   tools = NULL,
                   practical_skills = 'Buchungsfälle aus verschiedenen Unternehmensbereichen selbst buchen
Beratungsleistungen in der Softwareentwicklung buchhalterisch abbilden
Einen einfachen Jahresabschluss komplett erstellen
Kosten verrechnen und kalkulieren (Herstell- und Selbstkosten)',
                   methodological_competence = 'Jahresabschlüsse lesen und interpretieren
Passende Verfahren der Kostenermittlung auswählen'
WHERE module_number = 'B25';
UPDATE modules SET
                   learning_content = 'Vertiefung der Fachsprache Technik bzw. Wirtschaft, aufbauend auf Fremdsprache 1
Niveau je nach Sprache: Englisch B2.2 Technik, Französisch/Russisch/Spanisch B2.1 Wirtschaft, Deutsch als Fremdsprache C1.1 Technik oder Wirtschaft',
                   tools = NULL,
                   practical_skills = 'Komplexe Fachtexte lesen und verstehen
An Fachdiskussionen teilnehmen
Fachtexte klar strukturiert schreiben
Fachthemen präsentieren',
                   methodological_competence = 'Den eigenen Standpunkt vertreten und Vor- und Nachteile verschiedener Ansätze benennen'
WHERE module_number = 'B26';
UPDATE modules SET
                   learning_content = 'Grundprinzipien und Techniken der Data Science
Algorithmen des maschinellen Lernens
Statistische Methoden für Analyse und Vorhersage',
                   tools = 'Python',
                   practical_skills = 'Daten verwalten, bereinigen, transformieren und analysieren
Den ganzen Data-Science-Prozess durchlaufen: von der Datenerfassung bis zur Interpretation
ML-Algorithmen auf echte Daten anwenden
Ein Data-Science-Projekt eigenständig planen und durchführen',
                   methodological_competence = 'Ergebnisse präsentieren und interpretieren
Qualität von Daten und Modellen kritisch bewerten
Ethische Folgen von Datenanalysen einschätzen'
WHERE module_number = 'B31';
UPDATE modules SET
                   learning_content = 'Fortgeschrittene Softwarearchitekturen wie Microservices und Serverless
Design Patterns, z. B. Singleton, Factory und Observer
Refactoring
CI/CD, DevOps und Cloud-native Entwicklung
Authentifizierung und Autorisierung',
                   tools = 'CI/CD-Pipelines
Cloud-Anbieter wie AWS und Azure
Docker und Kubernetes',
                   practical_skills = 'Neue Software entwerfen, implementieren und testen
Bestehende Software auf neue Architekturen wie Microservices umbauen
In einer CI/CD-Pipeline entwickeln
Software in die Cloud deployen und Cloud-Services nutzen
Software in Containern ausrollen',
                   methodological_competence = 'Bestehende Software analysieren und refaktorieren
Nach DevOps-Prinzipien arbeiten'
WHERE module_number = 'B32';
UPDATE modules SET
                   learning_content = 'Grundbegriffe und Funktionen von Datenbanksystemen
ER-Diagramme
Relationale Algebra
Transaktionen und ACID',
                   tools = 'SQL (DDL und DML)
Ein modernes Datenbankmanagementsystem',
                   practical_skills = 'Einen Datenbankentwurf als ER-Diagramm erstellen und in ein relationales Modell überführen
Ein Datenbankschema anlegen und Daten einfügen, abfragen und ändern
Integritätsbedingungen mit Constraints umsetzen',
                   methodological_competence = 'Tabellenentwürfe mit Normalformen bewerten und verbessern
Abfragen mit relationaler Algebra formulieren'
WHERE module_number = 'B33';
UPDATE modules SET
                   learning_content = 'Den ganzen Softwareentwicklungsprozess: Anforderungsanalyse, Konzeption, Implementierung und Test
Software- und Architekturentwurf
Client-Server-Architekturen mit Datenbankanbindung
Softwaredokumentation inkl. Schnittstellen
Agile Softwareentwicklung im Team',
                   tools = 'Kollaborationswerkzeuge wie Team-Chats und Boards
Moderne Frameworks',
                   practical_skills = 'Im Team eine Client-Server-Anwendung mit CRUD-Funktionen umsetzen, testen und deployen
Die Endpunkte einer REST-API dokumentieren
Team-Ergebnisse präsentieren und verteidigen',
                   methodological_competence = 'Teamregeln aufstellen und mit Reflexions- und Feedbackmethoden verbessern
Fragestellungen im Team diskutieren und Lösungen abwägen
Zuständigkeiten transparent über Boards pflegen'
WHERE module_number = 'B34';
UPDATE modules SET
                   learning_content = 'Agile Projektmanagement-Methoden im Vergleich
Agiles Manifest, agile Prinzipien und der Scrum Guide
Rollen in agilen Projekten
Agiles Anforderungsmanagement mit seinen Vorteilen und Problemfeldern
Lean und das Erkennen von Verschwendung (Waste)',
                   tools = 'Werkzeuge zum Erfassen von Anforderungen
Boards und Kollaborationswerkzeuge',
                   practical_skills = 'Vision und Ziele definieren und prüfen, ob sie erreichbar sind
Anforderungen als Epics und User Stories formulieren und strukturieren
Zuständigkeiten über Boards pflegen',
                   methodological_competence = 'Agile Methoden wie Scrum anwenden
Teamregeln aufstellen und weiterentwickeln
Eigenes Handeln reflektieren und mit Feedback verbessern'
WHERE module_number = 'B35';
UPDATE modules SET
                   learning_content = 'Vertiefte Kenntnisse in einem gewählten Bereich der (Wirtschafts-)Informatik
Wählbar: Machine Learning, Deep Learning, Datenbanken und Datenstrukturen, Datenschutz und Datensicherheit, IT-Security, Programmierung mit Python, DevOps, Cloud Computing, Micro-Service-Architekturen, Ethik in Informatik, Business Intelligence, Design Patterns, Progressive Web Apps, Besondere Kapitel der (Wirtschafts-)Informatik',
                   tools = NULL,
                   practical_skills = 'Komplexere Probleme analysieren und Lösungsstrategien entwickeln
Das Gelernte auf neue Fragestellungen aus Praxis und Forschung anwenden',
                   methodological_competence = 'Passende Methoden und Werkzeuge kritisch auswählen
Selbstständig recherchieren, Informationen aufbereiten und präsentieren
Aktuelle Trends kritisch einordnen und bewerten'
WHERE module_number = 'B41';
UPDATE modules SET
                   learning_content = 'Grundlagen des wissenschaftlichen Arbeitens und des Forschungsprozesses
Aufbau und Bestandteile einer Bachelorarbeit
Qualitative Forschungsmethoden wie Interviews und Umfragen',
                   tools = 'LaTeX
Literaturverwaltung',
                   practical_skills = 'Zielsetzung, Forschungsfrage und Hypothesen formulieren
Eine Idee für die Abschlussarbeit entwickeln und als Exposé ausarbeiten
Systematisch Literatur recherchieren und korrekt zitieren
Interviews und Umfragen konzipieren, durchführen und auswerten
Klare, wissenschaftlich fundierte Texte schreiben',
                   methodological_competence = 'Arbeit und Schreibprozess organisieren
Eigene Texte mit Feedback überarbeiten
Wissenschaftliche Präsentationen und Kolloquien vorbereiten und halten'
WHERE module_number = 'B42';
UPDATE modules SET
                   learning_content = 'Einsatzgebiete und Anforderungen der (Wirtschafts-)Informatik in der Praxis
Typische Berufsbilder in der Informatik
Technische, organisatorische, wirtschaftliche und soziale Zusammenhänge im Betrieb',
                   tools = NULL,
                   practical_skills = 'In betrieblichen Projekten mitarbeiten',
                   methodological_competence = 'Mit Kundinnen und Kunden an konkreten Themen zusammenarbeiten'
WHERE module_number = 'B43';
UPDATE modules SET
                   learning_content = 'Grundbegriffe der Mensch-Computer-Interaktion
Testverfahren für grafische Benutzeroberflächen und wann man welches einsetzt
Artefakte und Methoden des Human-Centered Design',
                   tools = 'Moderne Prototyping-Anwendungen',
                   practical_skills = 'Ergonomische Benutzeroberflächen konzipieren und als Prototyp umsetzen
Benutzeroberflächen mit gängigen Testverfahren evaluieren',
                   methodological_competence = 'Passende Testverfahren für eine Oberfläche auswählen
Human-Centered Design'
WHERE module_number = 'B51';
UPDATE modules SET
                   learning_content = 'Entwicklung und Betrieb verteilter Systeme
Software- und Systemarchitekturen verteilter Systeme
Kommunikation und Kommunikationsmuster
Koordination, z. B. mit Lamport-Zeitstempeln und Vektoruhren
Replikation, Konsistenzprotokolle und Replikatverwaltung
Grundlagen des Cloud Computings am Beispiel eines Cloud-Anbieters',
                   tools = 'Ein Cloud-Anbieter und seine Ressourcen',
                   practical_skills = 'Software in verteilten Systemen installieren, betreiben und optimieren
Cloud-Ressourcen verwalten und konfigurieren
Verteilte Systeme analysieren, planen und umsetzen',
                   methodological_competence = 'Passende Kommunikationsmuster für Anforderungen auswählen
Technische und organisatorische Probleme erkennen und Lösungen entwickeln'
WHERE module_number = 'B52';
UPDATE modules SET
                   learning_content = 'Grundbegriffe und Schutzziele der IT-Sicherheit
Designprinzipien des Security-Engineerings
Zugriffsschutz auf Betriebssystemebene (Unix)
Kryptographische Methoden
Einfache Angriffe auf Webanwendungen
Grundsätze der Verarbeitung personenbezogener Daten nach DSGVO',
                   tools = 'Antivirenprogramme',
                   practical_skills = 'Offensichtliche Seitenkanäle finden und ausnutzen
Einschätzen, ob ein Antivirenprogramm gegen eine bestimmte Malware hilft',
                   methodological_competence = 'Sicherheitsrisiken einschätzen
Hindernisse in Organisationen erkennen, die der IT-Sicherheit schaden'
WHERE module_number = 'B53';
UPDATE modules SET
                   learning_content = 'Vertiefte Kenntnisse in einem gewählten Bereich der (Wirtschafts-)Informatik
Wählbar: Machine Learning, Deep Learning, Datenbanken und Datenstrukturen, Datenschutz und Datensicherheit, IT-Security, Programmierung mit Python, DevOps, Cloud Computing, Micro-Service-Architekturen, Ethik in Informatik, Business Intelligence, Design Patterns, Progressive Web Apps, Besondere Kapitel der (Wirtschafts-)Informatik',
                   tools = NULL,
                   practical_skills = 'Komplexere Probleme analysieren und Lösungsstrategien entwickeln
Das Gelernte auf neue Fragestellungen aus Praxis und Forschung anwenden',
                   methodological_competence = 'Passende Methoden und Werkzeuge kritisch auswählen
Selbstständig recherchieren, Informationen aufbereiten und präsentieren
Aktuelle Trends kritisch einordnen und bewerten'
WHERE module_number = 'B54';
UPDATE modules SET
                   learning_content = 'Aktuelle Spannungsfelder zwischen Informatik und Gesellschaft und wie sie diskutiert werden
Auswirkungen der Digitalisierung auf Einzelne und die Gesellschaft
Berufsethos und Berufsrecht in der Informatik',
                   tools = NULL,
                   practical_skills = 'Aktuelle Themen zur gesellschaftlichen Bedeutung von IT-Systemen diskutieren
Folgen von IT-Systemen bei deren Gestaltung berücksichtigen',
                   methodological_competence = 'Kritisch bewerten und diskutieren
Die eigene Rolle und Verantwortung als Informatikerin reflektieren'
WHERE module_number = 'B55';
UPDATE modules SET
                   learning_content = 'Vertiefung des ganzen Softwareentwicklungsprozesses: Anforderungsanalyse, Konzeption, Implementierung und Test
Fortgeschrittener Software- und Architekturentwurf
Softwaredokumentation inkl. Schnittstellen
Die Bedürfnisse von Kundinnen und Kunden verstehen',
                   tools = 'Moderne Frameworks',
                   practical_skills = 'In einem Projekt mit externen Partnern Software umsetzen, testen und deployen
Eine Anforderungsanalyse an den Bedürfnissen der Kundschaft ausrichten
Team-Ergebnisse präsentieren und verteidigen',
                   methodological_competence = 'Professionell mit externen Partnern kommunizieren
Agile Softwareentwicklung im Team'
WHERE module_number = 'B56';
UPDATE modules SET
                   learning_content = 'Grundbegriffe der Modellierung
Modellierungstechniken und wofür man sie einsetzt
Korrektheitskriterien für Prozessmodelle',
                   tools = 'BPMN',
                   practical_skills = 'Geschäftsprozesse mit BPMN modellieren
Statische und dynamische Eigenschaften von Prozessmodellen nachweisen',
                   methodological_competence = 'Passende Modellierungstechniken auswählen
Prozessmodelle bewerten'
WHERE module_number = 'B61';
UPDATE modules SET
                   learning_content = 'Karriereplanung in der IT-Wirtschaft
Wie man Unternehmenskultur und gelebte Werte von Arbeitgebern einschätzt',
                   tools = NULL,
                   practical_skills = 'Bewerbungsunterlagen für verschiedene Adressaten erstellen
Das eigene Profil reflektieren und Entwicklungsmöglichkeiten ableiten',
                   methodological_competence = 'Eigene Ziele selbstbewusst vertreten
Netzwerken
Das eigene Kommunikations- und Verhandlungsverhalten reflektieren'
WHERE module_number = 'B62';
UPDATE modules SET
                   learning_content = 'Denk- und Herangehensweisen aus Geistes-, Kommunikations-, Gesellschafts- und Kulturwissenschaften
Chancen und Probleme interdisziplinärer Zusammenarbeit',
                   tools = NULL,
                   practical_skills = NULL,
                   methodological_competence = 'Soziale und kommunikative Kompetenzen
Andere Kulturen besser verstehen'
WHERE module_number = 'B63';
UPDATE modules SET
                   learning_content = 'Denk- und Herangehensweisen aus Geistes-, Kommunikations-, Gesellschafts- und Kulturwissenschaften
Chancen und Probleme interdisziplinärer Zusammenarbeit',
                   tools = NULL,
                   practical_skills = NULL,
                   methodological_competence = 'Soziale und kommunikative Kompetenzen
Andere Kulturen besser verstehen'
WHERE module_number = 'B64';
UPDATE modules SET
                   learning_content = 'Wie man eine wissenschaftliche Arbeit erstellt',
                   tools = NULL,
                   practical_skills = 'Praktische Informatik-Themen wissenschaftlich darstellen
Eigenen Ansatz und Ergebnisse präsentieren',
                   methodological_competence = 'Ergebnisse argumentativ begründen
Arbeitsansätze und Ergebnisse bewerten und kritisch diskutieren'
WHERE module_number = 'B65';
UPDATE modules SET
                   learning_content = NULL,
                   tools = NULL,
                   practical_skills = 'Eine klar abgegrenzte, praxisbezogene Problemstellung selbstständig bearbeiten',
                   methodological_competence = 'Erworbenes Fach- und Methodenwissen mit wissenschaftlichem Anspruch anwenden'
WHERE module_number = 'B66';

INSERT INTO semester_plans (target_ects, target_weekly_hours, fk_user_id, fk_semester_id) VALUES (NULL, NULL, 1, (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));

/* Modulangebote: WISE-Module im WiSe 2026/27, SOSE-Module im SoSe 2026 */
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

/* TODO: Modulangebote soll es hier eigentlich nicht geben, sie entstehen ueber
   ModuleOfferingService.ensureOfferings (beim Start fuer alle Semester). Entfernen, sobald die
   Beispieldaten nicht mehr als Testdatenbank dienen. Zusaetzliche Angebote ergaenzt der Start automatisch. */
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B11'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B12'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B13'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B14'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B15'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B16'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B23'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B24'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B25'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B26'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B32'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B33'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B34'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B34.1'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B34.2'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B35'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B35.1'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B35.2'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B42'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B51'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B52'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B53'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B55'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B56'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B61'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES (NULL, (SELECT id FROM modules WHERE module_number = 'B62'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES ('Klausur', (SELECT id FROM modules WHERE module_number = 'B21'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES ('Klausur', (SELECT id FROM modules WHERE module_number = 'B22'), (SELECT id FROM semesters WHERE cycle = 'SOSE' AND year = 2026));
INSERT INTO module_offerings (exam_type, fk_module_id, fk_semester_id) VALUES ('Hausarbeit oder Hackathon und Klausur', (SELECT id FROM modules WHERE module_number = 'B31'), (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B21','B11','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B21','B13','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B22','B15','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B23','B11','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B23','B13','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B24','B11','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B25','B14','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B26','B16','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B31','B13','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B31','B22','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B32','B23','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B33','B24','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B34','B11','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B34','B21','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B34','B24','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B35','B23','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B51','B32','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B52','B24','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B52','B31','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B53','B12','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B53','B31','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B55','B42','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B56','B34','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B56','B21','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B61','B33','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B61','B51','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B62','B14','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B62','B25','EMPFOHLEN');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B11','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B12','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B13','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B14','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B15','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B16','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B21','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B22','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B23','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B24','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B25','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B26','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B31','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B32','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B33','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B34','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B34.1','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B34.2','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B35','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B35.1','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B66','B35.2','NOTWENDIG');
INSERT INTO module_prerequisites (fk_successor_module_number, fk_predecessor_module_number, prerequisite_mode) VALUES ('B65','B66','NOTWENDIG');
-- Belegungen (Beispiel: Semesterplan 1)
INSERT INTO enrollments (fk_semester_plan_id, fk_module_offering_id) VALUES ((SELECT id FROM semester_plans WHERE fk_user_id = (SELECT id FROM users WHERE email_address = 'test@studyplanner.de') AND fk_semester_id = (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)), (SELECT id FROM module_offerings WHERE fk_module_id = (SELECT id FROM modules WHERE module_number = 'B12') AND fk_semester_id = (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026))) ON CONFLICT DO NOTHING;
INSERT INTO enrollments (fk_semester_plan_id, fk_module_offering_id) VALUES (1, (SELECT id FROM module_offerings WHERE fk_module_id = (SELECT id FROM modules WHERE module_number = 'B12') AND fk_semester_id = (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)));

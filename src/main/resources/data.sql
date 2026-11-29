/* TODO: Semester entstehen kuenftig ueber die App (config/StartupPreparation, SemesterService.getOrCreate).
   Diese Zeilen entfernen, sobald die Beispieldaten nicht mehr als Testdatenbank dienen. */
INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('WISE', 2025, '2025-10-01', '2026-03-31');
INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('SOSE', 2026, '2026-04-01', '2026-09-30');
INSERT INTO semesters (cycle, year, start_date, end_date) VALUES ('WISE', 2026, '2026-10-01', '2027-03-31');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Programmierung 1','B11',1,6,'PFLICHT',6,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Rechnerarchitektur/Betriebssysteme','B12',1,5,'PFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Grundlegende Konzepte der Informatik','B13',1,5,'PFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('BWL 1: Grundlagen der BWL','B14',1,5,'PFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Mathematik 1','B15',1,5,'PFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('1. Fremdsprache 1','B16',1,4,'WAHLPFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Programmierung 2','B21',2,5,'PFLICHT',4,'SOSE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Mathematik 2','B22',2,6,'PFLICHT',4,'SOSE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Software-Engineering 1','B23',2,5,'PFLICHT',4,'SOSE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Webtechnologien','B24',2,5,'PFLICHT',4,'SOSE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('BWL 2: Rechnungswesen','B25',2,5,'PFLICHT',4,'SOSE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('1. Fremdsprache 2','B26',2,4,'PFLICHT',4,'SOSE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Data-Science','B31',3,5,'PFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Software-Engineering 2','B32',3,5,'PFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Datenbanksysteme','B33',3,5,'PFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Softwareentwicklungsprojekt','B34',3,10,'WAHLPFLICHT',0,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, weekly_hours, cycle) VALUES ('Softwareentwicklungsprojekt','B34.1',3,0,4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, weekly_hours, cycle) VALUES ('Arbeitswelt IT','B34.2',3,0,2,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Projektmanagement','B35',3,5,'PFLICHT',0,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, weekly_hours, cycle) VALUES ('Agiles Projektmanagement','B35.1',3,0,2,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, weekly_hours, cycle) VALUES ('Konfliktmanagement und Mediation','B35.2',3,0,2,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Wahlpflichtmodul (Wirtschafts-)Informatik 1','B41',4,5,'WAHLPFLICHT',4,'SONST');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Wissenschaftliches Schreiben','B42',4,5,'PFLICHT',2,'SOSE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours) VALUES ('Fachpraktikum','B43',4,20,'WAHLPFLICHT',0);
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Human Computer Interaction','B51',5,5,'PFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Verteilte Systeme','B52',5,5,'PFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Datenschutz und Datensicherheit','B53',5,5,'PFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Wahlpflichtmodul (Wirtschafts-)Informatik 2','B54',5,5,'WAHLPFLICHT',4,'SONST');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Informatik und Gesellschaft','B55',5,5,'PFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Projekte in der Wirtschaft','B56',5,6,'WAHLPFLICHT',4,'WISE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('Modellierung von Informationssystemen','B61',6,5,'PFLICHT',4,'SOSE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours, cycle) VALUES ('BWL 3: Berufspraxis IT-Wirtschaft','B62',6,5,'PFLICHT',2,'SOSE');
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours) VALUES ('AWE-Modul 1','B63',6,2,'WAHLPFLICHT',2);
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours) VALUES ('AWE-Modul 2','B64',6,2,'WAHLPFLICHT',2);
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours) VALUES ('Bachelorseminar und Abschlusskolloquium','B65',6,3,'PFLICHT',0);
INSERT INTO modules (name, module_number, recommended_semester, ects, weekly_hours) VALUES ('Bachelorseminar','B65.1',6,0,1);
INSERT INTO modules (name, module_number, recommended_semester, ects, module_type, weekly_hours) VALUES ('Bachelorarbeit','B66',6,12,'PFLICHT',0);
INSERT INTO semester_plans (target_ects, target_weekly_hours, fk_user_id, fk_semester_id) VALUES (NULL, NULL, 1, (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026));

/* Modulangebote: WISE-Module im WiSe 2026/27, SOSE-Module im SoSe 2026 */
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

-- Belegungen (Beispiel: Semesterplan 1)
INSERT INTO enrollments (fk_semester_plan_id, fk_module_offering_id) VALUES (1, (SELECT id FROM module_offerings WHERE fk_module_id = (SELECT id FROM modules WHERE module_number = 'B12') AND fk_semester_id = (SELECT id FROM semesters WHERE cycle = 'WISE' AND year = 2026)));
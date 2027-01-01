# FIW-Studienplaner Backend

### Vorraussetzungen

	Java 21
	
	lokale PostgreSQL-Datenbank mit folgenden default-Werten:

```
    Datenbankname: studyplannerdb
    Datenbank-User: postgres
    Datenbank-Password: postgres
```

oder

	Zugang zu einer entfernten PostgreSQL-Datenbank über eine Datei mit dem Namen "application-local.properties" und folgendem Inhalt:

```
    POSTGRESQL_URL=jdbc:postgresql://<Datenbank-Server>:<port>/<Datenbank-Name>
    POSTGRESQL_USERNAME=<Datenbank-Username>
    POSTGRESQL_PASSWORD=<Datenpank-Password>
```

Die HTW-Datenbank liegt auf `ocean-pg.f4.htw-berlin.de` (Port 5432), angelegt über `ocean-jg.f4.htw-berlin.de`. Der alte Server `psql.f4.htw-berlin.de` wird abgeschaltet.

Erlaubte Frontend-Adressen (CORS) kommen aus `CORS_ALLOWED_ORIGINS`, kommagetrennt. Ohne Angabe gilt `http://localhost:4200`, lokal ist also nichts einzustellen. Auf dem Server steht in der `.env` `CORS_ALLOWED_ORIGINS=https://planit-fiw.f4.htw-berlin.de`.

### Mailversand

Nach der Registrierung verschickt das Backend eine Bestätigungs-Mail, nach dem Anlegen eines Lehrendenkontos durch Admins eine Einladungs-Mail. Die Zugangsdaten stehen lokal in der `application-local.properties` und auf dem Server in der `.env`, **nie im Repo**:

```
    MAIL_HOST=<Mailserver>
    MAIL_PORT=<Port>
    MAIL_USERNAME=<Username>
    MAIL_PASSWORD=<Passwort>
    MAIL_FROM=<Absenderadresse>
```

Bei Port 587 zusätzlich `MAIL_STARTTLS_REQUIRED=true` setzen, bei Port 465 `MAIL_SSL=true`.

Auf dem Server muss außerdem `FRONTEND_BASE_URL=https://planit-fiw.f4.htw-berlin.de` gesetzt sein, sonst zeigen die Links in den Mails auf `http://localhost:4200`.

Ohne diese Angaben startet das Backend trotzdem, verschickt aber keine Mails (Fehler im Log). Die Testkonten sind schon bestätigt.

### Herunterladen und ausführen

Im Terminal:

```
git clone https://github.com/fiw-studienplaner-team1/backend.git
```

In der Lieblings-IDE den entstandenen Ordner "/backend" als Projekt importieren
Falls entfernte Datenbank: In der IDE unter "/studyPlanner/src/main/resources/" die Datei `application-local.properties`
erstellen und in der oben genannten Form füllen. Falls der Server-Standort das erfordert, jetzt auch VPN einschalten.

Im Ordner backend im Terminal `./mvnw spring-boot:run` ausführen (unter Windows ruft man den Maven-Wrapper mit
`mvnw.cmd spring-boot:run` auf).

​Nun im Browser [localhost:8080/api](http://localhost:8080/api) aufrufen. Es erscheint vorläufig eine Fehlermeldung "Whitelabel Error
Page", die hier anzeigt, dass der Backend-Server läuft

**Alle Endpunkte beginnen mit `/api`** (gesetzt über `server.servlet.context-path` in `application.properties`),
z. B. `http://localhost:8080/api/modules`. In den Controllern steht das `/api` nicht, dort nur `/modules` usw.
Auf dem Server ist das Backend unter `https://planit-fiw.f4.htw-berlin.de/api/...` erreichbar.

## API-Dokumentation (Swagger UI)

Die API-Doku wird mit springdoc-openapi automatisch aus den Controllern und DTOs erzeugt.

1. Backend starten
2. Im Browser öffnen: http://localhost:8080/api/swagger-ui.html
3. Rohe OpenAPI-Spezifikation (JSON): http://localhost:8080/api/v3/api-docs

Jeder Endpunkt lässt sich dort über „Try it out“ direkt aufrufen.

**Konvention:** Controller geben konkrete DTOs zurück (kein `ResponseEntity<?>`),
damit Swagger die Request- und Response-Schemas anzeigt. Beschreibungen
(`@Operation`, `@Schema`) nur ergänzen, wo der Name nicht selbsterklärend ist.
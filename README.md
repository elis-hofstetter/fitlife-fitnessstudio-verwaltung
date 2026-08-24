# FitLife: Verwaltungssoftware für ein Fitnessstudio

Full-Stack-Webapplikation zur Verwaltung von Mitgliedern und deren Abonnements.
Semesterarbeit im Modul Internettechnologien an der FHNW (Wirtschaftsinformatik, FS 2026),
entstanden als Gruppenarbeit von Elis Hofstetter und Claudio Nicolosi.
Note 5.5

Umgesetzt mit **Java 11**, **Spring Boot 2.7**, **JPA/Hibernate** und einem
jQuery-Frontend, das über eine REST-API mit dem Backend kommuniziert.

![Mitgliederverwaltung mit Erfassungsformular und Übersichtstabelle](docs/screenshot-mitglieder.png)

*Mitgliederverwaltung: erfassen, bearbeiten, löschen*

![Abonnementverwaltung mit Zuordnung zum Mitglied](docs/screenshot-memberships.png)

*Abonnements mit Zuordnung zum Mitglied und serverseitig gesetztem Preis*

## Funktionsumfang

- Mitglieder anlegen, bearbeiten, löschen und auflisten
- Abonnements einem Mitglied zuordnen und verwalten
- Zwei Abo-Typen mit hinterlegter Preislogik: BASIC (CHF 39.00) und PREMIUM (CHF 69.00)
- Serverseitige Validierung des Abo-Typs, der Preis wird im Backend gesetzt und nicht im Frontend
- Aktiv/Inaktiv-Status für Mitglieder und Abonnements
- Testdatensätze werden beim Start automatisch angelegt

## Technologie-Stack

| Bereich       | Eingesetzt                                |
|---------------|-------------------------------------------|
| Sprache       | Java 11                                   |
| Framework     | Spring Boot 2.7.18 (Web, Data JPA)        |
| Persistenz    | JPA / Hibernate, H2 In-Memory-Datenbank   |
| Frontend      | HTML, CSS, JavaScript, jQuery 3.5.1       |
| Kommunikation | REST über HTTP + JSON (AJAX)              |
| Build         | Maven                                     |
| Tests         | JUnit 5 (Spring Boot Test)                |

## Schnellstart

Vorausgesetzt sind ein JDK 11 oder neuer sowie Maven.

```bash
git clone https://github.com/<benutzername>/fitlife.git
cd fitlife
mvn spring-boot:run
```

Anschliessend im Browser öffnen: <http://localhost:8080>

Die H2-Konsole ist unter <http://localhost:8080/h2-console> erreichbar
(JDBC-URL `jdbc:h2:mem:fitnessstudio`, Benutzer `sa`, kein Passwort).

Tests ausführen:

```bash
mvn test
```

## Architektur

Die Anwendung ist in Schichten aufgeteilt, jedes Paket entspricht einer Schicht:

```
src/main/
├── java/ch/fhnw/inttech/fitnessstudio/
│   ├── Application.java              Einstiegspunkt, legt Testdaten an
│   ├── service/                      REST-Schnittstelle
│   │   ├── MemberController.java
│   │   └── MembershipController.java
│   ├── business/                     Geschäftslogik
│   │   └── MembershipValidation.java Typprüfung und Preisermittlung
│   └── persistence/                  Datenhaltung
│       ├── Member.java               Entity
│       ├── Membership.java           Entity, @ManyToOne auf Member
│       ├── MemberRepository.java     JpaRepository
│       └── MembershipRepository.java JpaRepository
└── resources/
    ├── application.properties
    └── static/                       Präsentationsschicht
        ├── index.html
        ├── css/main.css
        └── js/main.js                AJAX-Aufrufe gegen die REST-API
```

Der Ablauf einer Anfrage: Das Frontend ruft per AJAX einen REST-Endpunkt auf, der
Controller nimmt die Anfrage entgegen, die Geschäftslogik prüft und ergänzt die Daten,
das Repository schreibt sie über JPA in die Datenbank, und dieselbe Kette zurück.

## REST-Schnittstelle

| Methode  | Pfad                                   | Zweck                                  |
|----------|----------------------------------------|----------------------------------------|
| `GET`    | `/api/members`                         | Alle Mitglieder abrufen                |
| `POST`   | `/api/members`                         | Mitglied anlegen                       |
| `PUT`    | `/api/members/{id}`                    | Mitglied aktualisieren                 |
| `DELETE` | `/api/members/{id}`                    | Mitglied löschen                       |
| `GET`    | `/api/memberships`                     | Alle Abonnements abrufen               |
| `POST`   | `/api/memberships/member/{memberId}`   | Abonnement für ein Mitglied anlegen    |
| `PUT`    | `/api/memberships/{id}`                | Abonnement aktualisieren               |
| `DELETE` | `/api/memberships/{id}`                | Abonnement löschen                     |

## Datenmodell

Ein Mitglied kann mehrere Abonnements haben, jedes Abonnement gehört zu genau einem
Mitglied (`@ManyToOne` von `Membership` auf `Member`).

| Member    |          | Membership  |                                  |
|-----------|----------|-------------|----------------------------------|
| id        | Integer  | id          | Integer                          |
| firstname | String   | type        | String, BASIC oder PREMIUM       |
| lastname  | String   | price       | double, wird serverseitig gesetzt |
| email     | String   | startDate   | String                           |
| active    | boolean  | endDate     | String                           |
|           |          | active      | boolean                          |
|           |          | member      | Member                           |

## Tests

`ApplicationTests` enthält fünf Tests: den Start des Spring-Kontexts sowie je zwei
Tests für die Typprüfung und die Preisermittlung. Getestet wird bewusst auch der
ungültige Typ `VIP`, denn obwohl das Frontend nur BASIC und PREMIUM zur Auswahl stellt,
darf sich das Backend nicht darauf verlassen.

## Korrekturen nach der Abgabe

Das Projekt wurde im Mai 2026 abgegeben und anschliessend für die Veröffentlichung
nochmals überarbeitet. Korrigiert wurden:

- **Verlorene Zuordnung beim Bearbeiten eines Abonnements.** Das Frontend sendet beim
  Aktualisieren kein Mitglied mit, der Controller speicherte das Objekt aber unverändert.
  Dadurch wurde die bestehende Zuordnung auf `null` gesetzt. Der Controller übernimmt die
  Zuordnung jetzt aus dem gespeicherten Datensatz.
- **Leerer Fehlerblock beim Löschen eines Abonnements.** Fehler wurden stillschweigend
  verworfen und werden jetzt gemeldet.
- **Suche über die gesamte Tabelle.** Das Laden aller Mitglieder mit anschliessender
  Schleife wurde durch `findById` ersetzt, ergänzt um eine Prüfung, ob das Mitglied
  überhaupt existiert.
- **Fest verdrahtete Server-Adresse.** Die API-Basis im Frontend war auf
  `http://localhost:8080` gesetzt und ist jetzt relativ (`/api`), damit die Anwendung
  unabhängig von Host und Port läuft.
- **Testdaten anonymisiert.** Die ursprünglichen Datensätze enthielten reale
  E-Mail-Adressen und wurden durch fiktive Personen ersetzt.
- Kleinere Korrekturen im Frontend: Beim Bearbeiten eines Abonnements wird das zugehörige
  Mitglied im Auswahlfeld vorausgewählt, und die Bestätigung nach dem Löschen eines
  Mitglieds blendet sich wie die übrigen Meldungen automatisch aus.

## Bekannte Schwächen

Das Projekt entstand im vierten Semester unter Zeitvorgabe. Diese Punkte würde ich
heute anders lösen:

- **Fehler werden als Text mit Status 200 zurückgegeben.** Die Controller antworten
  mit `"Fehler: ..."` statt mit einem passenden HTTP-Statuscode. Sauber wäre
  `ResponseEntity` mit Status 400.
- **Datumsfelder sind Strings.** `LocalDate` wäre der richtige Typ und würde
  Validierung und Vergleiche ermöglichen.
- **Controller greifen direkt auf die Repositories zu.** Eine eigene Service-Schicht
  zwischen Controller und Persistenz wäre die konsequentere Trennung.
- **`@CrossOrigin` erlaubt alle Quellen.** Für eine lokale Demo unproblematisch, für
  den Produktivbetrieb müsste das eingeschränkt werden.
- **Keine Authentifizierung.** Alle Endpunkte sind offen zugänglich.
- **Die Datenbank läuft im Arbeitsspeicher** (`ddl-auto=create-drop`). Beim Neustart
  gehen alle Daten verloren und die Testdaten werden neu angelegt. Für eine Demo ist das
  gewollt, für den echten Einsatz nicht.

## Dokumentation

Die Projektdokumentation liegt unter [`docs/Projektdokumentation.pdf`](docs/Projektdokumentation.pdf).
Sie beschreibt den Stand bei der Abgabe im Mai 2026 und wurde bewusst nicht nachträglich
angepasst. Die unter „Korrekturen nach der Abgabe“ aufgeführten Änderungen sind darin
folglich noch nicht enthalten, weshalb einzelne Codebeispiele vom aktuellen Stand des
Repositorys abweichen.

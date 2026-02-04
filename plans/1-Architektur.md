# Architektur

## Tech-Stack

- Client-Server Desktop-Applikation auf Basis von Java 24 LTS
- Build-System: Gradle 8.14 (benoetigt fuer Support von Java 24)
- GUI mit Java Swing
- Kommunikation via JSON über Java Netzwerk Sockets
- JSON-Parsing und JSON-Generierung via moshi
- Klassisches MVC-Pattern mit den typischen Einschraenkungen von Java Swing (anonyme Klassen fuer Controller etc.)
- Code-Formatierung nach Google Java Format
- Statische Checks für Codequality: Checkstyle mit standard-checks (google-java-format-Konform!)



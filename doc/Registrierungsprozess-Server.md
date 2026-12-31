# Standard-Registrierungsprozess

## Regeln für die Implementierung, gültig für alle Schritte
- Test werden als JGiven-Tests geschrieben
- Methoden der Stages (Given und When) haben maximal einen Parameter
- Lagere Abhängigkeiten aus, stelle sie separat unter Test

## Gegebenheiten
- es gibt eine Nutzerin ("Emma"), die mit einem Endgerät mit ihrem Server verbunden ist
- es existiert ein Nutzer ("Bjarne") mit einem Endgerät, der auf Emma's Daten zugreifen möchte (und, bezogen auf Emma's Person, auch darf/soll )
- Emma hat Bjarne die Adresse und auch die EInmal-ID Bjarne mitgeteilt, Bjarne hat eine (ungesicherte) Verbindung zu Emma's Server aufgebaut

## Registrierungsprozess

Nach dem Austausch der Schlüssel wird nur noch verschlüsselt und signiert gesendet. Fehlende oder fehlerhafte Signatur führt zum Ignoriern der Nachricht, es wird dann weiter auf die korrekte Nachricht gewartet. Wenn die DAten nicht entschlüsselt werden können wird die NAchricht ebenfalls verworfen. In allen diesen Fällen wird eine Bitte um Wiederholung der letzten Nachricht gesendet.

### (A) Registrierung von Bjarne mit eigenem Home-Server
1. Bjarne schickt die übermittelte Einmal-ID
2. Bjarne erstellt einen Schlüssel und schickt den öffentlichen Teil an den Server
3. Der Server erstellt einen Schlüssel und sendet den öffentlichen Teil an das Endgerät von Bjarne
4. Bjarne schickt sein (vorher erstelltes) Verbindungszertifikat verschlüsselt und signiert an den Server
5. Der Server prüft die Signatur (Abbruch der Verbindung, wenn fehlerhaft)
6. Der Server sendet ein anderes (vorher erstelltes) Verbindungszertifikat an Bjarne (ebenfalls verschlüsselt und signiert)
7. Bjarnes Endgerät prüft die Signatur (Abbruch der Verbindung, wenn fehlerhaft)
8. Bjarnes Endgerät schickt die User-ID des Benutzers zusammen mit den minimalen Informationen (Vorname, Nachname,Geschlecht,...) an Emma's Server
9. Bjarnes Endgerät schickt das Zertifikat an seinen eigenen Server (Verbindung existiert schon)
10. Emma's Server legt einen Eintrag für diesen Benutzer an, der noch keine Lese- oder Schreibrechte beko...mmt - das muss manuell im Nachgang durch Emma selbst erfolgen
11. Emma's Server bestätigt die Anlage des Benutzers gegenüber Bjarnes Endgerät. Es wird kein Passwort bei Emma gespeichert!
12. Emma's Server sendet ein Zertifikat zur Verbindung von Bjarnes-Home-Server zu Emma's Server
13. Bjarnes Endgerät leitet das Zertifikat an seinen Home-Server weiter und erhält ein Zertifikat, mit dem Emma's Server sich ausweisen kann.
14. Das Zertifikat seines Home-Servers wird von Bjarnes Endgerät an Emma's Server unter Angabe der Verbindungs-Url (mit Portangabe) gesendet
15. Emma's Server legt die Informationen ab und bestätigt die Zertifikatsübermittlung
16. Bjarne fordert die Beendigung der Verbindung bei Emma's Server an
17. Emma's Server betätigt und schließt dann die Verbindung

### (B) Registrierung von Bjarne als komplett neuer Nutzer (ohne eigenen Home-Server)
in Schritt 7 schickt Bjarne eine Anforderung nach einer User-ID: Damit wird Emma's Server zu seinem Home-Server:
9a. Bjarnes Endgerät sendet die Anforderung einer User-ID
10a. Emma's Server legt einen User-Eintrag an, schafft eine eigene Umgebung (falls sich eine Frau auf diese Art anmeldet kann sie ihre Temperatur- und sonstigen Daten unabhängig von Emma speichern; Bjarne als Mann kann ebenfalls bestimmte Daten unabhängig von Emma ablegen). Außerdem werden auch hier die Rechte-Einträge angelegt (im Ausgangszustand hat Bjarne keine Rechte auf Emma's Daten).
11a. Emma's Server bestätigt die Anlage mit der Übermittlung der User-ID
12a. Bjarnes Server schickt das Passwort für den Benutzer
13a. Entspricht das Passwort nicht den Regeln erfolgt eine Zurückweisung (als Nachricht) - Bjarne muss ein besseres Passwort wählen. Nach der Eingabe fährt Bjarnes Endgerät mit Schritt 10a fort. Ist das Passwort zulässig wird es - verschlüsselt - abgelegt.
14a. Emma's Server schickt eine Bestätigung, dass das Passwort akzeptiert wurde, und sendet die Verbindungs-URL samt Port (der ist anders, weil sich von nun an die Verbindung über die Zertifikate absichert) mit.
15a. Bjarnes Client legt das Zertifikat ab und legt die Adresse zu Emma's Server ebenfalls ab (das ist von nun an sein Home-Server).
16a. Bjarnes Client fordert die Beendigung der Verbindung
17a. Emma's Server schließt die Verbindung
18a. Bjarnes Client schließt die Verbindung.

## Regeln
1. Verschlüsselung, Entschlüsselung sowie Signieren und Signaturprüfung und auch Erstellen der Schlüssel sind separate Abhängigkeiten. Erstelle die drei Interfaces in Common und nutze sie später.  Sie sind nicht Teil der derzeitigen Aufgabe; erstelle Mocks/Fakes, wo nötig und prüfe den Aufruf derselben, wo erforderlich.
2. Die gesamte Konversation wird von einer Implementation von org.trusky.common.api.network.message.conversations.CommonConversation kontrolliert. Sie gehört zum Server muss also dort unter org.trusky.gbserver.impl.network.message.conversations angelegt werden. Erstelle dazu ein Interface RegistrationConversation, dass von CommonConversation erbt uns durch RegistrationConversationImpl im Impl-Package implementiert wird.
3. Sind Klassen speziell für die Client-Seite erfordelich, so müssen sie im Modul GirlsBoysClientBase abgelegt werden. Orientiere Dich dabei an der bestehenden Struktur bzw. schaffe eine Struktur analog dem Modul TruskyCommon.
4. Zur besseren Testbarkeit sollen die Steps nur die beiden Streams bekommen, nicht die Socket-Verbindung. Im Echtcode werden diese aus der Socket-Verbindung geholt und übergeben, im Test werden passende Streams verwendet.
5. Orientiere Dich an den Clean-Code-Regeln: Abhängigkeiten auslagern (mit separaten Tests), nicht mehr alls 5 Parameter pro Methode, Methode nicht länger als 50 Zeilen (ohne Kommentarzeilen)
6. Tests sind immer JGiven-Tests in deutsch. Die Methoden der Gegeben-Stage haben maximal 2 Parameter. Nutze eigene Formatter-Klassen für die Ausgabe, wenn sinnvoll und sammle diese in einem Paket in den textFixtures
7. Prüfe nach  Erstellung von Tests (d.h. vor der Implementierung im Produktivcode), dass diese Tests rot werden. Lege, soweit erforderlich, leere Methoden im Produktivcode an
8. Nach der Implementierung prüfe, dass alle zugehörigen Tests grün sind (und alte Tests immer noch grün). Korrigiere, so erforderlich
9. Die Zusammenfassung ist eine eigene md-Datei
	- Beschreibung der Änderungen
	- grafische, schematische Übersicht der Architektur (der Klasse)
	- Zugeordnete Tests

## Vorbereitungen
- Erzeuge für jeden nötigen Step ein von org.trusky.common.api.network.message.conversations.CommonConversationStep abgeleitetes Interface (api-Package von TheGirlsBoysServer) und eine zunächst leere Implementierung (zugehöriges impl-Package). 
- Trage die Steps und ihre Interfaces in ein zugehöriges Modul ein, dass in org.trusky.gbserver.api.injection.ServerModule eingebunden wird.
- Die Tests sollen in diesem Schritt zunächst rot werden.

## Implementierung Teil 1 - Schritt 1, Verbindung erstellen
Testet Schritt 1 aus Szenario (A)

### Tests erstellen
Es soll nur der Serverseitige Anteil implementiert und getestet werden: Die Tests müssen also auch den Client (Bjarne) implementierten. Nutze dafür eine gefakte Socketverbindung (Byte-Stream als input/output-Stream) Folgende Tests sind zu implementieren:
| Testfall               | Gegeben                                     | Ergebnis                                                                                                                                                                                     |
|----------------------|-------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Korrekte Verbindung    | Die Verbindungs-ID wird übertragen          | Verbindung bleibt bestehen, die nächste Schritt-Instanz wird über den Entscheider bestimmt und die Kontrolle dorthin abgegeben. Die Verbindungs-ID wird als ungültig markiert.               |
| Fehlerhafte Verbindung | Fehlerhafte Verbindungs-ID wird übertragen  | Verbindung wird vom Server abgebrochen (= passende Exception org.trusky.common.api.network.message.conversations.exception.abort.CommonWrongConnectionIDConversationException wird geworfen) |

### Zusammenfassung generieren
Erzeuge eine md-Datei als Zusammenfassung:
- Welche Klassen wurden wo generiert (nach Modulen sortiert)
- Welche Tests gehören dazu?

## Implementierung Teil 2 - Implementierung  der Annahme der Verbindung

### Implementiere den Schritt 1 des Servers
- Implementierung der Annahme der Verbindung mit der ID, so dass die Testfälle grün werden.
- Prüfe die Tests, indem Du sie ausführst
- Prüfe die erstellten JGiven-Reports auf korrekte Grammatik und Lesbarkeit

## Implementierung Teil 3
Testet den Schritt 2-4 von Szenario (A)

### Tests erstellen
- Orientiere Dich an den Cllean-Cooode-Regeln
- Begrenze die Anzahl voon Parametern per Methode auf 4

| Testfall                                                         | Gegeben                                                                                                                                                                                                                                                                  | Ergebnis                                                                                                |
|----------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------|
| Öffentlicher Schlüssel von Bjarne                                | Ein Schlüssel, dessen öffentlicher Teil übertragen wird (aus Sicht des Servers ist der private Antei des Schüsses zu keiner Zeit bekannt). Für die weiteren Tests müssen Nachrichten jedoch signiert werden, daher muss der volle Schlüssel im Test bekannt sein.        | Öffentlicher Schlüssel wird im Kontext abgelegt und steht dann allen weiteren Steps zur Verfügung.      |
| Schlüssel des Servers                                            | Ein Schlüssel mit privatem und öffentlichen Anteil zur Verschlüsselung                                                                                                                                                                                                   | Der Schlüssel wird im Kontext abgelegt. Außerdem wird der öffentliche Schlüssel an Bjarne gesendet.     |
| Verschlüsseltes und signiertes Zertifikat vom Client             | Zertifikat (das über Konsenbefehe erstellt wird, wird für folgende Tests benötigt und muss daher abgelegt werden), Nachricht ist korrekt verschlüsselt und signiert                                                                                                      | Server prüft die Signatur (erfolgreich), legt das Zertifikat im Kontext ab                              |
| Zertifikat-Nachricht mit fehlerhafter Signatur                   | Zertifikat, Nachricht verschlüsselt aber Nachricht fehlerhaft signiert                                                                                                                                                                                                   | Server bricht die Verbindung ab, verwirft den Kontext                                                   |
| Zertifikat-Nachricht, verschlüsselt aber unsigniert              | Zertifikat, Nachricht verschlüsselt, Nachricht jedoch nicht signiert                                                                                                                                                                                                     | Server bricht die Verbindung ab, verwirft den Kontext                                                   |
| Zertifikat-Nachricht, unverschlüsselt, Nachricht nicht signiert  | Zertifikat, Nachricht unverschlüsselt, Nachricht  nicht signiert                                                                                                                                                                                                         | Server bricht die Verbindung ab, verwirft den Kontext                                                   |
| Zertifikat -Nachricht unverschlüsselt, SIgnatur korrekt          | Zertifikat, Nachricht unverschlüsselt aber korrekt signiert                                                                                                                                                                                                              | Server bricht die Verbindung ab, verwirft den Kontext                                                   |

### Implementiere den Server-Anteil
- Tests werden grün
- Programmiere modular mit Abhängigkeiten
	- Trage die Abhängigkeiten in die richtigen Module (für die dependency-Injection mit Guice) ein
	- Erstelle Tests mit voller Abdeckung (JGiven)
	- Stelle sicher, dass auch diese Tests grün werden

### Zusammenfassung
- Liste die Änderungen in einer md-Datei auf
- Schematische Übersicht der Architektur
- Klassen und zugeordnete Tests

## Implementierung Teil 4
Schritte 6 und 7 des Szenarios (A)


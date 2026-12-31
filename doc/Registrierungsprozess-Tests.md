# Registrierungsprozess

## Ablauf des Prozesses
Leite von den allgemeinen Klassen der mehrstufigen Kommunikation die speziellen Interfaces ab Folgender Ablauf soll implementiert werden:
1. Eine Nutzerin ("Emma") stößt den Prozess an, fordert vom mobilen Gerät beim Server eine EInmal-Verbindungs-Id an
2. Ein neuer Nutzer ("Bjarne") öffnet eine Verbindung zum gleichen Server
3. Die Einmal-Verbindungs-Id (muss Emma Bjarne auf einem sicheren Kommunikationskanal mitteilen) wird übertragen
4. Bjarne erstellt einen Schlüssel und schickt den öffentlichen Teil an den Server
5. Der Server erstellt einen Schlüssel und sendet den öffentlichen Teil an das Endgerät von Bjarne
6. Bjarne schickt sein (vorher erstelltes) Verbindungszertifikat verschlüsselt und signiert an den Server
7. Der Server prüft die Signatur (Abbruch der Verbindung, wenn fehlerhaft)
8. Der Server sendet ein anderes (vorher erstelltes) Verbindungszertifikat an Bjarne (ebenfalls verschlüsselt und signiert)
9. Bjarnes Endgerät prüft die Signatur (Abbruch der Verbindung, wenn fehlerhaft)
10. Bjarnes Endgerät schickt die User-ID des Benutzers zusammen mit den minimalen Informationen (Vorname, Nachname,Geschlecht,...) an Emma's Server
11. Bjarnes Endgerät schickt das Zertifikat an seinen eigenen Server (Verbindung existiert schon)
13. Emma's Server legt einen Eintrag für diesen Benutzer an, der noch keine Lese- oder Schreibrechte bekommt - das muss manuell im Nachgang durch Emma selbst erfolgen
14. Emma's Server bestätigt die Anlage ds Benutzers gegenüber Bjarnes Endgerät
15. Bjarne fordert die Beendigung der Verbindung bei Emma's Server an
16. Emma's Server betätigt und schließt dann die Verbindung

Ferner gibt es folgende Alternative ab Schritt 10:
10. Bjarnes Endgerät fordert eine neue User-ID an (d.h. Emma's Server wird zusätzlich Bjarnes Home-Server). Übertragen werden müssen trotzdem Name, Vorname, Geschlecht...
11. Server erzeugt eine ID und legt einen Datensatz an, Bjarne bekommt einen eigenen Bereich (denn es ist sein Home-Server) - Dieser Teil muss nicht implementiert werden
12. Server verschlüsselt und signiert die ID und schickt den Datensatz als Antwort
13. Bjarne fordert die Beendigung der Verbindung bei Emma's Server an
14. Emma's Server bestätigt und schließt die Verbindung.

## Struktur einer Kommunikation erstellen

Eine Kommunikation wird durch eine Factory erstellt, die dann die Implementation mit dem entsprechenden Decider initialisiert. Dazu muss es ein allgemeines Interface MehrstufigeKommunikation unter api geben, von dem das Interface ServerRegistrierungsProzess erbt. Die Factory hat das Interface ServerRegistrierungsProzessFactory und die entsprechende Implementierung unter impl. Für die Tests werden entsprechende Fakes/Spies erforderlich sein.

## Nachrichten als Interfaces erstellen

### Neues Modul und Zugriffe erstellen
Leite die entsprechenden Nachrichten von org.trusky.common.api.network.message.type.CommonMessage ab. Die Nachrichten müssen sowohl im spezialisierten Server (TheGirlsBoysServer) als auch in einem späteren Client (Desktop und Android-Implementation) verfügbar sein. Erfoderlich ist also ein gemeinsames Modul (GirlsBoysClientCommon), in dem die Nachrichten definiert werden. Erstelle das Modul und gewähre TheGirlsBoysServer den Zugriff auf die Api-Package. Der Aufbau soll analog TruskyCommon sein.  

### Neue Messages definieren
Lege für die benötigten Messages (siehe Ablauf des Prozesses) die erforderlichen Nachrichten im API-Zweig des neuen Moduls als Interfaces an. Lege leere Implementierungen im Impl-Zweig an und sorge dafür, dass Guice korrekt konfiguriert wird.

## Tests
Lege Tests an. Die Test müssen die Client-Seiten mit implementieren, da hier nur die Server-Implementationen getestet werden sollen. Es darf kein Mockito zum Testen verwendet werden! Nutze jedoch das JGiven-Framework und richte das Projekt entsprechend ein. Sorge auch dafür, dass die Reports in HTML erstellt werden.

Zu testen ist für jeden Schritt:
1. Die korrekte Antwortnachricht wird versendet
2. Die Aktionen werden ausgeführt (nutze selbst erstellte Spies, die den Schritten per Injection übergeben werden ==> verwende Factories zur Erstellung der Schritte. Für den Test werden diese Factoris durch Fakes ersetzt, die die benötigten Spies liefern)
3. Bei fehlerhaften Antworten wird die Kommunikation abgebrochen
4. Der am Ende aufgerufene Decider liefert den korrekten Folgeschritt.
# Registrierungsprozess-Server: Implementierung Teil 1, Schritt 1

## Erzeugte Klassen und Schnittstellen

### TheGirlsBoysServer

- `org.trusky.gbserver.api.network.message.conversations.RegistrationConversation` erweitert `CommonConversation` und definiert den Ablauf über zwei Streams.
- `RegistrationConversationContext` stellt die erwartete Einmal-Verbindungs-ID bereit und kann sie nach erfolgreicher Annahme invalidieren.
- `RegistrationConversationStep` definiert den ausführbaren Step mit Input- und Output-Stream.
- `RegistrationConnectionStep` bezeichnet den Step zur Prüfung der Verbindungs-ID.
- `RegistrationConversationStepID` benennt die ID-Prüfung (Schritt 1) und den Empfang des Client-Schlüssels (Schritt 2).
- `RegistrationNextStepDecider` und `RegistrationStepFactory` spezialisieren die allgemeinen Conversation-Schnittstellen.
- `RegistrationConversationImpl` führt Schritte ab Schritt 1 in einer Schleife aus und übergibt anhand des Entscheiders die Streams und den Kontext an den nächsten Step. Ein fehlender Folgeschritt beendet den Prozess; wiederherstellbare Fehler senden eine Wiederholungsanforderung und wiederholen den aktuellen Step; Abbruchfehler rollen den Kontext zurück.
- `RegistrationConversationContext` stellt die Anforderung einer Nachrichtenwiederholung sowie das Zurückrollen der Gesprächsänderungen bereit.
- `RegistrationConnectionStepImpl` liest die UTF-8-kodierte, zeilenweise übertragene Einmal-Verbindungs-ID aus dem Eingabestream. Bei fehlender, fehlerhaft kodierter oder abweichender ID bricht es mit `CommonWrongConnectionIDConversationException` ab; nach erfolgreichem Vergleich invalidiert es die ID im Kontext.
- `RegistrationConversationModule` bindet das Step-Interface an seine Implementierung; `ServerModule` installiert das Modul.
- `test/org/trusky/gbserver/impl/network/message/conversations/registration/RegistrationConversationImplTest` enthält die Stream-basierten JGiven-Szenarien zur gültigen Verbindung mit Übergabe an den Folgeschritt und zum Abbruch bei falscher ID.
- `RegistrationGivenStage`, `RegistrationWhenStage` und `RegistrationThenStage` liegen jeweils in einer eigenen Java-Datei im Test-Unterpackage `registration`; gemeinsame Fakes und Spies liegen in `RegistrationConversationTestFixtures`.

### TruskyCommon

- `module-info.java` exportiert die allgemeinen Conversation-, Exception- und Message-Typen, die für die Registrierungsschnittstellen benötigt werden.

### Projektabhängigkeiten

- JGiven 2.0.2, JUnit-5-Integration und HTML5-Report-Generator liegen in `lib/jgiven` und sind als Projektbibliothek `jgiven` in allen IntelliJ-Modulen eingebunden.

## Zugehörige Tests

`test/org/trusky/gbserver/impl/network/message/conversations/registration/RegistrationConversationImplTest.java` enthält beide JGiven-Szenarien mit einer gefakten Byte-Stream-Verbindung: Eine korrekte ID wird verbraucht und invalidiert, anschließend bestimmt der Decider den Folgeschritt und die Kontrolle wird dorthin übergeben. Eine falsche ID führt zum Abbruch, ohne den Decider aufzurufen oder die ID zu invalidieren.

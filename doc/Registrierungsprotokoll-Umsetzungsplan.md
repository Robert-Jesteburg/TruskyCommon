# Registrierungsprotokoll: sicherer Umsetzungsplan

## Zweck und Arbeitsweise

Dieses Dokument ist der eigenständig fortsetzbare Arbeitsplan für die sichere Registrierung und Verbindung von GirlzBoys-Clients und -Servern. Es hält bestätigte Produktentscheidungen fest, trennt sie von noch offenen technischen Entscheidungen und beschreibt die Umsetzung in kleinen, verhaltensgetriebenen Inkrementen. Es setzt keinen Chatverlauf voraus.

Die Implementierung beginnt mit **Szenario A**: Bjarne registriert sich mit seinem eigenen Home-Server bei Emmas Datenserver. Das ist der unabdingbare erste vollständige Ablauf. Szenario B (neuer Nutzer ohne eigenen Home-Server) und Server-zu-Server-Kommunikation zur späteren automatischen Zertifikatsverteilung folgen erst danach.

Jedes funktionale Inkrement folgt dem Rot/Grün-Ablauf in „Testkonventionen und Arbeitszyklus“. Keine Implementierung darf private Schlüssel über das Protokoll transportieren, die Bestätigung des PAKE-Bootstraps umgehen oder Zugriff erteilen, bevor der Datenserver eine explizite Berechtigung erteilt hat.

## Problem und Zielbild

Die Registrierung soll eine Nutzerin ohne IT-Fachwissen in die Lage versetzen, eine bekannte Gegenstelle sicher und nachvollziehbar zu koppeln. Sie soll weder eine eigene Domain noch eine öffentliche Zertifizierungsstelle, Let’s Encrypt oder manuelles Kopieren von Zertifikatsdateien benötigen. Ein initialer Netzwerkkanal darf abhörbar und veränderbar sein; der Bootstrap muss dennoch verhindern, dass ein Angreifer unbemerkt eine eigene Gegenstelle einschleust.

Nach dem Bootstrap besitzen beide Seiten eine gegenseitig bestätigte Identität. Der Client und der Server schützen anschließend jede Protokollnachricht kryptografisch und prüfen unter anderem Absender, Empfänger, Sitzung, Typ, Reihenfolge und Wiederholung. Die Datenhoheit bleibt bei der Betreiberin des Datenservers: Dieser Issuer entscheidet über Datenzugriff, stellt das dafür bestimmte Zugriffszertifikat aus und kann es serverseitig widerrufen. Identität eines Home-Servers und Berechtigung für fremde Daten sind getrennte Aussagen und dürfen nicht durch dasselbe Zertifikat oder denselben Status verwechselt werden.

## Bestätigte Anforderungen und Entscheidungen

### Bootstrap und Einmal-ID

- Für den Bootstrap wird ein etabliertes UUID-basiertes PAKE-/PSK-Verfahren verwendet; eine Eigenimplementierung von PAKE oder ad-hoc-Schlüsseltausch ist ausgeschlossen.
- Eine ausreichend zufällige UUID wird zunächst manuell eingegeben. Ein QR-Code ist eine spätere Ausbauoption für physische Nähe, keine Voraussetzung für die erste Umsetzung.
- Die UUID gilt standardmäßig fünf Minuten. Die Dauer ist über eine Property konfigurierbar.
- Ein falscher Versuch verbraucht beziehungsweise invalidiert die ID. Für einen neuen Versuch muss der vollständige Vorgang mit einer neuen ID gestartet werden.
- Emma erhält serverseitig eine Meldung über den fehlgeschlagenen Versuch und entscheidet, ob sie eine neue ID über den zweiten Kanal teilt. Ein Server darf nicht stillschweigend unbegrenzt dieselbe ID erneut anbieten.
- Öffentliches Schlüsselmaterial darf auf dem anfänglich ungesicherten Kanal ausgetauscht werden. Der Austausch muss an die außerhalb des Kanals geteilte UUID gebunden sein und beide Seiten müssen den resultierenden Schlüssel beziehungsweise das Protokoll-Transkript gegenseitig bestätigen.
- Zertifikate werden erst nach erfolgreicher gegenseitiger PAKE-Bestätigung ausgestellt. Während des Start-/PAKE-Bootstraps gibt es noch keine Anwendungszertifikat-Signaturen; der Bootstrap selbst muss durch PAKE/PSK authentisiert sein.
- Es gibt **kein mTLS und kein Client-Zertifikat im TLS-Handshake**. Das Client-Zertifikat wird im Anwendungs-Login-/Registrierungsprotokoll geprüft.

### Schlüssel, Zertifikate und Nachrichten

- Es gibt eine selbstsignierte Root-CA; damit werden weitere Zertifikate signiert. Root-, Server- und passende Client-Zertifikate verwaltet die Anwendung automatisch und überträgt erforderliches öffentliches Material selbst.
- Private Root-, Server- und Client-Schlüssel verlassen niemals ihren jeweiligen Eigentümer. Der Client-Schlüssel wird lokal im Android Keystore erzeugt. Der Server sichert den privaten Root-CA-Schlüssel ausschließlich serverseitig.
- Nach bestätigtem Bootstrap werden alle Protokollnachrichten vor dem Versand signiert und verschlüsselt. Empfänger entschlüsseln und prüfen die Signatur sowie Identität, Sitzung, Nachrichtentyp, Reihenfolge und Replay-Schutz, bevor die Nachricht an einen Handler beziehungsweise Anwendungszustand übergeben wird.
- Nachrichten werden in einer kanonischen, eindeutig serialisierten Form signiert. Es wird ein etabliertes Verschlüsselungs-/Signaturformat und eine etablierte Bibliothek verwendet; keine ad-hoc-Kryptografie.
- Leaf-Zertifikate haben zunächst 3 Monate Gültigkeit; der Erneuerungszeitpunkt beziehungsweise die Laufzeit ist konfigurierbar. Während der Erneuerung ist eine Überlappung von 1 Monat vorgesehen. Root-CA-Rotation wird separat geplant.
- Die Serverbetreiberin erhält serverseitige Hinweise auf Clients, die eine fällige Erneuerung noch nicht abgeholt haben.
- Identitäten enthalten keine unnötigen Klarnamen oder Gesundheitsdaten. Wenn X.509 verwendet wird, ist ein minimales X.509-v3-Profil festzulegen. SANs verwenden opake Server-, Home-Server-, Nutzer- oder Geräte-IDs statt DNS-Namen; BasicConstraints, KeyUsage und EKU werden passend und minimal festgelegt. Nur der Server signiert mit seinem Root-CA-Schlüssel. Private Schlüssel werden niemals übertragen.

### Zugriff, Sperrung, Verfügbarkeit und Recovery

- Der Datenserver, dessen Daten freigegeben werden (in Szenario A Emmas Server), ist die maßgebliche Stelle für das datenbezogene Zugriffszertifikat. Er stellt es aus und kann es serverseitig widerrufen. Eine Registrierung allein verleiht keine Lese- oder Schreibrechte; der anfängliche Zustand ist „keine Rechte“.
- Sperr- beziehungsweise Widerrufszustand wird serverseitig verwaltet; Clients halten keine Widerrufsdaten als maßgebliche Quelle.
- Ist ein Home-Server nicht erreichbar, sind geschützte App-Funktionen nicht nutzbar. Die Oberfläche zeigt einen klaren Verbindungs-/Statusfehler und ermöglicht einen erneuten Verbindungsversuch ohne Neustart der App.
- Zertifikat-akzeptierende Server müssen eine explizite, fail-closed Frische- und Erreichbarkeitsregel verwenden. Unbekannter, nicht erreichbarer oder zu alter Widerrufsstatus darf nicht als „gültig“ interpretiert werden.
- Es wird eine sichere Admin-Oberfläche benötigt, die nicht vom möglicherweise verlorenen Client-Gerät abhängt. Emma muss ein altes Gerät sperren und ein Ersatzgerät über denselben Registrierungsablauf einrichten können. Der unabhängige Zugriff und Recovery-Weg dieser Oberfläche ist ein eigenes Designinkrement und noch zu konkretisieren.

## Vertrauens- und Authority-Modell

Vor der Implementierung der Zertifikatsausstellung wird eine kleine Authority-Matrix dokumentiert und bestätigt. Sie muss mindestens diese getrennten Rollen abbilden:

| Aussage | Verantwortliche Authority | Bedeutung |
|---|---|---|
| Identität von Emmas Datenserver | Emmas Server-CA gemäß festzulegendem Profil | Belegt, mit welchem Server eine Verbindung besteht. |
| Identität von Bjarnes Home-Server | Bjarnes Home-Server beziehungsweise dessen CA | Belegt Bjarnes eigenen Server, nicht dessen Rechte auf Emmas Daten. |
| Identität des Client-Geräts | Zu bestimmende Issuing-Authority und Geräte-Schlüsselbindung | Belegt ein konkretes Gerät; das private Geräteschlüsselmaterial bleibt auf dem Gerät. |
| Zugriff auf Emmas Daten | Emmas Datenserver/Issuer | Beschreibt die von Emma gewährte Berechtigung; kann von Emmas Server widerrufen werden. |

Ein Home-Server-Identitätszertifikat ist kein Zugriffszertifikat für Emmas Daten. Umgekehrt beweist ein Zugriffszertifikat nicht die allgemeine Identität oder Vertrauenswürdigkeit eines Home-Servers. Für jeden Zertifikatstyp sind Issuer, Subject-ID, Zweck, erlaubte Schlüsselverwendung, Widerrufs-ID und Prüfer festzuhalten. Die konkrete Zuordnung zwischen Root-CA, Geräte-Zertifikat und Zugriffszertifikat ist eine offene Implementierungsentscheidung; sie darf die bestätigte Kontrolle Emmas über das Datenzugriffszertifikat nicht abschwächen.

## Offene technische Entscheidungen

Die folgenden Punkte sind ausdrücklich **nicht** als Nutzerentscheidung vorweggenommen. Inkrement 0 muss sie untersuchen, eine begründete Empfehlung samt ADR festhalten und notwendige Produktentscheidungen kenntlich machen:

1. **PAKE-/PSK-Bibliothek und Profil – Ergebnis 30.12.2026:** Bouncy Castle 1.87 enthält mit `JPAKEParticipant` eine tatsächliche J-PAKE-Protokollimplementierung (nicht nur allgemeine Kryptoprimitiven). Für einen ersten Common-Adapter ist das Profil `JPAKE / NIST_3072 / SHA-256 / HKDF-SHA-256 (32 Byte)` festgelegt; die optionale explizite Runde-3-Bestätigung ist verpflichtend. Ein erster adapterlokaler API-/Implementierungszweig ist vorhanden. Das ist noch keine Freigabe für Produktion: RFC 8236 legt kein vollständiges Wire-Encoding fest und enthält keine vollständigen festen J-PAKE-Austauschvektoren; eine unabhängige Interoperabilitätsprüfung und Integration mit dem Registrierungs-Transkript bleiben Pflicht. Details und Quellen siehe „Bibliotheksprüfung Bouncy Castle“. BC ist kommerziell/redistributiv kostenfrei nutzbar; Copyright- und Permission-Hinweise müssen bei Verteilung erhalten bleiben. Java stellt JCA/JCE/JSSE bereit, aber keine eingebaute Java-SE-PAKE-API.
2. **Kanonisches Nachrichtenformat und Algorithmen:** Format für deterministische Kodierung, Signatur, Verschlüsselung, Schlüsselableitung und Algorithmus-/Versionskennzeichnung bestimmen. Es muss Identität, Sitzung, Nachrichtentyp, Sequenz und Payload eindeutig binden und bekannte Standards beziehungsweise Bibliotheksformate nutzen.
3. **Zertifikatsprofil:** Minimalprofil und Extension-Werte für jeden Zertifikatstyp, Schlüssellängen/-typen, SAN-IDs, EKU/KeyUsage, Pfadvalidierung und Kompatibilität der Android- und Server-Laufzeiten festlegen.
4. **Root-CA-Backup und Recovery:** Schutz, Wiederherstellbarkeit, Rotation und Ausfall des serverseitigen Root-Schlüssels definieren; niemals dessen Export an Clients vorsehen. Root-Rotation ist nicht die Leaf-Erneuerung.
5. **Einmal-ID-Zeit- und Wiederholungsregeln:** Clock-Abstraktion, Grenzfall bei exakt abgelaufener UUID, Persistenz/Atomarität bei parallelen Versuchen sowie Sperrung weiterer Versuche nach dem ersten Fehlversuch spezifizieren. Sichere Voreinstellung: Ablaufzeit wird serverseitig geprüft; die erste ungültige oder nicht bestätigte Gegenstelle verbraucht die ID atomar; keine automatische Wiederverwendung.
6. **Widerrufs-Frische:** Maximales Alter eines positiven Status, Verhalten bei Timeout/Partition, Reconnect- und Cache-Regeln für zertifikat-akzeptierende Server definieren. Sichere Voreinstellung: bei nicht frischem Status keine neue geschützte Operation zulassen; Status kann nach erfolgreichem Reconnect ohne App-Neustart neu geladen werden.
7. **Admin-Recovery:** Hosting, starke unabhängige Authentisierung, Berechtigungsmodell, Auditierung und Wiederherstellung des Admin-Zugangs festlegen. Das verlorene Endgerät darf nicht alleinige Wiederherstellungsinstanz sein.
8. **Spätere Server-zu-Server-Widerrufsverteilung:** Klären, wie Widerrufe über Servergrenzen bekannt werden, ohne Clients als Widerrufsquelle einzusetzen; bleibt außerhalb des ersten Szenario-A-Protokollschritts.

### Bibliotheksprüfung Bouncy Castle (30.12.2026)

**Bewertung:** BC ist ein geeigneter Kandidat für einen konkreten PAKE-Adapter, aber nicht ein vollständiges Registrierungsprotokoll oder eine Sicherheitszertifizierung. Die Implementierung verwendet bewusst J-PAKE statt SRP:

- `org.bouncycastle:bcprov-jdk18on:1.87` enthält `org.bouncycastle.crypto.agreement.jpake.JPAKEParticipant`. BC dokumentiert Round 1, Round 2, Ableitung des Keying-Materials sowie optionale Round-3-Key-Confirmation; die Klasse ist zustandsbehaftet, nicht threadsicher und nur für einen Austausch zu verwenden. Die Standardkonstruktoren wählen `NIST_3072` und SHA-256; der Adapter setzt beide explizit. BC löscht seine interne Passwort-Zeichenarraykopie nach `calculateKeyingMaterial()`, aber der Aufrufer muss das ursprüngliche Array löschen. Das vollständige interne `BigInteger`-Geheimnis kann Java-seitig nicht zuverlässig überschrieben werden.
- RFC 8236 beschreibt J-PAKE als PAKE und nennt Sicherheitsbeweise; es ist ein **informational RFC**, kein IETF-Standards-Track-Protokoll. Die Spezifikation empfiehlt explizite Key Confirmation, wenn die zusätzliche Kommunikation möglich ist. Der BC-Round-3-Schritt folgt laut BC-Dokumentation NIST SP 800-56A Revision 1. Das Verfahren ist für Passwörter gedacht; ein korrekt CSPRNG-generiertes UUID-v4-Token bietet mit 122 zufälligen Bits deutlich mehr Entropie. Der Adapter akzeptiert die kanonische kleingeschriebene UUID-v4-Schreibweise und führt selbst keine Unicode-Normalisierung durch. Die Entropiequelle, fünfminütige Ablaufzeit, Fehlversuche und atomare Token-Verwendung bleiben außerhalb der Kryptoprimitiven.
- J-PAKE hat in BC keinen Salt-Parameter; der Adapter erfindet keinen. BC bildet die exakten UTF-8-Zeichen auf den Protokoll-Secret-Integer ab, deshalb müssen beide Seiten dieselbe kanonische UUID-Schreibweise verwenden. Ablauf, One-Time-Verbrauch und Versuchsgrenzen liegen außerhalb der API.
- Festgelegtes Adapterprofil: `GB-JPAKE-NIST3072-SHA256-HKDF-SHA256-v1`; Teilnehmerkennungen binden Protokollversion, Rolle, Client-ID, Server-ID und 16-Byte-Sitzungs-ID. J-PAKE-Nachrichten verwenden DER-Sequenzen mit Profilkennung, Version, Rundennummer und Teilnehmerkennung; der Adapter prüft kanonisches DER und erwartete Runde/Peer-ID. Nach beiden Key-Confirmation-Schritten wird das 3072-Bit-Keying-Material über HKDF-SHA-256 in einen 32-Byte-Schlüssel abgeleitet; HKDF-Info bindet Zweck, IDs, Sitzungs-ID und SHA-256-Hash aller sechs geordneten Nachrichten.
- Der Common-SPI enthält keine BC-Typen. `BouncyCastlePakeModule` ist ein optionales Guice-Modul und wird nicht automatisch in `CommonGuiceModule` installiert. Ein anderer Provider kann `PakeSessionFactory` binden. Sitzungen sind Einmalobjekte, nicht threadsicher, werden bei ungültiger Nachricht verworfen und müssen nach Erfolg/Fehler geschlossen werden. Der Adapter löscht gespeicherte Transkript-Bytes bestmöglich; er kann BCs `BigInteger`-State nicht sicher nullen. Zertifikatsausstellung darf erst nach erfolgreicher Gegenstellenbestätigung erfolgen.
- Der Adapter ist noch nicht in Server-/Client-Use-Cases integriert. JGiven-Tests verwenden echte lokale J-PAKE-Austausche mit synthetischen UUIDs, falschem Token, Kontextabweichung und manipulierter Round-1-Proof-Nachricht. RFC 8236 enthält keine vollständigen festen Austauschvektoren; BCs eigene Implementierungstests sind keine unabhängigen Interop-Vektoren. Ein unabhängiger Interop-/Wire-Test mit einer zweiten Implementierung bleibt Freigabeblocker, nicht etwas, das durch den erfolgreichen lokalen Test ersetzt wird.
- **Wartungsstatus, geprüft am 30.12.2026:** Die offizielle BC-Java-Download-/Release-Seite listet 1.87 als aktuellen Release und datiert ihn auf **11.11.2026**. Die offiziellen 1.87-Release-Notes beschreiben ihn als Security-/Correctness-Release mit Korrekturen für zwölf CVEs und mehr als 200 weitere Fehler. Zusammen mit dem veröffentlichten Maven-Central-Artefakt `bcprov-jdk18on:1.87` und dem offiziellen Quellcode-Tag `r1rv87` ist das ein datierter, belastbarer Hinweis auf aktuelle Wartung. Es belegt keine Support-SLA oder Garantie künftiger Wartung; diese wurde nicht gefunden.
- BC 1.87 `jdk18on`-Artefakte sind laut Maven-POM für Java 8 und später vorgesehen; Java 17 ist damit für Bytecode-Ziel und Adapter-Build abgedeckt. Der PAKE-Adapter nutzt die BC-Lightweight-API und registriert keinen globalen JCA-Provider. Android API 24/Android-Keystore wurde nicht instrumentiert getestet; der PAKE-Bootstrap speichert hier keine langlebigen Schlüssel. Keine Aussage über Android-Keystore-Interoperabilität oder FIPS-Validierung: `bcprov-jdk18on` ist kein FIPS-validiertes Modul. Side-channel/constant-time-Eigenschaften wurden nicht unabhängig zertifiziert; die Anwendung muss Remote-Fehler-/Timing-Verhalten begrenzen und eine separate Sicherheitsprüfung durchführen.
- Nachrichtensignaturen/AEAD sind über `bcprov-jdk18on` grundsätzlich verfügbar; X.509-Erzeugung gibt es über `bcpkix-jdk18on`. Diese Adapter wurden nicht ergänzt, weil Nachrichtenprofil, Android-Keystore-Provider und X.509-Authority-/Zertifikatsprofil noch nicht festgelegt sind. `bcpkix-jdk18on:1.87` hängt von `bcutil-jdk18on:1.87`, dieses von `bcprov-jdk18on:1.87` ab; diese Kette besteht nur aus BC-Artefakten. Der verwendete `bcprov-jdk18on:1.87` hat keine Maven-Laufzeitabhängigkeiten. Die BC-Lizenz gewährt kostenfreie kommerzielle Nutzung und Redistribution; Copyright- und Permission-Notice sind in Kopien wesentlicher Teile aufzunehmen. Optionale kommerzielle Supportverträge ändern diese Lizenz nicht.
- `TruskyCommon` ist ein separates Git-Repository. Es hatte weder Gradle-/Maven-Builddefinition noch reproduzierbaren JGiven-Runner; das Root-Gradle konfiguriert nur Android `:app`, während die Common-IntelliJ-Datei lokale IDE-/JAR-Bibliotheken referenziert. Für die neuen Adapter liegt deshalb ein eng begrenzter Gradle-Build unter `TruskyCommon/crypto-adapter/` mit Maven-Central-Abhängigkeiten und JGiven/JUnit-Tests vor. Er baut bewusst nicht alle bestehenden Common-Quellen. Der Root-Gradle-Wrapper kann diesen Build in diesem Checkout starten; TruskyCommon selbst enthält derzeit keinen Wrapper.

**Geprüfte Quellen / konkrete Artefakte:** Die API-Aussagen zu J-PAKE und SRP-6a beruhen auf den BC-1.87-Javadoc-Seiten und den dazugehörigen offiziellen `r1rv87`-Quellen, nicht auf einer Schlussfolgerung allein aus RFCs oder Maven-Koordinaten:

- [BC 1.87 JPAKEParticipant-Javadoc](https://downloads.bouncycastle.org/java/docs/bcprov-jdk18on-javadoc/org/bouncycastle/crypto/agreement/jpake/JPAKEParticipant.html), [SRP6Client-Javadoc](https://downloads.bouncycastle.org/java/docs/bcprov-jdk18on-javadoc/org/bouncycastle/crypto/agreement/srp/SRP6Client.html), [SRP6Server-Javadoc](https://downloads.bouncycastle.org/java/docs/bcprov-jdk18on-javadoc/org/bouncycastle/crypto/agreement/srp/SRP6Server.html)
- BC getaggte Implementierung und Tests: [JPAKEParticipant.java r1rv87](https://github.com/bcgit/bc-java/blob/r1rv87/core/src/main/java/org/bouncycastle/crypto/agreement/jpake/JPAKEParticipant.java), [JPAKEParticipantTest.java r1rv87](https://github.com/bcgit/bc-java/blob/r1rv87/core/src/test/java/org/bouncycastle/crypto/agreement/test/JPAKEParticipantTest.java), [SRP6Client.java r1rv87](https://github.com/bcgit/bc-java/blob/r1rv87/core/src/main/java/org/bouncycastle/crypto/agreement/srp/SRP6Client.java)
- Wartung/Release-Datum: [offizielle BC-Java-Download- und Release-Übersicht](https://www.bouncycastle.org/download/bouncy-castle-java/), Release-Notes [1.87 bei BC](https://github.com/bcgit/bc-java/blob/r1rv87/docs/releasenotes.md#211-version)
- [RFC 8236 – J-PAKE](https://www.rfc-editor.org/rfc/rfc8236), [RFC 8235 – Schnorr NIZK](https://www.rfc-editor.org/rfc/rfc8235), [RFC 5869 – HKDF](https://www.rfc-editor.org/rfc/rfc5869), [RFC 5054 – SRP in TLS](https://www.rfc-editor.org/rfc/rfc5054)
- Maven Central: [`bcprov-jdk18on:1.87`](https://repo.maven.apache.org/maven2/org/bouncycastle/bcprov-jdk18on/1.87/bcprov-jdk18on-1.87.pom), [`bcpkix-jdk18on:1.87`](https://repo.maven.apache.org/maven2/org/bouncycastle/bcpkix-jdk18on/1.87/bcpkix-jdk18on-1.87.pom), [`bcutil-jdk18on:1.87`](https://repo.maven.apache.org/maven2/org/bouncycastle/bcutil-jdk18on/1.87/bcutil-jdk18on-1.87.pom); [BC-Lizenz](https://www.bouncycastle.org/licence.html)

**SRP-Prüfung:** `bcprov-jdk18on:1.87` enthält ebenfalls `SRP6Client` und `SRP6Server`, deren offizielle Dokumentation sie ausdrücklich als Client-/Serverseite von SRP-6a ausweist. BC stellt M1-/M2-Beweisberechnung, Serververifikation und Session-Key-Ableitung bereit; die Klassen sind zustandsbehaftet/nicht threadsicher. RFC 5054 ist informational und bezieht sich auf SRP für TLS. Diese SRP-Klassen sind keine allgemeine, versionierte Anwendungsnachrichten- oder Transkriptbindung und legen Encoding/Anwendungsidentitäten nicht fest. Für dieses Projekt ist deshalb das BC-J-PAKE-Profil die begründete Empfehlung; SRP bleibt kein zweiter parallel unterstützter Profilpfad.

## Umfang und Reihenfolge

### Im ersten Protokollprojekt

- Szenario A vom Einmal-ID-Bootstrap bis zur Registrierung von Bjarne bei Emmas Datenserver als inkrementell abgesicherter Ablauf.
- Common-Protokollnachrichten und -Serialisierung, Conversation-/Step-Orchestrierung, Handler-/DI-Einbindung, Schlüssel-/Zertifikatsadapter, serverseitige Sperr- und Statusprüfung sowie fokussierte Test-Doubles.
- Ein vertikaler Szenario-A-Test mit Streams, DI und testweiser Persistenz-Fake.
- Leere anfängliche Datenrechte und explizite Authority-Trennung.

### Nicht Umfang des ersten Protokollschritts

- Szenario B (Emmas Server wird zusätzlich Home-Server für einen Nutzer ohne eigenen Server).
- Server-zu-Server-Registrierung und automatische Zertifikatsverteilung zwischen Servern.
- Vollständiges Datenbankschema, DB-Startup oder allgemeine Persistenzmigrationen, sofern ein isolierter Test-Fake ausreicht.
- QR-Code-UX, öffentliche Domains/CA, manuelle Zertifikatskopie oder mTLS-Clientzertifikate.
- Root-CA-Rotation als Teil der Leaf-Erneuerung.
- Eine Admin-Oberfläche, die ungeprüft an die bestehende Android-App oder an das verlorene Gerät gekoppelt wird.

## Ausgangslage der Codebasis

Die vorausgehende Codeanalyse und vorhandenen Repository-Dokumente beschreiben folgenden Stand; zu Beginn jedes Inkrements ist er gegen den dann aktuellen Checkout abzugleichen:

- `TruskyCommon` enthält allgemeine Nachrichtenparser/-serialisierung sowie `CommonConversation`, Steps, Decider, TLS- und Klartext-Listener und DI-Hooks.
- Im Server existiert `RegistrationConversation` samt Conversation-/Step-Abstraktionen. `RegistrationConversationImpl` orchestriert die Steps; `RegistrationConnectionStepImpl` liest und prüft bereits eine UTF-8-zeilenbasierte Verbindungs-ID.
- `test/org/trusky/gbserver/impl/network/message/conversations/registration/` enthält JGiven-Testklassen, separate Given-/When-/Then-Stage-Dateien und gemeinsame Fakes/Spies. `RegistrationConversationImplTest` deckt mindestens erfolgreiche ID-Annahme mit Übergabe an den nächsten Step und falsche ID mit Abbruch ab.
- Der aktive `GirlsBoysClientConnectionHandler` verarbeitet noch keinen Login-/Registrierungsprotokollablauf; serverseitige Nachrichten-Handler sind noch nicht vollständig registriert.
- Das vollständige Registrierungsschema und DB-Startup sind nicht Voraussetzung für den ersten Protokollschritt. Ein Test-Persistence-Fake darf für den vertikalen Test verwendet werden.
- Hauptrepository, `TruskyCommon` und `GirlsBoysClientBase` sind getrennte Git-Repositories. Modulgrenzen, Abhängigkeiten und Zuständigkeit für gemeinsame Protokolltypen müssen vor Änderungen geprüft werden; Änderungen in einem separaten Repository sind nicht stillschweigend Teil dieses Plans.

## Testkonventionen und Arbeitszyklus

- Funktionale Änderungen werden grundsätzlich mit **JUnit und JGiven** abgesichert. Szenarien und Reports sind auf Deutsch und für fachliche Leser verständlich.
- Given-, When- und Then-Stages sind getrennte Klassen in jeweils eigenen Java-Dateien. Lesbare Stage-Methoden tragen passende `@As`-Texte. Stage-Methoden bleiben möglichst klein; die vereinbarte Obergrenze ist höchstens ein Parameter pro Stage-Methode.
- Fakes und Spies ersetzen externe Abhängigkeiten und zeigen explizit, welche Aufrufe beziehungsweise Zustandsänderungen stattgefunden haben. Kein Mockito verwenden; vorhandene Registrierungs-Testfixtures als Muster heranziehen.
- Testdaten enthalten nur erforderliche opake IDs und synthetische Schlüssel/Zertifikate. Keine echten privaten Schlüssel, persönlichen oder Gesundheitsdaten in Tests/Reports.
- Kryptografische Komponenten werden nicht durch bloße „immer gültig“-Fakes als Sicherheitsprüfung getestet. Protokoll-Orchestrierung darf kontrollierte Fakes verwenden; Adapter und Profile benötigen zusätzlich Tests mit Testvektoren, echten lokalen Testschlüsseln oder dafür vorgesehenen Fixtures.
- Testfreie Design-/Dokumentationsschritte werden als solche gekennzeichnet. Keine Tests, die nur Markdown-Text oder ADR-Formulierungen prüfen.

**Zyklus je funktionalem Inkrement:**

1. Relevante bestehende Tests und Implementierungen lesen; bei mehreren Schritten höchstens ein Inkrement gleichzeitig bearbeiten.
2. JGiven-Tests zuerst schreiben oder ändern: Cases und erwartete Beobachtung klar festlegen, Stage-Methoden in eigenen Dateien halten.
3. Test kompilieren und gezielt ausführen. Für jeden neuen Case den roten Zustand auf das erwartete Verhalten zurückführen: etwa falsche Annahme, unerwartete Dispatch-Aufrufzahl oder fehlende Ablehnung. Ein Kompilierfehler, fehlende Dependency, kaputte Testkonfiguration oder beliebiger Exception-Fail ist kein gültiger Verhaltensnachweis.
4. Nur die nötige Produktivfunktion implementieren; keine Sicherheitsprüfung zugunsten grüner Tests abschwächen.
5. Neue und betroffene alte JGiven-Tests erneut gezielt ausführen; zusätzlich das kleinste sinnvolle Regression-Set starten.
6. JGiven-HTML-Report auf fachliche Lesbarkeit und richtige deutsche Grammatik prüfen.
7. Diff und Status prüfen: keine unbeabsichtigten Dateien oder nicht zusammengehörigen Änderungen.

Vor dem ersten neuen Verhaltenstest ist der bestehende Baseline-Lauf durchzuführen; damit werden bereits vorhandene Fehler von regressionsbedingten Fehlern unterscheidbar.

## Inkrementeller Umsetzungsplan

### Inkrement 0 – Baseline, Bibliotheksprüfung und ADRs

**Art:** Testfreie Analyse-/Entscheidungsschritte, soweit keine Verhaltenänderung vorgenommen wird. Keine Tests für Dokumentationstext erfinden.

**Ziel:** Build-/Modulgrenzen, vorhandene JGiven-Konfiguration und Baseline feststellen; PAKE-/PSK-Option und offene Kryptografie-/Authority-Fragen fundiert bewerten, bevor Produktionscode auf Bibliotheken oder Nachrichtenformate festgelegt wird.

**Vorgehen und Ergebnisse:**

- Bestehende JUnit/JGiven-Tests über die vorhandene Projekt-/IntelliJ-/Gradle-Konfiguration ausführen und Report prüfen. Laufbefehl, Umfang und bekannte Baseline-Fehler im Implementierungs-PR oder passenden technischen Protokoll dokumentieren.
- Abhängigkeiten und konkrete Module für Server, Common und Android-/Client-Basis feststellen. Keine gleichnamige Bibliothek in einem anderen Git-Repository ändern, ohne dessen Scope und Workflow zu klären.
- Bouncy Castle anhand der in „Offene technische Entscheidungen“ genannten Prüfpunkte bewerten; mindestens einen präzisen Artifact-/Versionskandidaten mit belegter PAKE-/PSK-API, Laufzeitkompatibilität, Lizenzkette, Wartungsstatus und Testvektoren festhalten.
- Alternativen anhand derselben Kriterien vergleichen. Keine selbstgeschriebene PAKE-Implementierung akzeptieren.
- ADRs zu PAKE-Profil/Bibliothek, kanonischer Nachrichtenhülle, Zertifikatsprofil/Authority-Matrix, Widerrufs-Frische und unabhängiger Admin-Recovery festhalten. Ungeklärte Produktfragen als solche markieren, nicht als beschlossen ausgeben.
- Vor Implementierung Sicherheitsgrenzen und Fehlermodell definieren: ungesicherter Transport, PAKE-Authentisierung, Zertifikatsausgabe danach, geschützte Nachricht danach; unbekannt/nicht frisch/ungültig führt fail-closed zur Ablehnung.

**Verhaltensprüfungen:** Keine neuen JGiven-Tests für reine Recherche/ADR-Erstellung. Der vorhandene Baseline-Lauf ist eine Bestandsaufnahme, kein künstlich roter Test.

**Abschlussnachweis:** Das Bouncy-Castle-Ergebnis, die gewählte J-PAKE-Profilvorlage, konkrete Versionen/Quellen und die Grenzen sind hier festgehalten. Ein vollständiger Baseline-Lauf der bestehenden Common-JUnit/JGiven-Tests war wegen fehlender portabler Common-Builddefinition nicht möglich; die lokalen IntelliJ-Bibliotheksverweise sind kein reproduzierbarer Runner. Der neue fokussierte Adapter-Build und seine JGiven-Szenarien wurden separat ausgeführt. Eine unabhängige Interoperabilitätsprüfung bleibt offen.

### Inkrement 1 – JGiven-Konvention und vorhandenen Registration-Step bestätigen

**Ziel:** Eine verlässliche Testbasis schaffen und den bereits implementierten ersten Registration-Step als Regression-Baseline bestätigen. Bestehende Tests weiterverwenden; nur Lücken gegenüber dem dokumentierten Verhalten ergänzen.

**Zuerst Tests:** In `RegistrationConversationImplTest` und den separaten Registration-Stages mindestens diese Szenarien verifizieren:

- Gültige Einmal-Verbindungs-ID: ID wird angenommen/invalidiert, Conversation läuft weiter, Decider bestimmt den Folgeschritt und Step erhält die erwarteten Streams.
- Falsche ID: passender Abbruch, kein Folgeschritt/Decider-Aufruf und keine unberechtigte erfolgreiche Registrierung.
- Fehlende oder ungültig kodierte Eingabe: kontrollierter Abbruch; keine Übergabe an einen weiteren Step.
- Testfixtures bleiben Fakes/Spies; Stage-Methoden und deutsche `@As`-Texte sind lesbar.

**Rotnachweis:** Falls ein Case bereits durch bestehenden Code erfüllt ist, als vorhandene grüne Baseline dokumentieren und keinen künstlichen Fehler einbauen. Für tatsächlich fehlende Cases vor Produktivcode nur den gezielten Case ausführen und prüfen, dass er an genau der erwarteten Verhaltenslücke fehlschlägt. Nie Tests oder Produktivcode absichtlich unkompilierbar lassen.

**Danach Produktivcode:** Nur falls die gezielten Tests eine echte Abweichung zeigen, die kleinste Korrektur im Registration-Step/Conversation umsetzen. Keine Kryptografie- oder DB-Ausweitung in diesem Schritt.

**Grünnachweis:** Bestehende und neue Registration-JGiven-Tests ausführen, Report prüfen, zusätzlich die betroffene Regression-Suite aus Inkrement 0 berücksichtigen.

### Inkrement 2 – Protokollhülle, Framing und deterministische Serialisierung

**Ziel:** Eindeutige Nachrichtenrahmung bereitstellen, bevor Login- oder kryptografische Nachrichten ergänzt werden.

**Zuerst JGiven-Tests:** Über die Byte-Streams/Parser-Fixtures Fälle für fragmentierte Eingabe in mehreren Reads, EOF mitten in Header oder Body, gültige Nachricht, Länge über dem festgelegten Grenzwert, negative/ungültige Länge, unbekannte Protokollversion sowie identische logische Nachricht mit deterministischer kanonischer Serialisierung anlegen.

**Rotnachweis:** Für jeden ungedeckten Fall gezielt ausführen und bestätigen, dass der Test an der erwarteten Parser-/Framing-Aussage scheitert (zum Beispiel unvollständiges Frame wird angenommen oder Serialisierung unterscheidet sich). Keine Kompilierungs- oder Setupfehler als „rot“ zählen.

**Danach Produktivcode:** Versionsfeld, Nachrichtentyp, begrenzte Länge, Sitzungskennung und Sequenzfeld in bestehender Common-Parser-/Serialisierungsstruktur ergänzen. Grenzwerte und kanonisches Format aus ADR übernehmen; keine zweite unabhängige Serialisierungsschicht erfinden.

**Grünnachweis:** Neue Framing-Tests plus vorhandene Common-Parser- und Registration-Tests ausführen; HTML-Report und Parserfehlerverhalten prüfen.

### Inkrement 3 – Nachrichtenkatalog und Zustandsübergänge für Szenario A

**Ziel:** Nachrichten für den minimalen Szenario-A-Ablauf typisieren und legale Reihenfolge erzwingen, bevor einzelne kryptografische Details angeschlossen werden.

**Zuerst JGiven-Tests:** Für jedes implementierte Protokollereignis Cases anlegen: erlaubte nächste Nachricht in jedem Zustand; Nachricht vor PAKE-Bestätigung; unerwarteter Nachrichtentyp; unbekannter Typ; fehlerhafte Felder/fehlende Pflichtfelder; Nachricht aus falscher Richtung; Nachricht nach abgeschlossenem/abgebrochenem Gespräch. Assertions prüfen kontrollierten Reject, keine falsche Dispatch-/Persistenzaktion und keine Rechtevergabe.

**Rotnachweis:** Jeden ungedeckten Zustandsübergang gezielt ausführen; rot muss das Fehlen der Zustandsvalidierung oder unerlaubtes Dispatchen zeigen, nicht einen beliebigen Parserabsturz.

**Danach Produktivcode:** Nachrichten-Interfaces/-Implementierungen in dafür zuständigem gemeinsamen Modul und serverseitige Zustands-/Decider-Logik nach bestehendem Common-Muster ergänzen. Server-Handler und DI nur für die in diesem Schritt definierten Typen verbinden. Nachrichtenkatalog nicht über Szenario A hinaus erweitern.

**Grünnachweis:** Neue Sequenz-/Reject-Tests, bestehende Conversation-Tests und betroffene Nachrichten-/DI-Tests gemeinsam ausführen; Report auf sprechende deutsche Szenarien prüfen.

### Inkrement 4 – Einmal-ID, PAKE/PSK-Bootstrap und gegenseitige Bestätigung

**Ziel:** Den ungesicherten Startkanal sicher an die out-of-band UUID binden und nur nach beiderseitiger Bestätigung in den zertifikatsbasierten Teil wechseln.

**Zuerst JGiven-Tests:** Mit injizierbarer Uhr und konfigurierbarer TTL Fälle für gültige UUID innerhalb 5 Minuten, Grenzfall/abgelaufene ID, abweichende UUID, falsche Gegenstelle/Transkript, genau einen atomar verbrauchten Versuch, parallelen Doppelversuch, Replay eines alten Bootstrap-Transkripts, fehlende gegenseitige Bestätigung und erfolgreiche gegenseitige Bestätigung anlegen. Prüfen, dass eine fehlgeschlagene ID nicht wiederverwendbar ist, ein Neustart mit neuer ID erforderlich ist, der Benachrichtigungshook für Emma einmal ausgelöst wird und vor PAKE-Erfolg keinerlei Zertifikatsausstellung stattfindet. PAKE-Adapter separat mit Bibliotheks-Testvektoren prüfen.

**Rotnachweis:** Protocol-Orchestrierungs-Tests gegen einen kontrollierten PAKE-Testadapter ausführen; ungültige/abgelaufene/gespielte Fälle müssen an der erwarteten Prüfung scheitern und keine Ausgabe-/Ausstellungsaktion auslösen. Bibliotheksvektor-Tests müssen bei Abweichung vom festgelegten PAKE-Profil gezielt rot werden. Ein Dummy, der jede Prüfung akzeptiert, ist kein Sicherheitsnachweis.

**Danach Produktivcode:** Der experimentelle Common-Adapter nutzt nun das in Inkrement 0 festgelegte BC-J-PAKE-Profil. Vor Integration müssen unabhängige Interoperabilität und die Wire-Einbindung mit der bestehenden Nachrichtenhülle bestätigt werden. Danach UUID-Lifecycle, Ablaufuhr, atomaren Verbrauch, Gegenstellenbestätigung und Meldungshook als separate testbare Abhängigkeiten integrieren. Fehlversuche verbrauchen die ID; Emma teilt gegebenenfalls eine neue ID über den zweiten Kanal. Kein Zertifikat vor erfolgreicher gegenseitiger PAKE-Bestätigung ausstellen.

**Grünnachweis:** Alle Bootstrap-JGiven-Cases, PAKE-Testvektoren und Registration-/Framing-Regressionen ausführen. Report und Testlogs dürfen keine Schlüsselgeheimnisse ausgeben.

### Inkrement 5 – Schlüsselbesitz, Zertifikatsausstellung und Authority-Trennung

**Ziel:** Schlüssel lokal erzeugen/verwalten und die passenden öffentlichen Zertifikate nach dem Bootstrap von der richtigen Authority ausstellen lassen.

**Zuerst JGiven-Tests:** Fakes/Spies für Schlüsselmanager und Issuer mit diesen Fällen anlegen: Android-Clientschlüssel wird über Keystore-Schnittstelle lokal erzeugt; privater Schlüssel wird weder serialisiert noch gesendet; Server-Root-Schlüssel wird nur serverseitig verwendet; nur öffentliche Kette wird übertragen; Zertifikat wird erst nach Bootstrap ausgestellt; falsche Authority kann kein Zertifikat ausstellen; Home-Server-Identität wird nicht als Datenzugriffsberechtigung akzeptiert; Zugriffszertifikat kommt vom Datenserver-Issuer; anfängliche Rechte bleiben leer. Profil-Tests für gültige und ungültige X.509-v3-Testfixtures: opake SAN-ID, keine unnötigen personenbezogenen Daten, BasicConstraints/KeyUsage/EKU, Kette, Gültigkeit und Zweckbindung.

**Rotnachweis:** Fehlende Guard-/Issuer-Zuordnung gezielt über die Spies nachweisen: falscher Aussteller/fehlender Bootstrap darf keine Ausgabe auslösen; ungültiges Profil darf nicht als gültig akzeptiert werden. Keinen echten Plattform-Keystore in den JVM-Test faken und daraus Nicht-Exportierbarkeit ableiten; Android-Adapter braucht eigene plattformgerechte Prüfung.

**Danach Produktivcode:** Key-Manager- und Issuer-Ports in zuständige Module einführen/verwenden, Android-Client-Adapter für Keystore erstellen und serverseitigen Root-Schlüsselzugriff begrenzen. Festgelegtes minimales Zertifikatsprofil implementieren. Authority-Matrix und Widerrufs-ID-Zuordnung vor Speicherung/Ausgabe konkretisieren.

**Grünnachweis:** Ausgabe-/Authority-JGiven-Tests, Zertifikatsprofil-Tests mit lokalen synthetischen Testschlüsseln und Bootstrap-Regressionen ausführen. Auf jeder Plattform den jeweiligen Keystore-Adapter separat validieren; eine JVM-Fake-Prüfung ersetzt das nicht.

### Inkrement 6 – Signierte und verschlüsselte Anwendungsnachrichten

**Ziel:** Nach erfolgreichem Bootstrap jede Anwendungsnachricht vor Dispatch vollständig binden, signieren, verschlüsseln und verifizieren.

**Zuerst JGiven-Tests:** Für kanonische Envelope-Signatur/Verifikation Fälle anlegen: korrekt signiert und verschlüsselt; manipulierte Payload; manipulierte Absender-/Empfänger-ID; andere Sitzung; anderer Nachrichtentyp oder Version; falscher Schlüssel/falsches Zertifikat; fehlende oder ungültige Signatur; falsche Verschlüsselung/Entschlüsselungsfehler; doppelte, veraltete, übersprungene oder außer Reihenfolge empfangene Sequenz; Replay eines akzeptierten Envelopes; gültiges Envelope wird genau einmal nach allen Prüfungen dispatched. Assertions verifizieren, dass Reject vor Handler-/Persistenz-/Rechteänderung stattfindet. Der Bootstrap selbst bleibt PAKE-authentisiert und ist von Anwendungszertifikat-Signaturen ausgenommen.

**Rotnachweis:** Manipulations-, falscher Schlüssel- und Replay-Fälle einzeln ausführen; die erwartete Prüfschicht muss die Nachricht ablehnen, bevor Dispatch passiert. Kanonische Kodierung zusätzlich anhand festgelegter Testvektoren/Bytes prüfen, nicht allein durch Roundtrip desselben fehlerhaften Encoders.

**Danach Produktivcode:** Standardisiertes Envelope-Format gemäß ADR umsetzen; Authentisierung/Signaturprüfung, Entschlüsselung, Sitzung-/Sequenz-/Typprüfung und Dispatch sauber staffeln. Fehler sicher und nachvollziehbar melden, keine Geheimnisse protokollieren. Kein „Fehler ignorieren und beliebig weitermachen“, wenn dadurch ein nicht authentisierter Protokollzustand bestehen bleibt.

**Grünnachweis:** Alle Envelope-/Krypto-Adapter-Tests, Testvektoren, Szenario-A-Nachrichtentests und bisherigen Bootstrap-/Zertifikat-Regressionen gemeinsam ausführen. JGiven-Report muss jeden negativen Fall mit erwarteter sicherer Ablehnung zeigen.

### Inkrement 7 – Leaf-Erneuerung und Überlappung

**Ziel:** Laufzeiten konfigurierbar verwalten, Erneuerung ohne Unterbrechung innerhalb der bestätigten Überlappung erlauben und nicht abgeholte Erneuerungen sichtbar machen.

**Zuerst JGiven-Tests:** Konfigurierbare 90-Tage-Leaf-Laufzeit und 30-Tage-Überlappung; vor Erneuerungsfenster, innerhalb des Fensters, nach Ablauf; altes und neues gültiges Leaf gleichzeitig während Überlappung; Übergang nach Bestätigung/Ablauf; Erneuerung nicht abgeholt und serverseitiger Hinweis an Emma; nicht berechtigter Issuer kann nicht erneuern. Root-Zertifikatsrotation getrennt halten und nicht durch Leaf-Erneuerung auslösen.

**Rotnachweis:** Zeitbasierte Tests mit kontrollierter Uhr müssen die jeweilige falsche Akzeptanz oder fehlende Meldung zeigen. Keine Sleeps oder reale Zeitabhängigkeit verwenden.

**Danach Produktivcode:** Policy-/Clock-Abhängigkeit, Zertifikatsausstellung und serverseitige Abhol-/Benachrichtigungszustände ergänzen. Konfigurationswerte validieren; unsichere Null-/negative Laufzeiten nicht stillschweigend akzeptieren.

**Grünnachweis:** Erneuerungs-JGiven-Tests plus Zertifikatsprofil-, Widerrufs- und Authentisierungsregression ausführen; prüfen, dass Root-Rotation unberührt bleibt.

### Inkrement 8 – Server-seitiger Widerruf, Erreichbarkeit und Reconnect

**Ziel:** Verlorene/gesperrte Geräte ablehnen und bei ausgefallenem Home-Server geschützte Funktionen zuverlässig sperren, aber Reconnect ohne App-Neustart ermöglichen.

**Zuerst JGiven-Tests:** Server sperrt Geräte-/Zugriffszertifikat; gesperrtes Zertifikat wird vor Dispatch abgelehnt; ein anderes gültiges Gerät bleibt nutzbar; Client hält keinen autoritativen Widerrufszustand; Online-Status frisch/gültig; Status abgelaufen, unbekannt oder nicht erreichbar führt fail-closed zur Ablehnung; Home-Server offline blockiert geschützte Funktion mit klar erkennbarem Status; Reconnect-Versuch im selben App-Prozess; nach Wiederherstellung und frischer Prüfung wird Betrieb wieder möglich. Die Widerrufsbefugnis für Emmas Datenzugriff verbleibt bei Emmas Datenserver.

**Rotnachweis:** Gezielte Fälle müssen zeigen, dass veralteter/unbekannter Status derzeit fälschlich akzeptiert, gesperrte Credentials dispatched oder Reconnect nicht wiederherstellt. Assertionen prüfen sowohl Ablehnung als auch, dass keine geschützte Aktion ausgeführt wird.

**Danach Produktivcode:** Serverseitigen Widerrufszustand und Statusabfrage integrieren; Frischegrenze aus ADR erzwingen. Client-Verbindungszustand und Statusmeldung so gestalten, dass ein erneuter Verbindungsversuch ohne Prozessneustart den Zustand aktualisiert. Kein positiver Sicherheitscache über die definierte Frische hinaus.

**Grünnachweis:** Alle Widerrufs-/Verfügbarkeits-JGiven-Fälle, Envelope- und Zertifikatsprüfungen sowie Reconnect-Regressions ausführen. Offline-/Timeout-Fälle deterministisch über Fakes/Clock prüfen, keine externen Server voraussetzen.

### Inkrement 9 – Unabhängige Admin-Recovery

**Art:** Zunächst testfreie Design-/Entscheidungsanalyse für Hosting und Authentisierung; nach bestätigtem Design funktionale Tests wie unten.

**Ziel:** Emma kann unabhängig von einem verlorenen Client-Gerät Zugang erhalten, das verlorene Gerät sperren und ein Ersatzgerät mit dem gleichen sicheren Registrierungsablauf einrichten.

**Zuerst JGiven-Tests nach Designentscheidung:** Admin-Identität wird unabhängig vom verlorenen Gerät authentisiert; nicht autorisierte Person kann keinen Widerruf/keine Neuregistrierung auslösen; Emma sperrt ein verlorenes Gerät; dessen Zertifikat wird danach abgelehnt; Ersatzgerät durchläuft UUID/PAKE-Bootstrap, erhält neue Geräteidentität und nur explizit gewährte Rechte; Admin-Aktionen werden nachvollziehbar protokolliert; Wiederherstellung erfordert kein Exportieren privater Schlüssel.

**Rotnachweis:** Vor Produktivcode gezielt beweisen, dass ohne unabhängige Admin-Authentisierung ein unberechtigter Akteur blockiert wird und eine autorisierte Sperrung den verlorenen Schlüssel nicht weiter akzeptiert. Falls das Design noch unentschieden ist, bleibt dieser Schritt auf Analyse beschränkt; keine Tests für erfundene Recovery-UX.

**Danach Produktivcode:** Nach Designfreigabe minimalen Admin-Zugang, serverseitige Sperraktion und Wiederregistrierung über den bestehenden Bootstrap umsetzen. Keine Abhängigkeit von der Verfügbarkeit des verlorenen Telefons einführen.

**Grünnachweis:** Recovery-/Berechtigungs-JGiven-Tests sowie Sperr-/Reconnect-/PAKE-Regressions ausführen; autorisiertes Ersatzgerät und abgelehntes Altgerät im selben Ablauf nachweisen.

### Inkrement 10 – Szenario A vertikaler Ablauf

**Ziel:** Den ersten verbindlichen Nutzerablauf durch Stream-Protokoll, Handler/DI, testbare Services und Test-Persistenz-Fake Ende zu Ende bestätigen, ohne vollständiges DB-Startup vorauszusetzen.

**Zuerst JGiven-Tests:** In separaten lesbaren deutschen Stages vollständige positive Story: Emma stellt eine Einmal-ID bereit; Bjarne beginnt über den ungesicherten Transport; PAKE bindet und bestätigt beide Seiten; erforderliche Schlüssel-/Zertifikatsausstellung erfolgt danach; Nachrichten sind geschützt; Bjarne registriert Nutzer/Home-Server-Identität; Emmas Datenserver persistiert den registrierten Zustand mit zunächst null Datenrechten; passende Bestätigung wird zurückgesendet. Negative Stories: falsche/abgelaufene/verbrauchte UUID; falsche Gegenstelle; kein Zertifikat vor PAKE-Bestätigung; manipulierte/replayed Nachricht; falsches/gesperrtes Zertifikat; falsche Authority; Persistenz-/Handlerfehler brechen sicher ab und vergeben keine Rechte. Für jede Nachricht richtige Richtung, Sequenz, Typ und Dispatch beobachten.

**Rotnachweis:** Neue Story gezielt vor Handler-/Orchestrierungsintegration ausführen. Rote Assertion muss fehlenden oder unzulässigen vertikalen Übergang, falsche Antwort oder unerlaubte Rechtevergabe benennen; kein bloßer `NullPointerException`-/Setup-Fail als Nachweis.

**Danach Produktivcode:** Nur fehlende Handler-, DI-, Service- und Conversation-Verbindungen für Szenario A integrieren. Persistenz testweise faken, falls die Produktiv-DB noch nicht Teil des Protokollumfangs ist. Bestehende Module nutzen und separate Git-Repositories nur mit eigenem Scope bearbeiten.

**Grünnachweis:** Positive und negative End-to-End-JGiven-Stories, alle betroffenen Unit-/Adapter-Tests und Regressionen aus Inkrementen 1–9 ausführen; HTML-Report, endgültigen Diff und Teststatus prüfen. Szenario B und Server-zu-Server bleiben ausdrücklich spätere Arbeit.

## Akzeptanzkriterien

Der erste vollständige Szenario-A-Protokollumfang ist erst dann akzeptiert, wenn alle zutreffenden Kriterien erfüllt und durch Tests oder explizit bezeichnete Designentscheidungen belegt sind:

1. Registrierung setzt weder Domain/öffentliche CA noch manuelle Zertifikatskopie voraus; UUID wird manuell eingegeben, 5-Minuten-Standard ist konfigurierbar.
2. UUID ist an einen etablierten PAKE-/PSK-Bootstrap gebunden; beide Seiten bestätigen den Schlüssel/Transkript; jeder Fehlversuch verbraucht die ID; ein Neustart benötigt neue ID; Emma erhält den Fehlversuchshinweis.
3. Es gibt vor gegenseitiger PAKE-Bestätigung keine Zertifikatsausstellung. TLS nutzt kein Client-Zertifikat im Handshake.
4. Private Client-, Server- und Root-Schlüssel bleiben bei ihren Eigentümern; Client-Schlüssel entsteht im Android Keystore; der Server sichert Root-Schlüssel. Kein privater Schlüssel ist Teil einer Nachricht, eines Reports oder Logs.
5. Jede Nachricht nach Bootstrap ist kanonisch, signiert und verschlüsselt; sämtliche Bindungen (Identitäten, Sitzung, Typ, Version, Sequenz und Payload) werden geprüft; Manipulation, falsche Identität und Replay führen vor Dispatch zur Ablehnung.
6. Die Zertifikatsprofile geben keine unnötigen PII/Health-Daten preis. Authority von Home-Server-Identität, Gerät und Datenzugriff ist unterscheidbar. Emmas Datenserver stellt sein Zugriffszertifikat aus und kann es serverseitig widerrufen.
7. Registrierte Nutzer erhalten keine impliziten Datenrechte. Fehlende oder nicht frische Widerrufsinformation wird fail-closed behandelt; Clients sind nicht die Widerrufsquelle.
8. Leaf-Erneuerung nutzt zunächst 90 Tage plus 30 Tage Überlappung (jeweils konfigurierbar); überfällige Abholung erzeugt serverseitigen Hinweis. Root-Rotation ist davon getrennt.
9. Home-Server-Ausfall sperrt geschützte Funktionen mit verständlichem Status; Reconnect ohne App-Neustart stellt nach erfolgreicher frischer Prüfung den Betrieb wieder her.
10. Admin-Recovery hängt nicht ausschließlich vom verlorenen Gerät ab; Emma kann Altgerät sperren und Ersatzgerät durch denselben Registrierungsablauf führen.
11. Alle funktionalen Fälle sind JUnit/JGiven-Tests mit separaten deutschen Given-/When-/Then-Stages, lesbaren `@As`-Texten und Fakes/Spies statt Mockito. Der Rot-Nachweis zeigt den erwarteten Verhaltensfehler; nach Produktivcode sind betroffene neue und alte Tests grün und JGiven-Reports geprüft.
12. Szenario B, Server-zu-Server-Verteilung und vollständiges DB-Startup sind nicht versehentlich als Voraussetzung in den ersten Szenario-A-Abschluss aufgenommen.

## Unmittelbar nächster Arbeitsschritt

Die Bibliotheksprüfung und ein fokussierter JGiven-Testlauf für die Common-J-PAKE-Sitzung liegen vor. Vor einer produktiven Server-/Client-Integration als Nächstes eine unabhängige J-PAKE-Interoperabilitätsprüfung mit dem festgelegten DER-Profil ergänzen, danach den Adapter über bestehende Registrierungsnachrichten einbinden. Dabei die fünfminütige UUID-Erzeugung/-Ablaufzeit, atomare Einmalverwendung und den Zertifikatsausgabe-Guard ausdrücklich außerhalb des Kryptoprimitivs testen. Die bestehenden Common-Tests benötigen weiterhin einen reproduzierbaren vollständigen Common-Build.

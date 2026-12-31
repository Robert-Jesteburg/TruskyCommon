# TruskyCommon

Common classes to be used in any java project.

## Usage

If using an interface the concrete classes has to be created
via injection (by use of class InjectorFactory).

## PAKE adapter (experimental profile)

The public API is in `org.trusky.common.api.crypto.pake`; the opt-in Bouncy
Castle binding is in `org.trusky.common.impl.crypto.pake`. Application code
depends on `PakeSessionFactory`/`PakeSession`, not on Bouncy Castle classes.
The BC implementation is not installed by `CommonGuiceModule`; select it
explicitly so a different provider can bind the same SPI:

```java
Injector injector = Guice.createInjector(new BouncyCastlePakeModule());
PakeSessionFactory factory = injector.getInstance(PakeSessionFactory.class);
```

Each peer creates a distinct session with the same opaque client/server IDs,
the same fresh 16-byte session ID, and the same canonical lowercase UUID v4
token (passed as `char[]`). The token must have been generated from a
cryptographically secure random source; the adapter cannot verify entropy.
J-PAKE has no salt input; this profile does not add a non-standard salt.
BC converts the exact UTF-8 characters to the protocol's positive password
integer, so the canonical UUID spelling must be identical at both peers.
The caller clears its input array immediately after `create`.

The lifecycle below is pseudocode for each peer; `transport` must preserve the
message bytes and deliver the peer's message for the corresponding round:

```java
char[] token = readBootstrapTokenFromTheApprovedOutOfBandChannel();
PakeSession session;
try {
    session = factory.create(role, clientId, serverId, sessionId, token);
} finally {
    Arrays.fill(token, '\0');
}

try (PakeSession exchange = session) {
    byte[] round1 = exchange.createRound1Message();
    transport.sendRound1(round1);
    exchange.acceptRound1Message(transport.receivePeerRound1());

    byte[] round2 = exchange.createRound2Message();
    transport.sendRound2(round2);
    exchange.acceptRound2Message(transport.receivePeerRound2());

    byte[] confirmation = exchange.createKeyConfirmationMessage();
    transport.sendKeyConfirmation(confirmation);
    exchange.acceptKeyConfirmationMessage(transport.receivePeerKeyConfirmation());

    if (!exchange.isPeerConfirmed()) {
        throw new SecurityException("Peer confirmation failed");
    }
    byte[] sessionKey = exchange.deriveSessionKey(
            "registration-bootstrap".getBytes(StandardCharsets.US_ASCII));
    // Use this key only in the separately specified protected-message profile.
}
```

The wire messages are versioned DER sequences using profile
`GB-JPAKE-NIST3072-SHA256-HKDF-SHA256-v1`. Exchange round 1, validate the
peer's round 1, exchange round 2, validate round 2, exchange the explicit
round-3 key-confirmation messages, and validate the peer confirmation. Only
then may the application call `deriveSessionKey(purpose)`; it returns 32 bytes
derived with HKDF-SHA-256 from the confirmed J-PAKE keying material, the
canonical transcript hash, the profile, both IDs, the session ID, and the
purpose. The peers must use the same purpose. The round payload schema is
profile-specific; do not interoperate with a different wire profile merely
because it also uses J-PAKE.

The implementation uses BC `JPAKEParticipant` with the standardized
`NIST_3072` finite-field group and SHA-256, and performs the optional explicit
confirmation step. It binds profile/version, roles, both peer IDs and session
ID into the J-PAKE participant identifiers, then binds all six encoded
messages into HKDF. It is an adapter, not a security certification or proof
that the full registration protocol is production-ready.

The adapter deliberately does not own five-minute expiry, attempt throttling,
atomic token consumption, persistence, network framing, certificate issuance,
message signatures, or application AEAD. The server must atomically consume
the token and enforce expiry/attempt policy outside this primitive. Do not
issue a certificate or grant access before both peers confirm. Each session
is stateful, not thread-safe, and must be used for one exchange and closed.
BC clears its internal password character array when keying material is
calculated; the caller must clear its original. The adapter drops references
and clears stored transcript buffers on close, but Java `BigInteger` state
cannot be reliably zeroized. Side-channel review, independent interoperability
tests, and end-to-end protocol review remain required.

### Dependency and focused build

The adapter uses `org.bouncycastle:bcprov-jdk18on:1.87` (Bouncy Castle
License). The library is free for commercial use and redistribution; copies
or substantial portions must retain its copyright and permission notices.
This artifact has no Maven dependencies of its own. If later X.509 issuance
uses `bcpkix-jdk18on:1.87`, its dependency chain is `bcutil-jdk18on:1.87` and
`bcprov-jdk18on:1.87`, all under the same license. No X.509 adapter is
included because the certificate profile and authority rules are still open.

`crypto-adapter/` is an isolated Gradle build for these API/implementation
sources and their JGiven/JUnit tests; it does not claim to build all existing
Common sources. Dependencies are resolved from Maven Central; no IDE-local
Bouncy Castle JAR is required. In this nested checkout, run
`./gradlew -p TruskyCommon/crypto-adapter test` with the root wrapper. A
separate clone of TruskyCommon requires Gradle 8.0 installed and can run
`gradle -p crypto-adapter test`; this repository does not yet carry its own
wrapper.

The `jdk18on` artifact targets Java 8 and later, so its bytecode is compatible
with Java 17. The PAKE adapter uses BC's lightweight API and does not register
a global JCA provider. Android API 24 / Android Keystore operation has not
been instrument-tested; this PAKE exchange does not persist long-lived keys,
and this adapter is not an Android Keystore integration.

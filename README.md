# ShortReel backend (Java / Spring Boot)

Catalog + coin wallet + signed playback URLs + a request-signing/anti-tamper
layer for the short-drama streaming platform.

## Provenance — what this is and isn't

This project implements the **architectural patterns** found while
researching a commercial short-drama Android app (iJiami-protected,
decompiled and verified down to raw DEX bytecode with androguard). It is an
original implementation, not a copy:

- **All cryptographic keys here are freshly generated for this project**
  (see `SigningKeyGenerator`) — none are taken from, or interoperable with,
  the researched app's actual servers.
- **No brand names, package names, class names, or identifiers from the
  researched app appear anywhere in this code.**
- Where the researched scheme had a known weakness (AES-ECB for the
  signing payload), this implementation deliberately upgrades it
  (AES-GCM / direct keyed hashing) rather than reproducing the weakness —
  see the comments in `RequestSigningService` for exactly what changed and
  why.
- The one thing genuinely carried over is the *shape* of the techniques —
  hybrid RSA+AES request signing, a per-request random session key, a
  device-binding HMAC, HMAC-signed time-limited CDN playback URLs, a
  coin/VIP unlock economy — because those are general, well-established
  API-security and content-monetization patterns, not anyone's proprietary
  secret.

## Build & run

```
mvn spring-boot:run
```

Runs on `http://localhost:8080` with an in-memory H2 database (console at
`/h2-console`). Swap the `postgresql` driver in to point at a real database
for anything beyond local testing — the datasource URL is in
`src/main/resources/application.yml`.

**Note:** I wrote and reviewed all of this code by hand in my own sandbox, but
I could not actually compile or run it here — my workspace's network is
locked to a handful of package registries (npm, PyPI, crates.io, Go modules)
and does not include Maven Central, so `mvn` here can't pull Spring Boot's
dependencies. Build it on your own machine, where Maven Central is reachable,
and send me any compiler errors — happy to fix on sight.

## What's wired up

### Catalog & monetization
- `GET /api/series` / `GET /api/series/{id}` — catalog
- `GET /api/playback/{episodeId}?userId=...` — returns a short-lived (5 min),
  HMAC-signed playback URL, but only if the episode is free or already
  unlocked for that user. Nobody ever gets a bare, permanent CDN URL.
- `POST /api/unlock/coins` — spend coins to unlock one episode (idempotent,
  checks balance, records an `UnlockRecord`)
- `POST /api/unlock/ad-reward` — unlock via rewarded ad (intended to be
  called only from the ad network's server-to-server reward postback, not
  directly from the client)

### Request-signing / anti-tamper layer (new)
- `GET /api/handshake/public-key` — the one endpoint exempt from signature
  checking; hands a client this server's RSA public key to start the
  handshake.
- `RequestSigningFilter` enforces signing on every other `/api/**` call:
  client generates a random per-request AES session key, RSA-encrypts it
  with the server's public key (`X-Session-Key`), signs a canonical
  representation of the request with it (`X-Signature`), and sends a
  timestamp (`X-Timestamp`) the server checks against a 5-minute replay
  window.
- `X-Device-Binding` (optional) — an HMAC-SHA256 over a client-held device
  identifier, keyed by the per-request session key, so a leaked/replayed
  session key alone isn't enough to impersonate a different device.
- See the Javadoc on `RequestSigningService` for the exact handshake steps,
  and `CanonicalRequestBuilder` for how GET query params / POST JSON bodies
  are turned into the string that gets signed.
- Generate your own production keypair with:
  ```
  mvn compile exec:java -Dexec.mainClass=com.shortreel.security.SigningKeyGenerator
  ```
  and set `SHORTREEL_RSA_PUBLIC_KEY` / `SHORTREEL_RSA_PRIVATE_KEY` as env
  vars (see `application.yml`) — never commit real key material.

## What's deliberately not done yet

- **Auth**: `SecurityConfig` currently permits everything at the Spring
  Security layer (the signing filter above is separate and always active).
  Needs a decision — anonymous device-based accounts (zero-friction, what
  this app category usually does) vs. email/phone signup — before wiring
  real JWT auth (`jjwt` is already on the classpath for this).
- **Real CDN**: `VideoTokenService` signs URLs in the same HMAC/ACL/expiry
  shape Akamai's EdgeAuth uses, but there's no CDN behind it yet. Cloudflare
  Stream or Mux both do transcode + signed playback out of the box and
  would be far less to stand up than self-hosting Akamai-style edge auth.
- **Payments**: coin purchases aren't wired to a real payment processor yet
  — Stripe or Play Billing, your call.
- **Client reference implementation**: there's no Android/mobile client in
  this repo yet — just the backend contract described above.

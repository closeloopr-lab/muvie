# ShortReel backend (Java / Spring Boot)

Catalog + coin wallet + paid-video unlock + signed playback URLs + a
request-signing/anti-tamper layer for a short-drama streaming platform.

## Provenance — read this first

This rebuild is scoped strictly to what was actually confirmed while
researching a commercial short-drama Android app (iJiami-protected,
decompiled and verified down to raw DEX bytecode with androguard, 52 memory
dumps). Three categories of content in this repo, labeled consistently in
code comments:

1. **Confirmed from the client's own compiled code** — endpoint paths
   (grepped as literal strings directly out of the app's own classes) and
   JSON field names (read directly off the client's own `@SerializedName`
   -annotated request/response model classes). These are real, not guessed:
   e.g. `/quint/media/playInfo`, `/quint/order/paidVideo/unlock`, and fields
   like `contentId`/`episodeId`/`buyMode`/`paidType`/`mediaUrl`.
2. **Original implementation** — every line of actual business logic
   (what the server does when those endpoints are hit), every cryptographic
   key, and the request-signing handshake's construction. We only ever saw
   the client's side of that contract — what it sends and expects back —
   never the real server's internals, so this is this project's own design
   built to satisfy that contract.
3. **Explicitly flagged placeholders** — anywhere a real numeric value
   (coin prices, reward amounts, starting balance) or an enum's precise
   meaning (what `paidType=2` actually means) was never captured
   server-side, it's marked `_INFERRED` or `PLACEHOLDER` in code and must be
   decided by you before this is a real product.

One thing intentionally **not** reproduced: the researched client's real
server used a version/review-status field to detect when it was running
under app-store review and hide aggressive monetization prompts only from
reviewers. That's deceptive review behavior, not just a style choice —
`ConfigController` here returns the same status to everyone, always.

No brand names, package names, or other identifiers belonging to the
researched app appear anywhere in this code, and no API keys or trust
material from it were reused — see `security/` for the independent,
freshly-generated signing scheme.

## Build & run

```
mvn spring-boot:run
```

Runs on `http://localhost:8080` with an in-memory H2 database (console at
`/h2-console`, exempt from request signing). Swap in the `postgresql`
driver for anything beyond local testing.

**Note:** written and reviewed by hand, but not compiled in this sandbox —
Maven Central isn't reachable from here (see earlier note in git history).
Build on your own machine and send me any compiler errors.

## Full confirmed API surface

**Live Swagger doc (no server needed to view it):**
https://claude.ai/artifact/Wa4x6W1ozhC33bZ3LrWLPg

330 endpoint paths — the entire confirmed surface, not just the core loop —
are catalogued in `api-surface.json`. All 330 are routable in this backend:

- **11 have a genuine original implementation** (see the table below).
- The other **319** are served by `UnimplementedEndpointController`, which
  loads `src/main/resources/api-surface.json` and responds `501` with the
  path/module/confidence info rather than a bare `404` — so the full client
  surface is reachable and self-documenting, without pretending to have
  business logic we never captured.
- **HTTP methods for 316 of the 320 originally-catalogued paths are
  confirmed, not guessed** — extracted directly from the client's own
  Retrofit service-interface annotations (`net/OooOO0.java` in the
  decompiled tree defines every API call as an interface method; its
  `@GET`/`@POST`/`@PUT`/`@DELETE`-equivalent annotations survived
  decompilation as distinct, consistently-used annotation classes, just
  without their original human-readable names — matching each one's usage
  pattern against known calls resolved all four). Only the remaining 4
  paths (ones not found as a literal string in that interface file) still
  carry a naming-convention guess, flagged `x-method-confidence:
  inferred_from_path_naming_not_confirmed` in the OpenAPI doc.
- **10 additional endpoints were found** by scanning that same interface
  file for `@Path`-templated routes (e.g. `/quint/media/{infoPath}`) that
  the original literal-string grep missed entirely — these are listed with
  `found_via: retrofit_interface_path_template_scan` in the registry.
- `src/main/resources/static/openapi.json` is the same registry rendered as
  an OpenAPI 3.0.3 spec (also what the published Swagger doc above renders).
- 4 more paths (`*.json` / `ad_config_v2`) look like static CDN-served
  config files rather than API calls (consistent with the `static.ussss.cc`
  / `static.tudason.com` config domains found during the original PCAP/code
  research) and are listed separately in `api-surface.json`, not routed here.

**What this does and doesn't mean for "does this make the app work":**
confirmed paths + confirmed HTTP verbs is complete coverage of *where*
requests go and *how* — it is not request/response contracts. Only the 11
implemented endpoints have real field-level request/response schemas (read
out of actual `@SerializedName`-annotated POJOs); the other 319 are a
verified map of the territory, not working business logic.

## Confirmed real endpoints implemented here

| Method | Path (confirmed) | What it does here |
|---|---|---|
| GET | `/quint/album/home` | Flat catalog list |
| GET | `/quint/album/detail?contentId=` | One series' detail |
| GET | `/quint/media/playInfo?episodeId=&userId=` | Playback info; `mediaUrl` is our own signed, short-lived URL, empty if locked |
| POST | `/quint/order/paidVideo/unlock?userId=` | Attempts unlock via coins/VIP/ad-reward; returns `NO_NEED`/`LOCK`/`UNLOCK` |
| GET | `/quint/config/version/info/get` | Version/status config — same answer for everyone, no review-cloaking |
| POST | `/usertask/app/short-drama/coin/sign-in?userId=` | Daily coin reward (placeholder amount) |
| GET | `/usertask/app/short-drama/coin/tasks` | Placeholder task list |
| POST | `/usertask/app/short-drama/coin/tasks/ad/reward/verify` | Stubbed — real version must verify server-to-server with the ad network |
| GET | `/quint/auth/userInfo?userId=` | Profile/account/VIP info — field names from the real `UserInfo.java` POJO |
| POST | `/quint/behavior/app/addWatchHistory?userId=` | Batched watch-progress upload (real client sends an array, confirmed from the Retrofit interface's `List<AddWatchHistoryItemData>` parameter) |
| GET | `/quint/behavior/app/findBatchWatchHistory?userId=` | Read back stored watch progress (real client call takes no parameters at all — see code comment on why we still require `userId` here) |
| GET | `/api/handshake/public-key` | This server's RSA public key (start of the signing handshake; not a real-app path, our own) |

The real client's actual surface is far larger (hundreds of endpoints —
social features, watch history, comments, device management, multiple VIP
tiers, coin-card exchange, etc. — all confirmed present by the same string
search). This pass covers the core watch → paywall → unlock loop; extending
to any other confirmed path is straightforward using the same approach
(grep the client for the path and its model class, implement the shape,
write original logic behind it).

## Request-signing / anti-tamper layer

Unchanged from the prior pass — `RequestSigningFilter` now protects the
real path prefixes above (`/quint/`, `/usertask/`, `/order/`, `/commodity/`,
`/account/`) instead of a placeholder `/api/` namespace. See
`RequestSigningService`'s Javadoc for the handshake steps, and generate
your own keypair with:
```
mvn compile exec:java -Dexec.mainClass=com.shortreel.security.SigningKeyGenerator
```

## What's deliberately not done yet

- **Auth**: `SecurityConfig` permits everything at the Spring Security
  layer; the signing filter is separate and always active. Real user
  identity (anonymous device-based vs. email/phone) still needs deciding.
- **Real CDN**: `VideoTokenService` signs URLs in Akamai-EdgeAuth shape
  (confirmed from an earlier PCAP capture of the real app's CDN traffic),
  but there's no actual CDN/storage behind `mediaAssetKey` yet.
- **Payments**: no real payment processor wired to the coin/VIP purchase
  flow.
- **The ~300+ other confirmed endpoints** not covered in this pass (social/
  community features, watch history, device management, multi-tier VIP,
  coin-card exchange, etc.) — see the full path list we extracted if you
  want any of these prioritized next.

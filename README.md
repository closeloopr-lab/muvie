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

330 endpoint paths — the entire confirmed surface — are catalogued in
`api-surface.json`, and **every one of the 330 now has a real controller
method behind it** (no more `501`/`UnimplementedEndpointController` stubs —
that fallback controller is kept only as a genuine 404 safety net for
anything outside the confirmed path list). "Implemented" does **not** mean
all 330 have deep, production-grade business logic — it means each path
responds with a shape built for it, honestly split into three tiers:

- **Real, persisted logic** — the original 11-endpoint core loop (catalog,
  playback, unlock, coin sign-in, watch history) plus everything added
  across this pass that has somewhere real to live: social actions
  (watch-later, favorites, star voting/sign-in, shorts likes — all via a
  shared `UserSocialAction` table), posts/comments/follows (`SocialPost`,
  `SocialComment`, `SocialFollow`), personal playlists (`UserPlaylist`),
  device/session management (`DeviceSession`), and catalog-backed search
  and recommendation endpoints that query the real `AlbumRepository`.
- **Honest neutral placeholders** — endpoints with a confirmed path, verb,
  and (where available) real field names from the client's own
  `@SerializedName`-annotated POJOs, but no real backing system in this
  project (no live-TV lineup, mini-game catalog, ad-campaign engine,
  feature-flag service, translation provider, gifting/"intimacy" economy,
  IAP/payment processor). These return an honest empty list, neutral
  default, or no-op acknowledgement — never fabricated content — and are
  commented in code explaining exactly what's missing.
- **Stubbed-but-honest actions** — write-type endpoints (task completion,
  subscription cancellation, screenshot logging, etc.) that acknowledge the
  request (`BaseEntryDto.ok()`) without a real side effect, because the
  real side effect (crediting a reward, cancelling a real subscription)
  has no real backing system to perform it against yet.
- **HTTP methods for 326 of the 330 paths are confirmed, not guessed** —
  extracted directly from the client's own Retrofit service-interface
  annotations (`net/OooOO0.java` in the decompiled tree defines every API
  call as an interface method; its `@GET`/`@POST`/`@PUT`/`@DELETE`
  -equivalent annotations survived decompilation as distinct, consistently
  -used annotation classes, just without their original human-readable
  names — matching each one's usage pattern against known calls resolved
  all four). Only 4 `/in/*` paths (never matched as a literal string in
  that interface file) still carry a naming-convention guess, flagged
  `x-method-confidence: inferred_from_path_naming_not_confirmed` in the
  OpenAPI doc.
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

**What this does and doesn't mean for "does this make the app work":** all
330 paths are reachable with the right verb and a sensible response shape —
that's complete surface coverage. It is not complete business logic. A
meaningful subset (see "Real, persisted logic" above) has genuine
server-side state and behavior; the rest intentionally returns neutral,
clearly-flagged placeholders rather than invented data, because the real
systems behind them (live TV, mini-games, ad campaigns, payments,
translation, etc.) were never observed server-side — only the client's
request/response shapes were.

**Important caveat on verification:** this project could not be compiled
in this sandbox (Maven Central is unreachable here — see "Build & run"
below). Every file was checked by hand for brace balance, duplicate/
ambiguous `@RequestMapping`s across all controllers (none found), and
missing imports, but none of it has been run. Treat it as a solid,
consistent first draft to compile, fix, and test on your own machine
before relying on it.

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

This table is the original 11-endpoint core loop. The other ~250 endpoints
with real, persisted logic (social actions, follows/posts/comments,
playlists, device sessions, catalog search/recommendations) are grouped by
module across the `controller/` package — see each controller's class-level
Javadoc for exactly what's real vs. placeholder in that module, and
`api-surface.json` / the Swagger doc for the authoritative per-endpoint
status.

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
- **Payments**: no real payment processor wired to the coin/VIP purchase,
  IAP, or proxy-pay flows — those endpoints acknowledge the request without
  a real transaction behind it.
- **Live TV, mini-games, ad campaigns, translation, gifting/"intimacy"
  economy, messaging/notifications**: no real system backs any of these;
  their confirmed endpoints return honest neutral placeholders (see
  `MiscController`, `ShortsLiveGameController`, `HomeDiscoveryController`
  Javadocs for the full list and the reasoning per group).
- **Not compiled**: this sandbox can't reach Maven Central, so the code has
  been checked by hand (brace balance, no ambiguous `@RequestMapping`s, no
  missing imports) but never actually built. Compile this on your own
  machine first.

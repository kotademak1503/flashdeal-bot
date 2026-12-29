# Shopee Account Connection — Phase 10 Design

## Status

This phase prepares the integration boundary and records the supported authentication model. It does not claim that Shopee login is already available, and it does not collect Shopee usernames, passwords, cookies, or session tokens.

## Important distinction

FlashDeal Bot currently targets promo discovery and affiliate links. Shopee has different integration models:

1. **Shopee Affiliate Open API** — affiliate application credentials (App ID and Secret) are used by a server to call the affiliate API. This is not a general-purpose "Sign in with Shopee" identity provider, and a normal Shopee account login does not grant API access.
2. **Shopee Open Platform shop authorization** — a registered/approved partner app can send a seller/shop owner through Shopee's official authorization flow to grant shop permissions. This is intended for authorized shop integrations; it must not be presented as consumer/affiliate identity login.
3. **FlashDeal Bot user account** — if the app needs its own multi-user login, it must use a separate supported identity provider or a first-party account system. Do not imply that Shopee provides generic OAuth login unless Shopee explicitly approves and documents that product for this app.

The app must select the matching Shopee program and permissions before implementing a real authorization redirect or callback.

## Proposed user experience

- Settings contains an **Integrasi Shopee** section.
- Show one of these explicit states: Belum dikonfigurasi, Menunggu akses resmi, Terhubung, Koneksi kedaluwarsa, or Terputus.
- The connect action remains unavailable until the relevant Shopee app credentials, approved permissions, callback URL, and backend deployment are configured.
- If Shopee approves seller/shop authorization, label the action **Hubungkan Toko Shopee**, not **Login Shopee**.
- If the intended feature is affiliate product search/link generation, label it **Hubungkan API Shopee Affiliate** and explain that the owner must provision the affiliate API credentials.

## Security architecture

- Android app communicates only with the FlashDeal backend over HTTPS.
- Backend stores provider credentials in a managed secret store/environment variables; never in Android resources, BuildConfig, APK, repository, logs, or client-side preferences.
- OAuth authorization code exchange, signature generation, token refresh, and token revocation (where supported) happen server-side.
- Use a cryptographically secure random state value with short expiry to protect callback correlation and CSRF.
- Validate callback origin, redirect URI, state, authorization response, and provider account/shop identifiers.
- Store the minimum provider data required. Encrypt tokens at rest, restrict access per user, redact secrets from logs, and support disconnect/revoke.
- Never request or store a user's Shopee password, OTP, browser cookies, or copied session data.
- Do not scrape Shopee pages or automate interactive login.

## Required prerequisites before live implementation

- Confirm which product is being integrated: Affiliate Open API or seller/shop Open Platform.
- Obtain the corresponding official developer/partner approval and production credentials.
- Verify the exact Indonesia documentation for authorization endpoints, scopes, token lifetime/refresh, callback requirements, and permitted use.
- Deploy a backend with HTTPS callback URL and secret storage.
- Define account ownership and multi-user isolation.

## Implementation gates

### Gate A — Affiliate API

Proceed only when Shopee has issued the Affiliate App ID and Secret for the account/application and the permitted API operations are confirmed. Credentials are configured directly in backend secret storage, never sent in chat or committed to Git.

### Gate B — Seller/shop authorization

Proceed only when the Shopee Open Platform app is approved for the relevant category and Shopee's official authorization flow is confirmed for the Indonesia region. The resulting connection represents a seller/shop authorization, not a generic user login.

### Gate C — App login

If each FlashDeal user needs a personal app account, implement a separate identity layer. Do not reuse Shopee credentials or treat shop authorization as identity authentication.

## Current repository capabilities

The current app is a local-first Android app with a generic HTTPS JSON feed connector. It has no backend service, account system, OAuth callback endpoint, or Shopee credentials. Therefore live Shopee authentication cannot be safely activated by an Android-only code change.

## Acceptance criteria for the live integration phase

- Provider and account type are clearly identified in UI.
- No password/OTP/cookie collection exists.
- Secrets never appear in APK, Git history, CI logs, or client logs.
- Authorization uses only official documented endpoints and approved scopes.
- Callback state validation and token lifecycle are tested.
- Disconnect/revoke and expired/rejected authorization states are handled.
- Tests cover invalid state, callback errors, missing scopes, expired tokens, backend outage, and cross-user isolation.
- CI builds and tests pass before the phase is considered complete.

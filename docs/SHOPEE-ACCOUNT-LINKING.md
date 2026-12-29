# Shopee Buyer Access — Phase 10

## User requirement

FlashDeal Bot is intended for ordinary Shopee buyers. Users want to open product listings and complete purchases using their existing Shopee account. This is not Shopee Affiliate onboarding and not seller/shop authorization.

## Correct integration model

- Do not implement a "Sign in with Shopee" OAuth flow unless Shopee explicitly provides and approves a consumer identity product for this app. The public Shopee Indonesia help guidance describes account sign-in in Shopee's own app/site, including its supported login methods; it does not establish a general third-party OAuth login for FlashDeal Bot.
- FlashDeal Bot must not collect Shopee passwords, OTPs, passkeys, cookies, or session tokens.
- The user signs in directly in the official Shopee app or website. FlashDeal Bot opens a product URL using Android's standard external-app/browser handling. If Shopee is installed and Android resolves the link to it, the listing opens there; otherwise it may open in a browser.
- Checkout, payment, delivery address, and order management remain entirely in Shopee's official app/site. FlashDeal Bot does not process purchases or payment credentials.

## User experience

- Label the action **Buka di Shopee**, not **Login Shopee** or **Hubungkan Akun Shopee**.
- Explain that users may need to sign in within Shopee itself.
- Keep existing promo schedule, countdown, and reminder features in FlashDeal Bot.
- Product links must use valid user-provided or officially sourced URLs. Do not rewrite links to impersonate Shopee or bypass its controls.
- Handle missing/invalid URLs and the case where no compatible app/browser can open the link with a clear message.

## Security and privacy

- No Shopee credential fields in FlashDeal Bot.
- No extraction or reuse of Shopee app sessions.
- No web scraping, hidden WebView login, automated login, or OTP interception.
- No storage of Shopee account credentials or purchase/payment data.
- Opening a link is an explicit user action and hands off to the official Shopee app/site.

## Existing repository state

The app already opens saved promo product URLs using Android's URI handler. The online promo screen also opens product links. This is the appropriate basic buyer flow: Shopee handles account login and checkout externally. A separate account-linking backend is not needed for this requirement.

## Out of scope

Shopee Affiliate Open API, seller/shop Open Platform authorization, and generic FlashDeal Bot multi-user accounts are separate products and are not required for ordinary buyers to purchase on Shopee.

## Acceptance criteria

- Product links open through Android's supported app/browser resolution.
- User can complete sign-in and checkout only in the official Shopee app/site.
- FlashDeal Bot never asks for or stores Shopee passwords, OTPs, cookies, or payment credentials.
- Link-opening failures are handled gracefully.
- Existing local promo data and reminders continue to work.
- CI builds, tests, and lint pass.

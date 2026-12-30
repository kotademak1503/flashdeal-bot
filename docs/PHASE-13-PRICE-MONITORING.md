# Phase 13 — Price monitoring

## Included
- Online promo feed accepts an optional positive integer `priceAmount` or `currentPriceAmount`.
- Price observations are stored locally per feed item ID.
- On each manual feed refresh, the app compares the current amount with the previous observation and labels price increases/decreases.
- Snapshot storage is capped at 200 items and malformed stored JSON is handled safely.
- Existing feed items without a numeric amount continue to work without price comparison.

## Provider contract
The provider must be authorized to supply the feed over HTTPS. The amount field must be a positive integer in the provider's currency unit. The existing display `price` string remains the human-readable price label.

Example item:

```json
{
  "id": "item-123",
  "title": "Product name",
  "store": "Store",
  "price": "Rp125.000",
  "priceAmount": 125000,
  "url": "https://example.com/product/123",
  "startAtMillis": 1800000000000
}
```

## Limitations
- This is comparison between manual refreshes, not continuous background polling.
- Price correctness depends on the trusted feed provider.
- No marketplace page scraping, account automation, checkout, or credential handling is included.

# Phase 14 — Server time synchronization

## Included
- Reads the HTTP `Date` response header from a fixed HTTPS time endpoint.
- Estimates clock offset using the midpoint of request start and response receipt to reduce network-latency error.
- Stores the offset locally and uses it for countdowns, dashboard upcoming/started counts, reminder scheduling, and reminder notification text.
- Uses the device clock when no successful sync exists, the stored sync is older than 24 hours, or the device clock moves behind the recorded sync time.
- Uses bounded connection/read/call timeouts and does not follow redirects.
- Adds unit tests for offset calculation, positive and negative skew, and sync freshness.

## Behavior and limitations
- Server sync is attempted when the app starts and requires an internet connection.
- If the request fails, the app continues using device time; it does not block app startup.
- The HTTP Date header has one-second precision and may have network latency; midpoint estimation reduces but does not eliminate that uncertainty.
- WorkManager execution timing can still be delayed by Android battery and background-execution policies.
- No user account credentials or marketplace session data are sent.

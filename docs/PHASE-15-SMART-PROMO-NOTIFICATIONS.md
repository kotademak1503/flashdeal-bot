# Phase 15 — Smart Promo Notifications

## Features
- Three reminder stages: 24 hours, 1 hour, and 15 minutes before each saved promo.
- Stages whose lead time has passed are skipped. If the promo is less than 15 minutes away, the nearest 15-minute reminder is scheduled immediately.
- Unique WorkManager work names per deal and stage prevent duplicate queued reminders.
- Editing a promo replaces its stages; deleting it cancels all stages.
- If Android delays a worker until after the promo starts, the stale notification is discarded.
- The 15-minute reminder uses higher notification importance; earlier reminders use default importance.
- Notification permission and system notification settings are respected.

## Limitations
- WorkManager can be delayed by Android Doze and battery optimization.
- Android users can adjust channel importance in system settings.
- Notifications are local reminders only; no marketplace account access, stock reservation, or purchasing is performed.

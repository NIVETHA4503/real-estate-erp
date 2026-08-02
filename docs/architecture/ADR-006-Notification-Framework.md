# ADR-006: Notification Framework

| Field | Value |
|-------|-------|
| Status | Accepted |
| Date | 2026-08-02 |
| Deciders | Platform Architecture |
| Related | ADR-005 |

## Context

The product must notify users across multiple channels (email, SMS, WhatsApp, push) without baking provider SDKs into business modules.

## Decision

Adopt a **Strategy + Facade** notification architecture:

```
NotificationService (facade)
  → NotificationStrategy (per channel)
      → EmailStrategy → EmailService
      → SmsStrategy → SmsService
      → WhatsAppStrategy (stub)
      → PushStrategy (stub)
```

### Key types
- `NotificationChannel` — `EMAIL`, `SMS`, `WHATSAPP`, `PUSH`
- `NotificationRequest` — recipient, subject, message, templateCode, attributes
- `NotificationStrategy` — `getChannel()`, `send(request)`
- `NotificationService.notify(request, channels...)` — dispatches to registered strategies

### Provider ports
- `EmailService` / `SmsService` interfaces with **noop implementations** for Phase-1.
- Swap to SMTP/SES/SendGrid and Twilio/MSG91 without changing callers.

### Integration style
- Prefer event listeners to trigger notifications after domain commits (ADR-005).

## Consequences

### Positive
- Open/Closed: add channels without editing business use-cases.
- Provider substitution is localized.
- Testable with strategy mocks.

### Negative / Risks
- Noop providers can hide misconfiguration in lower environments (monitor logs).
- Template/i18n system not yet centralized.

### Follow-ups
- Template registry, user notification preferences, delivery receipts, retry/backoff.

## Alternatives Considered

| Option | Why rejected (for now) |
|--------|-------------------------|
| Single NotificationService with switch/case | Poor extensibility |
| External notification microservice first | Premature distribution |

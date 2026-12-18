# Notifications, Exceptions & Reporting — Member 6

## Observer Design Pattern

This module lets every part of the system announce what happened
without knowing who is listening.

### 1. The problem it solves
Requests, donations, stock and deliveries all change while the system
runs. Partners, coordinators and warehouse staff all need accurate
updates. Copying notification code into every module would couple them
together, so the modules publish one common event object and
subscribers decide what to do with it.

### 2. Participants

| Participant | Classes |
|---|---|
| Subject | `ReliefEventPublisher` |
| Observer interface | `ReliefObserver` |
| Concrete observers | `PartnerNotifier`, `ShortageEscalator` |
| Event object | `ReliefEvent` (with a `Kind` enum) |

Other modules only call `publisher.publish(event)` — they never touch
the subscribers.

### 3. Events published

| Event | Published by |
|---|---|
| `REQUEST_SUBMITTED` / `REQUEST_PROCESSED` | `ReliefRequestFacade` |
| `DONATION_RECEIVED` | `DonationService` |
| `STOCK_LOW` | inventory callers |
| `VOLUNTEER_ASSIGNED` / `DELIVERY_DONE` | dispatch module |

### 4. Reports
`ReportService` builds three plain-text reports shown on the
"Notifications & Reports" tab:

- **Inventory Report** — walks the Composite warehouse tree
  (Warehouse → Section → Location → Item) with quantities.
- **Pending Requests** — every request still in `SUBMITTED` status.
- **Partner Notifications & Shortage Alerts** — what partners were
  told and which stock levels fell to the minimum.

### 5. Integrations added in this module
- Verified donations now join warehouse stock through
  `InventoryService.findOrCreateItem` (a default
  Main Warehouse → Unsorted Donations → New Arrivals chain is created
  for new item names).
- Donations carry an expiration date (simple text, e.g. `2026-05-31`),
  stored in the `donations` table.
- The GUI has a tabbed window: Requests tab and
  Notifications & Reports tab.

### 6. Demo scenario
Compile the project (`run.bat` does it) and run:

```
java -cp "out;lib/*" relief.notify.NotificationsDemo
```

It publishes submitted/processed request events, a donation event and
a low-stock event, then prints the partner notifications and the
shortage alerts raised by the `ShortageEscalator`.

### 7. Benefit / trade-off
- **Benefit:** new notifications (email, SMS, more reports) need one
  new subscriber class — no existing module changes.
- **Trade-off:** subscribers run in publish order, and a failing
  subscriber affects those after it, so subscribers keep their work
  small and in-memory.

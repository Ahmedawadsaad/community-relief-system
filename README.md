# Community Relief Inventory & Volunteer Coordination System

A desktop (Java Swing + SQLite) prototype for a **simulated** non-profit network. It receives donated supplies,
builds aid kits, checks assistance requests from partner organizations, allocates limited stock, and schedules
volunteers for deliveries.

> **Prototype with fictional data only. This is not a live emergency-response service.**
> All organizations, people and addresses are made up.

## Run it

Requirements: **JDK 11 or newer** (tested with JDK 24). The scripts use the `java.exe` from the same JDK as
`javac`, so an older Java 8 on `PATH` does not break the launch.

```
run.bat          # compiles and starts the GUI (creates relief.db with demo data on first run)
run-tests.bat    # compiles and runs every scenario and test
```

To start again with fresh demo data, delete `relief.db`.

Demo accounts (no passwords; pick one at sign-in, and use *Switch user* any time):

| Account | Role | What they can do |
|---|---|---|
| Sara Coordinator | Coordinator | Everything |
| Khaled Stores | Warehouse staff | Donations, stock, kits |
| Mona Donor | Donor | Record donations, view reports |
| Rami (Riverside Kitchen) / Huda (Hope Bridge) | Partner representative | Submit or import their own organization's requests and see their notifications |
| Amal Haddad / Nour Saleh | Volunteer (DISPATCH; Nour also INTAKE) | Update their own deliveries |
| Omar Fadel | Volunteer (REVIEW) | Verify, approve or reject requests |

## Modules

| Module | Where in the GUI | Main classes |
|---|---|---|
| Accounts, partners & volunteer roles | *Partners & Volunteers* | `people.*`, `SecuredOperations` |
| Donations, inventory & aid kits | *Inventory & Donations*, *Aid Kits* | `donations.*`, `Warehouse…InventoryItem`, `kits.*` |
| Assistance requests & verification | *Assistance Requests* | `ReliefRequestFacade`, `RequestCreator`, `intake.*` |
| Allocation & reservation policies | *Allocation* | `allocation.*` |
| Volunteer dispatch & delivery | *Dispatch & Delivery* | `delivery.*`, `dispatch.*`, `audit.AuditLog` |
| Notifications, exceptions & reporting | *Notifications & Reports* | `notify.*` |

## Design patterns and UML

- [docs/PATTERNS.md](docs/PATTERNS.md) has the pattern matrix (problem, classes, scenario, benefit and trade-off) and the runnable scenarios.
- [docs/UML.md](docs/UML.md) has the class diagrams with the participants of every pattern.

12 GoF patterns are used: **Factory Method, Builder, Prototype** (creational), **Composite, Adapter, Facade, Proxy**
(structural), and **Strategy, Observer, State, Command, Chain of Responsibility** (behavioral).

## Project layout

```
src/relief/            requests, inventory composite, App entry point
src/relief/app/        ReliefSystem (wiring), ReliefCoordinator (facade), SecuredOperations (proxy), DemoData
src/relief/ui/         Swing screens
src/relief/people/     partners, volunteers' duties, accounts, roles, permissions
src/relief/intake/     request checks (chain) and partner record adapters
src/relief/donations/  donations, aid package builders
src/relief/kits/       reusable kit definitions
src/relief/allocation/ FIFO / urgency-first / fair-share policies
src/relief/dispatch/   volunteer profiles and matching strategies
src/relief/delivery/   delivery states and dispatch commands
src/relief/notify/     events, observers, reports
src/relief/audit/      audit log
test/                  PatternScenarios, FullSystemTest
docs/                  UML and pattern documentation
```

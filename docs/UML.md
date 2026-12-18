# UML Class Diagrams

The diagrams are written in Mermaid, so GitHub draws them directly.
They are split by area so each one stays readable. Every class shown is a real class in `src/`.

## 1. Overview: how the GUI reaches the system

```mermaid
classDiagram
    direction LR
    class MainWindow
    class ReliefPanel {
        <<abstract>>
        #ops: ReliefOperations
        #session: UserSession
        +refresh()
    }
    class ReliefOperations {
        <<interface>>
        +submitRequest()
        +approveRequest()
        +commitAllocation()
        +assignVolunteer()
        +confirmHandoff()
        +more operations()
    }
    class SecuredOperations {
        -real: ReliefCoordinator
        -session: UserSession
        -require(Permission)
    }
    class ReliefCoordinator {
        -actor: String
        +setActor()
    }
    class ReliefSystem
    class UserSession {
        +can(Permission) bool
    }
    class UserAccount
    class Role {
        <<enumeration>>
        COORDINATOR
        WAREHOUSE_STAFF
        DONOR
        PARTNER_REP
        VOLUNTEER
    }

    MainWindow --> ReliefSystem
    MainWindow *-- ReliefPanel
    ReliefPanel <|-- PeoplePanel
    ReliefPanel <|-- InventoryPanel
    ReliefPanel <|-- KitsPanel
    ReliefPanel <|-- RequestsPanel
    ReliefPanel <|-- AllocationPanel
    ReliefPanel <|-- DispatchPanel
    ReliefPanel <|-- ReportsPanel
    ReliefPanel --> ReliefOperations
    ReliefOperations <|.. SecuredOperations : Proxy
    ReliefOperations <|.. ReliefCoordinator : Real subject / Facade
    SecuredOperations --> ReliefCoordinator
    SecuredOperations --> UserSession
    UserSession --> UserAccount
    UserAccount --> Role
    ReliefCoordinator --> ReliefSystem

    ReliefSystem --> PeopleRepository
    ReliefSystem --> ReliefRequestFacade
    ReliefSystem --> InventoryService
    ReliefSystem --> DonationService
    ReliefSystem --> KitService
    ReliefSystem --> AllocationService
    ReliefSystem --> DeliveryService
    ReliefSystem --> AuditLog
    ReliefSystem --> ReportService
    ReliefSystem --> ReliefEventPublisher
```

## 2. Creational patterns: Factory Method, Builder, Prototype

```mermaid
classDiagram
    direction TB
    class RequestCreator {
        <<abstract>>
        +create(id, data, status, ...) ReliefRequest*
        +forType(Type)$ RequestCreator
    }
    class FoodCreator
    class HygieneCreator
    class ShelterCreator
    class MedicalCreator
    class ReliefRequest {
        <<abstract>>
        +type() Type*
        +requiredSkill() Skill*
        +defaultItem() String*
        +maxUnitsPerPerson() int*
    }
    RequestCreator <|-- FoodCreator
    RequestCreator <|-- HygieneCreator
    RequestCreator <|-- ShelterCreator
    RequestCreator <|-- MedicalCreator
    ReliefRequest <|-- FoodRequest
    ReliefRequest <|-- HygieneRequest
    ReliefRequest <|-- ShelterRequest
    ReliefRequest <|-- MedicalRequest
    FoodCreator ..> FoodRequest : creates
    HygieneCreator ..> HygieneRequest : creates
    ShelterCreator ..> ShelterRequest : creates
    MedicalCreator ..> MedicalRequest : creates
    ReliefRequestFacade ..> RequestCreator : uses

    class AidPackageBuilder {
        <<abstract>>
        #items: List~AidItem~
        +reset()
        +addItem(AidItem)
        +build() AidPackage*
    }
    class AidPackageDirector {
        +constructPackage(builder, items) AidPackage
    }
    AidPackageBuilder <|-- FoodPackageBuilder
    AidPackageBuilder <|-- HygienePackageBuilder
    AidPackageBuilder <|-- ShelterPackageBuilder
    AidPackageBuilder <|-- MedicalPackageBuilder
    AidPackageDirector --> AidPackageBuilder
    AidPackageBuilder ..> AidPackage : builds
    AidPackage o-- AidItem
    PackagePreparationService --> AidPackageDirector
    KitService --> PackagePreparationService
    KitService ..> AidPackageBuilder : picks by kit type

    class KitDefinition {
        +copy(newName) KitDefinition
        +withComponent(KitComponent) KitDefinition
    }
    KitDefinition o-- KitComponent
    KitService ..> KitDefinition : duplicateKit() clones
    KitRepository --> KitDefinition
```

## 3. Structural patterns: Composite, Adapter, Facade, Proxy

```mermaid
classDiagram
    direction TB
    class InventoryComponent {
        <<interface>>
        +getName() String
        +getTotalQuantity() int
        +getChildren() List
    }
    InventoryComponent <|.. Warehouse
    InventoryComponent <|.. WarehouseSection
    InventoryComponent <|.. StorageLocation
    InventoryComponent <|.. InventoryItem
    Warehouse o-- WarehouseSection
    WarehouseSection o-- StorageLocation
    StorageLocation o-- InventoryItem
    InventoryRepository ..> Warehouse : loads tree
    ReportService ..> InventoryComponent : walks tree
    InventoryPanel ..> InventoryComponent : draws JTree

    class PartnerRecordSource {
        <<interface>>
        +readRequests(partnerId) List~IncomingRequest~
    }
    class CsvPartnerAdapter
    class KeyValuePartnerAdapter
    class CsvRecordReader {
        +rows() List
    }
    class KeyValueRecordReader {
        +records() List~Map~
    }
    PartnerRecordSource <|.. CsvPartnerAdapter
    PartnerRecordSource <|.. KeyValuePartnerAdapter
    CsvPartnerAdapter --> CsvRecordReader : adaptee
    KeyValuePartnerAdapter --> KeyValueRecordReader : adaptee
    PartnerRecordSources ..> PartnerRecordSource : chooses by partner format
    ReliefRequestFacade ..> PartnerRecordSource : importRequests()

    class ReliefRequestFacade {
        +submitRequest()
        +approveRequest()
        +rejectRequest(reason)
        +verifyRequest()
        +importRequests()
    }
    ReliefRequestFacade --> RequestRepository
    ReliefRequestFacade --> RequestCheck
    ReliefRequestFacade --> ReliefEventPublisher
    ReliefCoordinator --> ReliefRequestFacade
    ReliefCoordinator --> AllocationService
    ReliefCoordinator --> DeliveryService
    ReliefCoordinator --> KitService
    ReliefCoordinator --> DonationService
    ReliefCoordinator --> DispatchInvoker

    class SecuredOperations {
        -require(Permission)
        -requireOwnDelivery(id)
    }
    ReliefOperations <|.. SecuredOperations
    ReliefOperations <|.. ReliefCoordinator
    SecuredOperations --> ReliefCoordinator : delegates
    SecuredOperations --> AuditLog : records DENIED
```

## 4. Behavioral patterns: Strategy, State, Command, Chain of Responsibility, Observer

```mermaid
classDiagram
    direction TB
    class AllocationPolicy {
        <<interface>>
        +getName() String
        +allocate(requests, available) List~AllocationLine~
    }
    AllocationPolicy <|.. FifoPolicy
    AllocationPolicy <|.. UrgencyFirstPolicy
    AllocationPolicy <|.. FairSharePolicy
    AllocationService --> AllocationPolicy
    AllocationService ..> AllocationPlan
    AllocationPlan o-- AllocationLine

    class MatchingStrategy {
        <<interface>>
        +match(volunteers, requests) Map
    }
    MatchingStrategy <|.. SkillBasedMatchingStrategy
    MatchingStrategy <|.. UrgencyFirstMatchingStrategy
    VolunteerMatchingService --> MatchingStrategy
    SkillBasedMatchingStrategy --> VolunteerFinder
    UrgencyFirstMatchingStrategy --> VolunteerFinder
    DeliveryService ..> VolunteerMatchingService : suggestVolunteers()

    class Delivery {
        -state: DeliveryState
        +assignTo(Volunteer)
        +schedulePickup(time)
        +confirmPickup()
        +confirmHandoff(recipient)
        +reportFailure(reason)
        +retry()
        +cancel(reason)
    }
    class DeliveryState {
        <<interface>>
    }
    Delivery --> DeliveryState
    DeliveryState <|.. BaseDeliveryState
    BaseDeliveryState <|-- PendingState
    BaseDeliveryState <|-- AssignedState
    BaseDeliveryState <|-- ScheduledState
    BaseDeliveryState <|-- PickedUpState
    BaseDeliveryState <|-- DeliveredState
    BaseDeliveryState <|-- FailedState
    BaseDeliveryState <|-- CancelledState
    Delivery --> Volunteer

    class DispatchCommand {
        <<interface>>
        +describe() String
        +execute()
    }
    DispatchCommand <|.. AssignVolunteerCommand
    DispatchCommand <|.. SchedulePickupCommand
    DispatchCommand <|.. ConfirmPickupCommand
    DispatchCommand <|.. ConfirmHandoffCommand
    DispatchCommand <|.. ReportFailureCommand
    DispatchCommand <|.. RetryDeliveryCommand
    DispatchCommand <|.. CancelDeliveryCommand
    DispatchInvoker ..> DispatchCommand : run()
    DispatchInvoker --> AuditLog
    AssignVolunteerCommand --> DeliveryService : receiver
    DeliveryService --> DeliveryRepository

    class RequestCheck {
        <<abstract>>
        -next: RequestCheck
        +then(next) RequestCheck
        +check(request, existing)
        #checkRequest()*
    }
    RequestCheck <|-- RequiredFieldsCheck
    RequestCheck <|-- PartnerCheck
    RequestCheck <|-- EligibilityCheck
    RequestCheck <|-- DuplicateCheck
    RequestCheck --> RequestCheck : next

    class ReliefObserver {
        <<interface>>
        +onEvent(ReliefEvent)
    }
    class ReliefEventPublisher {
        +subscribe(ReliefObserver)
        +publish(ReliefEvent)
    }
    ReliefEventPublisher o-- ReliefObserver
    ReliefObserver <|.. PartnerNotifier
    ReliefObserver <|.. ShortageEscalator
    ReliefObserver <|.. EventStore
    ReliefRequestFacade --> ReliefEventPublisher : publishes
    DonationService --> ReliefEventPublisher : publishes
    InventoryService --> ReliefEventPublisher : STOCK_LOW
    AllocationService --> ReliefEventPublisher : publishes
    DeliveryService --> ReliefEventPublisher : publishes
```

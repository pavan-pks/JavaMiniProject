# City Ambulance Dispatch System (P15)

A simple Java program that dispatches ambulances to emergency calls based on severity and availability.

## How to Run

```powershell
javac -d bin src/emergency/*.java
java -cp bin emergency.Main
```

---

## How It Works

1. **Incoming Call**: Creates an `EmergencyCall` with an auto-generated ID (`Call-1`, `Call-2`, ...), location, and severity (`Critical` or `Low`).
2. **Severity Triage**:
   - **Critical**: Dispatches **ICU Ambulance** (5 mins ETA). If ICU is busy, falls back to **Basic Ambulance** (12 mins ETA).
   - **Low**: Dispatches **ONLY Basic Ambulance** (keeps ICU free for critical cases).
3. **Queue & Custom Exception**: If no suitable ambulance is free (`isAlive()`), throws `NoAmbulanceAvailableException` and stores the call in a queue array.
4. **Priority Re-dispatch**: As ambulances finish (`isAlive()` / `join()`), **Critical** calls in the queue are dispatched before **Low** calls.

---

## Flowchart

```mermaid
flowchart TD
    A["Emergency Call (Location, Severity)"] --> B{"Severity?"}

    B -->|"Critical"| C{"ICU free?"}
    C -->|"Yes"| D["Dispatch ICU (Priority 10, 5m)"]
    C -->|"No"| E{"Basic free?"}
    E -->|"Yes"| F["Dispatch Basic (Priority 10, 12m)"]
    E -->|"No"| G["Throw NoAmbulanceAvailableException<br/>+ Add to Queue"]

    B -->|"Low"| H{"Basic free?"}
    H -->|"Yes"| I["Dispatch Basic (Priority 5, 12m)"]
    H -->|"No"| G

    D --> J["Ambulance Thread runs"]
    F --> J
    I --> J

    J --> K["Ambulance arrives & finishes"]
    K --> L{"Calls in queue?"}
    L -->|"Yes"| M["Serve Critical first, then Low"]
    M --> B
    L -->|"No"| N["Done"]
```

---

## Class Diagram

```mermaid
classDiagram
    class Dispatchable {
        <<interface>>
        +dispatch(EmergencyCall call)
    }

    class EmergencyCall {
        +int count$
        +String id
        +String location
        +String severity
        +EmergencyCall(location)
        +EmergencyCall(location, severity)
    }

    class Ambulance {
        <<abstract>>
        +String name
        +EmergencyCall call
        +responseTime()* int
        +dispatch(EmergencyCall call)
        +run()
    }

    class BasicAmbulance {
        +responseTime() int
    }

    class ICUAmbulance {
        +responseTime() int
    }

    class DispatchCenter {
        +Ambulance icu
        +Ambulance basic
        +EmergencyCall[] queue
        +receiveCall(EmergencyCall call)
        +dispatch(EmergencyCall call)
        +waitForIdle()
    }

    class NoAmbulanceAvailableException

    Ambulance ..|> Dispatchable : implements
    Ambulance --|> Thread : extends
    BasicAmbulance --|> Ambulance : extends
    ICUAmbulance --|> Ambulance : extends
    DispatchCenter ..|> Dispatchable : implements
    DispatchCenter --> EmergencyCall : queues & dispatches
    DispatchCenter ..> NoAmbulanceAvailableException : throws
```

---

## Files (`src/emergency/`)

| File | Concept |
| :--- | :--- |
| [`EmergencyCall.java`](file:///d:/Projects/JavaMiniProject/src/emergency/EmergencyCall.java) | Constructor overloading & auto ID |
| [`Dispatchable.java`](file:///d:/Projects/JavaMiniProject/src/emergency/Dispatchable.java) | Interface in package `emergency` |
| [`NoAmbulanceAvailableException.java`](file:///d:/Projects/JavaMiniProject/src/emergency/NoAmbulanceAvailableException.java) | Custom exception (`extends Exception`) |
| [`Ambulance.java`](file:///d:/Projects/JavaMiniProject/src/emergency/Ambulance.java) | Abstract `Thread` class (`setPriority`, `run`, `start`) |
| [`BasicAmbulance.java`](file:///d:/Projects/JavaMiniProject/src/emergency/BasicAmbulance.java) | Overrides `responseTime()` (12m) |
| [`ICUAmbulance.java`](file:///d:/Projects/JavaMiniProject/src/emergency/ICUAmbulance.java) | Overrides `responseTime()` (5m) |
| [`DispatchCenter.java`](file:///d:/Projects/JavaMiniProject/src/emergency/DispatchCenter.java) | Triage, array queue, `isAlive()` & `join()` |
| [`Main.java`](file:///d:/Projects/JavaMiniProject/src/emergency/Main.java) | Interactive menu & demo |

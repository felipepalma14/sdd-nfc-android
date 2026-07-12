## Context

The Tap2Transfer project is a greenfield Android application with no existing NFC implementation. The project uses a single `:app` module with Clean Architecture (MVVM), Jetpack Compose, Hilt, and Kotlin. The codebase currently contains only boilerplate files.

This POC establishes NFC communication between two Android devices using APDU commands over HCE (Host Card Emulation). The architecture must support:
- Two device roles: Sender (Reader mode) and Receiver (HCE Card mode)
- Single APK with mode toggle for testing
- Custom AID registration for NFC Type 4 Tag communication
- JSON-based APDU payloads for debuggability
- Clean separation between protocol layer and UI layer

**Current State**: Empty Android project with Gradle configured (compileSdk 36, minSdk 29, Hilt not yet added).

**Constraints**:
- Single `:app` module (no multi-module)
- Kotlin only (no Java)
- Compose-only UI (no XML layouts)
- Hilt for DI
- KotlinX Serialization for JSON
- minSdk 29 (HCE available since API 19)

## Goals / Non-Goals

**Goals:**
- Establish NFC APDU communication between two devices in a single tap
- Implement Command Pattern for protocol extensibility
- Separate protocol concerns from UI concerns via StateMapper
- HCE service launches Intent for receiver confirmation (thin service)
- 50s timeout with visible countdown on sender
- Pulsing Compose animation during connection phase
- Settings menu for test data configuration
- Session lifecycle management with cleanup

**Non-Goals:**
- Real banking integration (POC only)
- Production-grade security (no encryption, no certificate pinning)
- Background NFC processing (foreground only)
- Multi-session support (one session at a time)
- Offline transaction queuing
- Backend API integration
- ProGuard/R8 configuration

## Decisions

### 1. HCE for Device-to-Device Communication

**Decision**: Use Host Card Emulation (HCE) with `IsoDep` technology.

**Rationale**: Android Beam is deprecated since API 29 (our minSdk). HCE is the standard approach for NFC device-to-device communication. One device emulates a card (Receiver), the other reads it (Sender).

**Alternatives Considered**:
- Android Beam: Deprecated, not available on minSdk 29
- NFC Peer-to-Peer with NDEF: Limited to NDEF messages, not suitable for complex APDU exchange
- Bluetooth: Higher latency, requires pairing, not "tap" UX

### 2. Command Pattern for Protocol Layer

**Decision**: Use Command Pattern with `NfcCommand` interface, where each command knows how to serialize itself to APDU bytes and parse responses.

**Rationale**: Commands are independent, composable, and testable. New commands can be added without modifying existing code (Open/Closed Principle). The protocol can evolve without breaking the UI layer.

**Alternatives Considered**:
- Pure State Machine: Rigid, mixes protocol and UI concerns, hard to extend
- Pure Command Pattern without State: No clear "where am I" for UI
- Strategy Pattern: Better for runtime behavior switching, not sequential command execution

**Chosen**: Hybrid approach - Commands drive the protocol, StateMapper derives UI states from command results.

### 3. JSON Payloads in APDU Data Field

**Decision**: Use JSON (KotlinX Serialization) for APDU data payloads.

**Rationale**: Debuggability is critical for POC. JSON payloads are human-readable in logs and NFC sniffers. KotlinX Serialization is already preferred in the project.

**Alternatives Considered**:
- Raw binary: More compact, but harder to debug
- Protobuf: More efficient, but adds complexity for POC
- CBOR: Binary JSON, but less tooling support

**Trade-off**: Larger payload size (~2x binary), but acceptable for POC. Maximum APDU data is ~230 bytes (short APDU), JSON payloads fit well within this limit.

### 4. Thin HCE Service with Intent Launch

**Decision**: HCE service only interprets APDU commands and launches Intent for user interaction. No business logic in the service.

**Rationale**: Separation of concerns. The service is a communication pipe. Business logic, state management, and UI are outside the service. The service launches a ConfirmationActivity via Intent when `INIT_SESSION` is received.

**Alternatives Considered**:
- Service with embedded UI logic: Violates single responsibility, hard to test
- Service with ViewModel injection: Complex lifecycle, service and ViewModel have different lifecycles
- Service with LocalBroadcast: Deprecated, more complex than Intent

### 5. ConfirmationStateHolder as Hilt Singleton

**Decision**: Use a Hilt singleton `ConfirmationStateHolder` to coordinate state between HCE service and ConfirmationActivity.

**Rationale**: Both components are in the same process and can access the same Hilt singleton. The holder uses `MutableStateFlow` for reactive state updates. Simple, no IPC complexity.

**Alternatives Considered**:
- Intent extras only: Activity can't update service state
- SharedPreferences: Not reactive, requires polling
- LocalBroadcast: Deprecated, no state persistence
- Bound Service: Complex lifecycle, overkill for POC

### 6. Custom AID in Proprietary Range

**Decision**: Register custom AID `F0 00 00 00 01 01 02` in the proprietary range (F- prefix).

**Rationale**: F- prefix is reserved for proprietary applications per ISO 7816-4. No conflict with standard NFC Forum AIDs. Registered in `AndroidManifest.xml` via `<host-apdu-service>`.

### 7. Single APK with Mode Toggle

**Decision**: Single APK with settings toggle between Sender and Receiver mode.

**Rationale**: Simplifies testing. One app installs on both devices. User switches mode in settings. No need to maintain two separate codebases.

### 8. Polling Model for GET_STATUS

**Decision**: Reader polls `GET_STATUS` every 1 second until user confirms or timeout.

**Rationale**: HCE is half-duplex - card can only respond, not push data. Reader must poll for status updates. 1-second interval balances responsiveness with NFC traffic.

**Alternatives Considered**:
- Continuous polling (no delay): Wastes NFC bandwidth
- Longer interval (5s): Too slow for good UX
- Event-driven: Not possible in HCE (card can't push)

### 9. Compose Pulsing Animation

**Decision**: Use `rememberInfiniteTransition()` with `animateFloat()` for pulsing circle animation.

**Rationale**: Native Compose animation, no external dependencies. Simple expand/contract effect using scale transformation. Shows only during `CONNECTING` state.

### 10. 50s Timeout with Coroutine

**Decision**: Use `withTimeout(50_000L)` in ViewModel coroutine scope.

**Rationale**: Kotlin coroutine timeout is clean and composable. Cancels the entire pipeline on timeout. Countdown is calculated by comparing elapsed time.

**Alternatives Considered**:
- Handler.postDelayed: Manual management, less composable
- CountDownTimer: Android-specific, less flexible

### 11. Sender Amount Input (Inline)

**Decision**: Amount input field is inline on Sender screen, pre-filled from Settings default amount. User can modify before tapping.

**Rationale**: Settings stores the default amount (persistent). Sender screen reads it via `SettingsDataStore.getDefaultAmount()` and pre-fills. User can change the amount per transaction without modifying Settings. This gives both convenience (common amount pre-filled) and flexibility (ad-hoc amounts).

**Implementation**: SenderViewModel exposes `defaultAmount: StateFlow<Double>` loaded on init. SenderScreen manages local `amount: MutableState` via `rememberSaveable`, initialized from ViewModel default. SenderContent receives `amount` and `onAmountChange` params. NavGraph simplified: `sender` route (no amount argument).

### 12. IsoDep Documentation Cleanup

**Decision**: Keep IsoDep as the APDU transport layer. Rename documentation references from "Tag" to "HCE card" for accuracy.

**Rationale**: `IsoDep.transceive()` is the Android API for sending APDUs to HCE cards. "Tag" is an NFC Forum term for physical NFC tags. Our target is an HCE card (virtual card emulated by another phone), not a physical tag. Cleaning up terminology improves code clarity without changing functionality.

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| HCE service killed by system | Acceptable for POC. Production would need foreground service |
| NFC connection drops mid-flow | Timeout handles this. Reader emits ERROR, cleanup runs |
| ConfirmationActivity cold start delay | GET_STATUS polling handles this - returns WAITING until activity is ready |
| Multiple sessions attempted | ConfirmationStateHolder is singleton - new session overwrites old state |
| JSON payload exceeds APDU limit | POC payloads are small (~100 bytes). Monitor in testing |
| Reader polls indefinitely | 50s timeout cancels the pipeline coroutine |
| Activity killed during confirmation | StateHolder survives (Hilt singleton). Activity recreates and reads state |

## Migration Plan

This is a greenfield POC - no migration needed. The implementation will be additive to the existing empty project.

**Implementation Order**:
1. Add Hilt and KotlinX Serialization dependencies
2. Create APDU protocol layer (commands, responses, parser)
3. Create NfcTransport interface
4. Implement HCE service with CommandHandler
5. Implement Reader service with CommandPipeline
6. Create ConfirmationStateHolder
7. Create ConfirmationActivity
8. Create StateMapper
9. Create ViewModels and UseCases
10. Create Compose UI screens
11. Create Settings screen with SharedPreferences
12. Wire up navigation
13. Add tests

## Open Questions

- **Polling frequency**: Is 1 second the right interval for GET_STATUS polling? May need adjustment based on testing.
- **Error SW codes**: Should we use standard ISO 7816 error codes or custom codes for application errors?
- **Animation timing**: Should the pulsing animation speed change based on connection state?
- **Receiver screen content**: What should the receiver screen show beyond "Ready to receive"? Log of past sessions?

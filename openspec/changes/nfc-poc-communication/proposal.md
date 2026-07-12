## Why

The Tap2Transfer project needs a functional NFC communication layer to enable fund transfers between devices. Currently, there is no NFC implementation in the codebase. This POC establishes the foundational communication protocol using APDU commands over NFC HCE (Host Card Emulation), enabling two Android devices to exchange transaction data in a single tap. This is the first step toward a production-ready NFC transfer feature.

## What Changes

- **NFC HCE Service**: New `HostApduService` implementation that interprets incoming APDU commands and launches a confirmation Intent on the receiver device
- **NFC Reader Service**: New reader mode implementation using `NfcAdapter.enableReaderMode()` to communicate with HCE cards via IsoDep (APDU transport layer)
- **APDU Protocol Layer**: Command Pattern implementation with custom commands (`INIT_SESSION`, `GET_STATUS`, `END_SESSION`) using JSON payloads and a custom AID (`F0000000010102`)
- **Command Pipeline**: Composable command execution pipeline for the reader side, supporting sequential APDU exchanges in a single NFC session
- **State Derivation**: StateMapper that derives UI states from command execution results, separating protocol logic from UI concerns
- **Confirmation Activity**: Launched by HCE service via Intent when `INIT_SESSION` is received, allowing the receiver user to confirm or cancel the transaction
- **Confirmation State Holder**: Hilt singleton shared between HCE service and ConfirmationActivity for state coordination
- **Sender Screen**: Compose UI with inline amount input field (pre-filled from Settings default), pulsing animation during connection, 50s countdown timer, and status display
- **Receiver Screen**: Compose UI showing "Ready to receive" state
- **Settings Screen**: Configuration menu for testing (mode selection, default amount, agency, account, holder name)
- **Session Management**: UUID-based session ID created by sender, cleaned up on timeout and `END_SESSION`
- **50s Timeout**: Countdown visible on sender UI, triggers cleanup on both sides

## Capabilities

### New Capabilities

- `nfc-apdu-protocol`: APDU command/response framework with Command Pattern, custom AID registration, JSON payload serialization, and status word handling
- `nfc-hce-service`: Host Card Emulation service for receiver side, handling APDU interpretation and Intent launching for user confirmation
- `nfc-reader-service`: NFC Reader mode implementation for sender side, managing HCE card discovery, IsoDep APDU communication, and command pipeline execution
- `nfc-session-management`: Session lifecycle management including UUID generation, state coordination between devices via ConfirmationStateHolder, and cleanup on completion/timeout
- `nfc-sender-ui`: Compose UI for sender flow with inline amount input, pulsing animation, timeout countdown, and state-driven content rendering
- `nfc-receiver-ui`: Compose UI for receiver flow with confirmation activity and ready state display
- `nfc-settings`: Settings screen with SharedPreferences persistence for mode selection, default amount, and test data configuration
- `jacoco-coverage`: JaCoCo integration with 80% minimum coverage enforcement and automatic report generation

### Modified Capabilities

- `app-navigation`: Navigation graph simplified — sender route no longer requires amount argument

## Impact

- **New Files**: ~30+ Kotlin files across data, domain, di, ui, and test layers
- **Dependencies**: Hilt (existing), KotlinX Serialization (existing), Compose Navigation (existing)
- **Android Manifest**: New service declaration for `NfcHceService` with APDU service metadata, new activity declaration for `ConfirmationActivity`, NFC permissions
- **Resources**: New `xml/apdu_service.xml` for AID registration
- **Testing**: Unit tests for commands, pipeline, state mapper, viewmodels
- **Build System**: JaCoCo plugin added to version catalog and app module
- **CI**: Coverage enforcement on every test run (80% minimum)

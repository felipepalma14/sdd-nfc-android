## ADDED Requirements

### Requirement: HCE Service Activation
The system SHALL implement `NfcHceService` extending `HostApduService`, annotated with `@AndroidEntryPoint` for Hilt injection.

#### Scenario: Service starts on AID match
- **WHEN** reader sends SELECT AID matching `F0000000010102`
- **THEN** Android starts `NfcHceService` and calls `processCommandApdu()`

### Requirement: APDU Command Handling
The system SHALL parse incoming APDU bytes via `ApduParser` and delegate to `CommandHandler` for processing.

#### Scenario: Valid command received
- **WHEN** `processCommandApdu()` receives a valid APDU
- **THEN** the service parses the command and returns the appropriate response bytes

#### Scenario: Unknown command received
- **WHEN** `processCommandApdu()` receives an APDU with unknown INS code
- **THEN** the service returns SW `6D00` (instruction code not supported)

### Requirement: Confirmation Activity Launch
The system SHALL launch `ConfirmationActivity` via Intent when `INIT_SESSION` command is received, passing `amount` and `sessionId` as extras.

#### Scenario: INIT_SESSION received
- **WHEN** HCE service receives `INIT_SESSION` command
- **THEN** the service launches `ConfirmationActivity` with `FLAG_ACTIVITY_NEW_TASK` and returns `SESSION_READY` response

#### Scenario: Activity already running
- **WHEN** HCE service receives `INIT_SESSION` and `ConfirmationActivity` is already running
- **THEN** the service re-launches the activity with new data (singleTop launch mode)

### Requirement: State Reading on GET_STATUS
The system SHALL read the current state from `ConfirmationStateHolder` when processing `GET_STATUS` command, returning `WAITING`, `CONFIRMED`, or `CANCELLED` accordingly.

#### Scenario: User confirmed
- **WHEN** GET_STATUS is received and `ConfirmationStateHolder` state is `Confirmed`
- **THEN** the service returns account data JSON with SW `9000`

#### Scenario: User cancelled
- **WHEN** GET_STATUS is received and `ConfirmationStateHolder` state is `Cancelled`
- **THEN** the service returns error SW `6F00` with cancellation message

#### Scenario: Waiting for confirmation
- **WHEN** GET_STATUS is received and `ConfirmationStateHolder` state is `Waiting`
- **THEN** the service returns JSON with `status: "WAITING"` and SW `9000`

### Requirement: Session Cleanup
The system SHALL clean up session state via `ConfirmationStateHolder.cleanup()` when `END_SESSION` command is received.

#### Scenario: END_SESSION received
- **WHEN** HCE service receives `END_SESSION` command
- **THEN** the service calls `stateHolder.cleanup()` and returns ACK response

### Requirement: Service Deactivation
The system SHALL handle service deactivation via `onDeactivated()` callback when NFC connection is lost.

#### Scenario: Tag lost
- **WHEN** NFC connection is lost during active session
- **THEN** the service logs the deactivation reason and cleans up state if needed

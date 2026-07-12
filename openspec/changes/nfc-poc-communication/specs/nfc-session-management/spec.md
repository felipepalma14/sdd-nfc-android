## ADDED Requirements

### Requirement: Session ID Generation
The system SHALL generate a UUID v4 session ID when the sender initiates a transfer, included in the `INIT_SESSION` APDU payload.

#### Scenario: Session ID created
- **WHEN** user taps "Start Transfer" on sender
- **THEN** the system generates a UUID and includes it in the session

### Requirement: Confirmation State Holder
The system SHALL implement `ConfirmationStateHolder` as a Hilt `@Singleton` with `MutableStateFlow<ConfirmationState>` for state coordination between HCE service and ConfirmationActivity.

#### Scenario: Initial state
- **WHEN** app starts
- **THEN** `ConfirmationStateHolder` state is `Pending`

#### Scenario: Waiting state
- **WHEN** HCE service receives `INIT_SESSION`
- **THEN** `ConfirmationStateHolder` transitions to `Waiting(amount, sessionId)`

#### Scenario: Confirmed state
- **WHEN** user taps CONFIRM on ConfirmationActivity
- **THEN** `ConfirmationStateHolder` transitions to `Confirmed(accountData)`

#### Scenario: Cancelled state
- **WHEN** user taps CANCEL on ConfirmationActivity
- **THEN** `ConfirmationStateHolder` transitions to `Cancelled`

### Requirement: Session Cleanup on Success
The system SHALL clean up session state via `ConfirmationStateHolder.cleanup()` when `END_SESSION` command is processed.

#### Scenario: Successful completion
- **WHEN** `END_SESSION` is received with status `SUCCESS`
- **THEN** `ConfirmationStateHolder` resets to `Pending` state

### Requirement: Session Cleanup on Timeout
The system SHALL clean up session state when the 50-second timeout expires on the sender side.

#### Scenario: Timeout expires
- **WHEN** 50 seconds elapse without completing the flow
- **THEN** the sender pipeline is cancelled and emits `CommandResult.Error`

### Requirement: Session Cleanup on Error
The system SHALL clean up session state when any error occurs during the NFC communication.

#### Scenario: NFC disconnect
- **WHEN** NFC connection is lost during active session
- **THEN** both sender and receiver clean up their session state

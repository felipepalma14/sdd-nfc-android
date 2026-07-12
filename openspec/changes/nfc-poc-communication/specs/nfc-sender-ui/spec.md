## ADDED Requirements

### Requirement: Sender Screen Amount Input
The system SHALL display an amount input field (`OutlinedTextField`) on the Sender screen in IDLE state, pre-filled with the default amount from `SettingsDataStore`. The user MUST enter a valid amount before starting the transfer.

#### Scenario: Input pre-filled with default
- **WHEN** sender screen loads in IDLE state
- **THEN** the amount input field is displayed with the default amount from Settings

#### Scenario: User enters amount
- **WHEN** user types a value in the amount input field
- **THEN** the input updates locally and is used when "Start Transfer" is tapped

#### Scenario: Empty amount
- **WHEN** user taps "Start Transfer" with empty or zero amount
- **THEN** the transfer does not start (button disabled or validation error)

### Requirement: Sender Screen State Display
The system SHALL display different content based on `NfcState`: IDLE shows amount input + start button, CONNECTING shows pulsing animation, SEND_AMOUNT shows sending status, WAITING_CONFIRMATION shows countdown, SUCCESS shows account data, ERROR shows error message.

#### Scenario: IDLE state
- **WHEN** sender screen loads
- **THEN** the screen displays an amount input field and a "Start Transfer" button

#### Scenario: CONNECTING state
- **WHEN** NFC connection is being established
- **THEN** the screen displays a pulsing circle animation that expands and contracts

#### Scenario: SEND_AMOUNT state
- **WHEN** amount is being sent to receiver
- **THEN** the screen displays "Sending..." status message

#### Scenario: WAITING_CONFIRMATION state
- **WHEN** waiting for receiver user to confirm
- **THEN** the screen displays "Waiting for confirmation..." with timeout countdown

#### Scenario: SUCCESS state
- **WHEN** transfer completes successfully
- **THEN** the screen displays received account data (agency, account, holder name)

#### Scenario: ERROR state
- **WHEN** an error occurs
- **THEN** the screen displays error message with option to retry

### Requirement: Pulsing Animation
The system SHALL display a pulsing circle animation during CONNECTING state using `rememberInfiniteTransition()` with scale animation from 0.8f to 1.2f over 1 second.

#### Scenario: Animation starts
- **WHEN** state transitions to CONNECTING
- **THEN** a circle expands and contracts repeatedly

#### Scenario: Animation stops
- **WHEN** state transitions away from CONNECTING
- **THEN** the animation stops and is replaced by appropriate content

### Requirement: Timeout Countdown
The system SHALL display a countdown timer from 50 seconds during the transfer flow, updating every second, with red color when less than 10 seconds remain.

#### Scenario: Countdown starts
- **WHEN** user taps "Start Transfer"
- **THEN** the countdown begins at 50 seconds

#### Scenario: Countdown updates
- **WHEN** 1 second elapses
- **THEN** the countdown decrements by 1

#### Scenario: Countdown warning
- **WHEN** countdown is less than 10 seconds
- **THEN** the countdown text turns red

#### Scenario: Countdown expires
- **WHEN** countdown reaches 0
- **THEN** the flow is cancelled and error state is shown

### Requirement: Sender ViewModel
The system SHALL implement `SenderViewModel` with `StateFlow<NfcState>` and `StateFlow<Long>` for UI state and time remaining, using `viewModelScope` for coroutine execution. The ViewModel SHALL inject `SettingsDataStore` to load the default amount.

#### Scenario: Load default amount
- **WHEN** ViewModel is initialized
- **THEN** it reads the default amount from `SettingsDataStore` and exposes it as `StateFlow<String>`

#### Scenario: Start transfer
- **WHEN** user taps "Start Transfer"
- **THEN** ViewModel calls `StartTransferUseCase` with the entered amount and collects results

#### Scenario: State updates
- **WHEN** `CommandResult` is received from pipeline
- **THEN** ViewModel updates `uiState` via `StateMapper`

### Requirement: Start Transfer Use Case
The system SHALL implement `StartTransferUseCase` that invokes `NfcRepository.startTransfer(amount)` and returns `Flow<CommandResult>`.

#### Scenario: Use case invoked
- **WHEN** `StartTransferUseCase` is called with an amount
- **THEN** it calls `nfcRepository.startTransfer(amount)` and returns the flow

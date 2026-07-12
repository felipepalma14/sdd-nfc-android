## ADDED Requirements

### Requirement: Receiver Screen Display
The system SHALL display a "Ready to receive" state when the app is in Receiver mode, indicating the device is waiting for NFC connection.

#### Scenario: Receiver ready
- **WHEN** app is in Receiver mode and screen loads
- **THEN** the screen displays "Ready to receive" message with NFC icon

### Requirement: Confirmation Activity
The system SHALL implement `ConfirmationActivity` as an `@AndroidEntryPoint` activity that displays the transfer amount and CONFIRM/CANCEL buttons, reading agency/account/holderName from `SettingsDataStore`.

#### Scenario: Activity launched
- **WHEN** HCE service receives `INIT_SESSION`
- **THEN** `ConfirmationActivity` opens with amount displayed

#### Scenario: User confirms
- **WHEN** user taps CONFIRM button
- **THEN** the activity reads account data from settings, calls `stateHolder.confirm()`, and finishes

#### Scenario: User cancels
- **WHEN** user taps CANCEL button
- **THEN** the activity calls `stateHolder.cancel()` and finishes

### Requirement: Confirmation Activity Layout
The system SHALL display transfer amount, pre-filled agency, account, and holder name from settings, with CONFIRM and CANCEL buttons in a centered column layout.

#### Scenario: Amount displayed
- **WHEN** ConfirmationActivity opens
- **THEN** the amount received via Intent extra is displayed

#### Scenario: Account data displayed
- **WHEN** ConfirmationActivity opens
- **THEN** agency, account, and holder name are read from `SettingsDataStore` and displayed

### Requirement: Receiver ViewModel
The system SHALL implement `ReceiverViewModel` with `StateFlow<ReceiverState>` for UI state management, primarily showing IDLE or WAITING state.

#### Scenario: Initial state
- **WHEN** receiver screen loads
- **THEN** ViewModel state is `ReceiverState.IDLE`

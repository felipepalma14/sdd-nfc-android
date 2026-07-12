## ADDED Requirements

### Requirement: Settings SharedPreferences
The system SHALL implement `SettingsDataStore` using SharedPreferences for persisting settings: mode (SENDER/RECEIVER), amount, agency, account, holderName.

#### Scenario: Default values
- **WHEN** settings are first accessed
- **THEN** mode defaults to "SENDER", amount to 0.0, agency/account/holderName to empty strings

#### Scenario: Update mode
- **WHEN** user changes mode setting
- **THEN** the new mode is persisted in SharedPreferences

#### Scenario: Update amount
- **WHEN** user changes amount setting
- **THEN** the new amount is persisted in SharedPreferences

### Requirement: Settings Screen
The system SHALL display a settings screen with mode toggle (Sender/Receiver), amount input, agency input, account input, and holder name input.

#### Scenario: Mode toggle
- **WHEN** settings screen loads
- **THEN** the current mode is displayed and can be toggled between Sender and Receiver

#### Scenario: Amount input
- **WHEN** user enters an amount
- **THEN** the amount is saved to SharedPreferences and used for transfers

#### Scenario: Account data input
- **WHEN** user enters agency, account, and holder name
- **THEN** the values are saved to SharedPreferences and used in ConfirmationActivity

### Requirement: Settings ViewModel
The system SHALL implement `SettingsViewModel` with `StateFlow<Settings>` for observing current settings and update methods for each setting.

#### Scenario: Observe settings
- **WHEN** settings screen loads
- **THEN** ViewModel emits current settings from SharedPreferences

#### Scenario: Update setting
- **WHEN** user changes a setting
- **THEN** ViewModel calls the corresponding SharedPreferences update method

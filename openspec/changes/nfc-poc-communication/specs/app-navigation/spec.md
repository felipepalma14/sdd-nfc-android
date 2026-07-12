## ADDED Requirements

### Requirement: Navigation Routes
The system SHALL define navigation routes for home, settings, sender, receiver, and confirmation screens using Compose Navigation.

#### Scenario: Home route
- **WHEN** app launches
- **THEN** the navigation starts at the home screen

#### Scenario: Navigate to settings
- **WHEN** user taps settings button on home screen
- **THEN** navigation moves to settings screen

#### Scenario: Navigate to sender
- **WHEN** user taps sender button on home screen
- **THEN** navigation moves to sender screen

#### Scenario: Navigate to receiver
- **WHEN** user taps receiver button on home screen
- **THEN** navigation moves to receiver screen

### Requirement: Back Navigation
The system SHALL support back navigation from settings, sender, and receiver screens to the home screen.

#### Scenario: Back from settings
- **WHEN** user presses back on settings screen
- **THEN** navigation returns to home screen

#### Scenario: Back from sender
- **WHEN** user presses back on sender screen
- **THEN** navigation returns to home screen

#### Scenario: Back from receiver
- **WHEN** user presses back on receiver screen
- **THEN** navigation returns to home screen

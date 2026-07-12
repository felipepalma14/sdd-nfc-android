## 1. Project Setup

- [x] 1.1 Add Hilt plugin and dependencies to build.gradle.kts (app and project level)
- [x] 1.2 Add KotlinX Serialization plugin and dependencies
- [x] 1.3 Add Compose Navigation dependency
- [x] 1.4 Add Turbine dependency for Flow testing
- [x] 1.5 Create `Tap2TransferApplication` class with `@HiltAndroidApp`
- [x] 1.6 Add NFC permissions and feature declaration to AndroidManifest.xml
- [x] 1.7 Create `apdu_service.xml` with custom AID `F0000000010102`

## 2. APDU Protocol Layer

- [x] 2.1 Create `NfcCommand` interface with `insCode`, `toApdu()`, `parseResponse()` methods
- [x] 2.2 Create `CommandResult` sealed class (SelectSent, SessionInitialized, WaitingConfirmation, AccountReceived, Error)
- [x] 2.3 Create `TransferSession` data class with `@Serializable` annotation
- [x] 2.4 Create `AccountData` data class with `@Serializable` annotation
- [x] 2.5 Create `StatusRequest`, `StatusResponse`, `SessionAck`, `EndSessionRequest`, `AckResponse`, `ErrorResponse` data classes
- [x] 2.6 Create `SelectAidCommand` implementing `NfcCommand`
- [x] 2.7 Create `InitSessionCommand` implementing `NfcCommand`
- [x] 2.8 Create `GetStatusCommand` implementing `NfcCommand`
- [x] 2.9 Create `EndSessionCommand` implementing `NfcCommand`
- [x] 2.10 Create `ApduParser` object for parsing APDU bytes to `NfcCommand`
- [x] 2.11 Create `ResponseFactory` object for creating APDU response bytes
- [x] 2.12 Create `PayloadSerializer` for JSON ↔ ByteArray conversion
- [x] 2.13 Create `NfcTransport` interface with `send(apdu: ByteArray): ByteArray`
- [x] 2.14 Create `CommandPipeline` class for executing command sequences

## 3. NFC Services

- [x] 3.1 Create `NfcHceService` extending `HostApduService` with `@AndroidEntryPoint`
- [x] 3.2 Create `CommandHandler` class for interpreting APDU commands
- [x] 3.3 Implement `processCommandApdu()` in HCE service
- [x] 3.4 Implement `onDeactivated()` in HCE service
- [x] 3.5 Create `NfcReaderTransport` implementing `NfcTransport` with `IsoDep`
- [x] 3.6 Create `NfcReaderService` with `ReaderCallback` for tag discovery
- [x] 3.7 Implement reader mode enable/disable logic
- [x] 3.8 Register `NfcHceService` in AndroidManifest.xml with intent filter
- [x] 3.9 Register `ConfirmationActivity` in AndroidManifest.xml

## 4. Session Management

- [x] 4.1 Create `ConfirmationState` sealed class (Pending, Waiting, Confirmed, Cancelled)
- [x] 4.2 Create `ConfirmationStateHolder` Hilt singleton with `MutableStateFlow`
- [x] 4.3 Implement `waiting()`, `confirm()`, `cancel()`, `cleanup()` methods
- [x] 4.4 Create `CleanupSessionUseCase` for session cleanup

## 5. State and Mapping

- [x] 5.1 Create `NfcState` sealed class (IDLE, CONNECTING, SEND_AMOUNT, WAITING_CONFIRMATION, SUCCESS, ERROR)
- [x] 5.2 Create `ReceiverState` sealed class (IDLE, WAITING, ERROR)
- [x] 5.3 Create `StateMapper` class for deriving `NfcState` from `CommandResult`

## 6. Domain Layer

- [x] 6.1 Create `NfcRepository` interface with `startTransfer(amount): Flow<CommandResult>`
- [x] 6.2 Create `NfcRepositoryImpl` implementing `NfcRepository`
- [x] 6.3 Create `StartTransferUseCase` invoking `NfcRepository`
- [x] 6.4 Create `SettingsDataStore` for persisting settings with SharedPreferences

## 7. Dependency Injection

- [x] 7.1 Create `AppModule` providing SharedPreferences-backed SettingsDataStore
- [x] 7.2 Create `NfcModule` providing `NfcTransport`, `NfcRepository` bindings
- [x] 7.3 Create `RepositoryModule` for repository bindings

## 8. UI - Sender

- [x] 8.1 Create `SenderViewModel` with `StateFlow<NfcState>` and `StateFlow<Long>`
- [x] 8.2 Implement `startTransfer()` method with 50s timeout
- [x] 8.3 Create `SenderScreen` composable with state-based content
- [x] 8.4 Create `SenderContent` composable (stateless)
- [x] 8.5 Create `PulsingAnimation` composable with expand/contract effect
- [x] 8.6 Create `TimeoutCountdown` composable with red warning
- [x] 8.7 Create `ConnectingContent`, `SendingContent`, `WaitingContent`, `SuccessContent`, `ErrorContent` composables
- [x] 8.8 Add `@Preview` annotations to all composables

## 9. UI - Receiver

- [x] 9.1 Create `ReceiverViewModel` with `StateFlow<ReceiverState>`
- [x] 9.2 Create `ReceiverScreen` composable
- [x] 9.3 Create `ReceiverContent` composable (stateless)
- [x] 9.4 Create `ReadyContent` composable for idle state
- [x] 9.5 Create `ConfirmationActivity` with `@AndroidEntryPoint`
- [x] 9.6 Create `ConfirmationContent` composable with amount, account data, CONFIRM/CANCEL buttons
- [x] 9.7 Add `@Preview` annotations to all composables

## 10. UI - Settings

- [x] 10.1 Create `SettingsViewModel` with `StateFlow<Settings>`
- [x] 10.2 Create `SettingsScreen` composable
- [x] 10.3 Create `SettingsContent` composable (stateless) with mode toggle, amount, agency, account, holder name inputs
- [x] 10.4 Add `@Preview` annotations

## 11. UI - Home and Navigation

- [x] 11.1 Create `HomeScreen` composable with mode selection buttons
- [x] 11.2 Create `HomeContent` composable (stateless)
- [x] 11.3 Create `NavGraph` composable with routes for home, settings, sender, receiver
- [x] 11.4 Create `MainActivity` with `@AndroidEntryPoint` and `setContent`
- [x] 11.5 Create `Tap2TransferTheme` composable

## 12. Testing

- [x] 12.1 Write unit tests for `SelectAidCommand`, `InitSessionCommand`, `GetStatusCommand`, `EndSessionCommand`
- [x] 12.2 Write unit tests for `ApduParser`
- [x] 12.3 Write unit tests for `ResponseFactory`
- [x] 12.4 Write unit tests for `CommandPipeline`
- [x] 12.5 Write unit tests for `StateMapper`
- [x] 12.6 Write unit tests for `SenderViewModel` with Turbine
- [x] 12.7 Write unit tests for `ReceiverViewModel`
- [x] 12.8 Write unit tests for `SettingsViewModel`
- [x] 12.9 Write unit tests for `StartTransferUseCase`
- [x] 12.10 Write unit tests for `ConfirmationStateHolder`
- [x] 12.11 Run `./gradlew test` and verify all tests pass
- [x] 12.12 Run `./gradlew lint` and fix any lint errors

## 13. JaCoCo Configuration

- [x] 13.1 Add jacoco version to gradle/libs.versions.toml
- [x] 13.2 Apply jacoco plugin in app/build.gradle.kts
- [x] 13.3 Configure debug build type with coverage enabled
- [x] 13.4 Create jacocoTestReport task (HTML + XML)
- [x] 13.5 Create checkCoverage task enforcing 80% minimum
- [x] 13.6 Configure finalizedBy for automatic report generation on test run
- [x] 13.7 Verify ./gradlew test generates coverage report
- [x] 13.8 Verify ./gradlew checkCoverage fails build below 80%

## 14. Sender Amount Input

- [x] 14.1 Update `SenderContent` to include `OutlinedTextField` for amount input
- [x] 14.2 Update `SenderScreen` to manage amount state locally
- [x] 14.3 Inject `SettingsDataStore` in `SenderViewModel` for default amount
- [x] 14.4 Simplify `NavGraph` route (remove amount argument from `sender/{amount}`)
- [x] 14.5 Update `SenderContent` previews for input field variations

## 15. Documentation Updates

- [x] 15.1 Update `proposal.md` (sender input, IsoDep naming)
- [x] 15.2 Update `design.md` (Decision #1 update, new decision for amount input)
- [x] 15.3 Update `nfc-sender-ui/spec.md` (amount input requirement)
- [x] 15.4 Update `nfc-reader-service/spec.md` (Tag → HCE card naming)
- [x] 15.5 Update `tasks.md` with new task sections

## ADDED Requirements

### Requirement: APDU Command Interface
The system SHALL define an `NfcCommand` interface with `insCode: Byte`, `toApdu(): ByteArray`, and `parseResponse(response: ByteArray): CommandResult` methods.

#### Scenario: Command serialization
- **WHEN** a command's `toApdu()` method is called
- **THEN** the system returns a valid APDU byte array with CLA, INS, P1, P2, Lc, Data, and Le fields

#### Scenario: Response parsing
- **WHEN** a command's `parseResponse()` method is called with a valid APDU response
- **THEN** the system returns a `CommandResult` representing success or failure

### Requirement: Custom AID Registration
The system SHALL register a custom AID `F0 00 00 00 01 01 02` in the proprietary range (F- prefix) via `AndroidManifest.xml` `<host-apdu-service>`.

#### Scenario: AID selection
- **WHEN** a reader sends a SELECT AID command with `F0000000010102`
- **THEN** the HCE service is activated and responds with FCI template

#### Scenario: Unknown AID
- **WHEN** a reader sends a SELECT AID command with an unrecognized AID
- **THEN** the system returns error SW `6A82` (file not found)

### Requirement: SELECT AID Command
The system SHALL implement `SelectAidCommand` with INS code `0x01`, standard SELECT APDU format (CLA `0x00`, P1 `0x04`, P2 `0x00`).

#### Scenario: Successful selection
- **WHEN** reader sends SELECT AID with valid AID
- **THEN** card responds with FCI template containing the AID and SW `9000`

### Requirement: INIT_SESSION Command
The system SHALL implement `InitSessionCommand` with INS code `0x10`, proprietary CLA `0x80`, carrying JSON payload with `sessionId`, `amount`, `currency`, `timestamp`.

#### Scenario: Session initialization
- **WHEN** reader sends INIT_SESSION with valid JSON payload
- **THEN** card responds with JSON containing `sessionId` and `status: "READY"` and SW `9000`

#### Scenario: Invalid payload
- **WHEN** reader sends INIT_SESSION with malformed JSON
- **THEN** card responds with SW `6F00` (no precise diagnosis)

### Requirement: GET_STATUS Command
The system SHALL implement `GetStatusCommand` with INS code `0x11`, proprietary CLA `0x80`, carrying JSON payload with `sessionId`.

#### Scenario: Status when confirmed
- **WHEN** reader sends GET_STATUS and user has confirmed
- **THEN** card responds with JSON containing `status: "CONFIRMED"`, `agency`, `account`, `holderName` and SW `9000`

#### Scenario: Status when waiting
- **WHEN** reader sends GET_STATUS and user has not confirmed
- **THEN** card responds with JSON containing `status: "WAITING"` and SW `9000`

#### Scenario: Status when cancelled
- **WHEN** reader sends GET_STATUS and user has cancelled
- **THEN** card responds with SW `6F00` and error message

### Requirement: END_SESSION Command
The system SHALL implement `EndSessionCommand` with INS code `0x12`, proprietary CLA `0x80`, carrying JSON payload with `sessionId` and `status`.

#### Scenario: Successful session end
- **WHEN** reader sends END_SESSION with valid sessionId
- **THEN** card cleans up session state and responds with JSON `status: "ACK"` and SW `9000`

### Requirement: JSON Payload Serialization
The system SHALL use KotlinX Serialization for JSON encoding/decoding of APDU payloads, with UTF-8 byte encoding.

#### Scenario: Serialize transfer session
- **WHEN** a `TransferSession` object is serialized
- **THEN** the system produces valid JSON with `sessionId`, `amount`, `currency`, `timestamp` fields

#### Scenario: Deserialize account data
- **WHEN** a JSON response with `agency`, `account`, `holderName` is received
- **THEN** the system produces an `AccountData` object

### Requirement: Command Pipeline
The system SHALL implement a `CommandPipeline` that executes a sequence of `NfcCommand` objects against an `NfcTransport`, emitting `CommandResult` for each command.

#### Scenario: Sequential execution
- **WHEN** pipeline contains commands [A, B, C]
- **THEN** commands are executed in order, each receiving the transport's response

#### Scenario: Pipeline error handling
- **WHEN** a command returns `CommandResult.Error`
- **THEN** the pipeline stops executing remaining commands and emits the error

### Requirement: State Mapper
The system SHALL implement a `StateMapper` that derives `NfcState` from `CommandResult`, mapping protocol results to UI states.

#### Scenario: Map select sent
- **WHEN** `CommandResult.SelectSent` is received
- **THEN** mapper returns `NfcState.CONNECTING`

#### Scenario: Map session initialized
- **WHEN** `CommandResult.SessionInitialized` is received
- **THEN** mapper returns `NfcState.SEND_AMOUNT`

#### Scenario: Map waiting confirmation
- **WHEN** `CommandResult.WaitingConfirmation` is received
- **THEN** mapper returns `NfcState.WAITING_CONFIRMATION`

#### Scenario: Map account received
- **WHEN** `CommandResult.AccountReceived` is received
- **THEN** mapper returns `NfcState.SUCCESS` with account data

#### Scenario: Map error
- **WHEN** `CommandResult.Error` is received
- **THEN** mapper returns `NfcState.ERROR` with error message

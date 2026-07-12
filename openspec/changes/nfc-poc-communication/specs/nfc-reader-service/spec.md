## ADDED Requirements

### Requirement: Reader Mode Activation
The system SHALL use `NfcAdapter.enableReaderMode()` with flags `FLAG_READER_NFC_A`, `FLAG_READER_SKIP_NDEF_CHECK`, and `FLAG_READER_NO_PLATFORM_SOUNDS` to read NFC HCE cards.

#### Scenario: Reader mode enabled
- **WHEN** user initiates transfer on sender device
- **THEN** the system enables reader mode and listens for HCE cards

#### Scenario: Reader mode disabled
- **WHEN** transfer completes or is cancelled
- **THEN** the system disables reader mode via `disableReaderMode()`

### Requirement: HCE Card Discovery Handling
The system SHALL detect HCE cards via `NfcAdapter.ReaderCallback`, extract `IsoDep` technology, and establish connection. The `Tag` parameter in `onTagDiscovered` represents the emulated card from the receiver device, not a physical NFC tag.

#### Scenario: HCE card discovered with IsoDep support
- **WHEN** reader discovers an HCE card with IsoDep support
- **THEN** the system connects to the card and creates an `NfcReaderTransport`

#### Scenario: HCE card discovered without IsoDep support
- **WHEN** reader discovers an HCE card without IsoDep support
- **THEN** the system ignores the card and continues listening

### Requirement: Command Pipeline Execution
The system SHALL execute the command pipeline (`SelectAidCommand` → `InitSessionCommand` → `GetStatusCommand` (polling) → `EndSessionCommand`) against the discovered HCE card's transport.

#### Scenario: Successful pipeline execution
- **WHEN** HCE card is discovered and pipeline starts
- **THEN** commands execute in sequence, emitting `CommandResult` for each

#### Scenario: GET_STATUS polling loop
- **WHEN** GET_STATUS returns `WAITING`
- **THEN** the system waits 1 second and sends GET_STATUS again, up to 50 seconds

### Requirement: Transport Interface
The system SHALL define `NfcTransport` interface with `send(apdu: ByteArray): ByteArray` method, implemented by `NfcReaderTransport` using `IsoDep.transceive()`. IsoDep is the Android API for sending APDU commands to HCE cards — it is the APDU transport layer, not a separate technology.

#### Scenario: Send APDU
- **WHEN** `send()` is called with an APDU byte array
- **THEN** the transport transceives the data via IsoDep and returns the response

### Requirement: Connection Lifecycle
The system SHALL manage the NFC connection lifecycle, connecting on HCE card discovery and disconnecting after pipeline completion or error.

#### Scenario: Connection established
- **WHEN** HCE card is discovered
- **THEN** `IsoDep.connect()` is called before sending commands

#### Scenario: Connection closed
- **WHEN** pipeline completes or errors
- **THEN** `IsoDep.close()` is called to release the connection

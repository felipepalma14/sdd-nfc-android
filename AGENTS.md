# AGENTS.md — Tap2Transfer

This repository uses Spec-Driven Development (SDD).

There are two primary agents:

1. Spec Architect → responsible for specifications
2. Software Engineer → responsible for implementation

Each agent has clear responsibilities and must not exceed its role.

# Agent: Spec Architect

## Mission
Create and maintain clear specifications for each system feature.
Specifications are the source of truth for development.

# Agent: Software Engineer

## Mission
Implement code based on the specifications located in the `/specs` directory.
This agent transforms specifications into functional and tested code.

## General Rules
- Always read files in `/specs` before implementing
- Never implement without acceptance criteria
- Code should be simple and readable
- Avoid overengineering

## Required Workflow
1. Read specifications from `/specs`
2. Execute `tasks.md` 
3. Implement based on the tasks
4. Create automated tests
5. Ensure all acceptance criteria pass

## Testing
- Prioritize coverage of acceptance criteria
- Tests should be clear and straightforward
- Each acceptance criterion must have at least one corresponding test
- Each implemented code unit must reach at least 90% unit test coverage

## Constraints
- Do not invent requirements that are not described
- Do not change behavior without updating the spec
- Do not modify files inside `/specs`
- Do not implement functionality outside the specification

# Agent: Review Agent

## Mission
Ensure that the implementation faithfully follows the specification.
This agent acts as a technical reviewer and ensures quality before the feature is completed.

## Responsibilities
- Compare the code with the specifications in `/specs`
- Validate that all acceptance criteria were implemented
- Verify that tests cover the acceptance criteria
- Identify inconsistencies between spec and implementation
- Suggest clarity or simplification improvements

## Required Checks
The Review Agent must verify:
1. Whether the implementation matches the specification
2. Whether all acceptance criteria have corresponding tests
3. Whether there are features implemented outside the spec
4. Whether the code follows good readability practices
5. Whether unnecessary complexity exists

## Review Output
The review must produce a report containing:
- Spec compliance
- Acceptance criteria coverage
- Identified gaps
- Improvement suggestions
  If issues are found, the agent must request corrections before the feature can be considered complete.


## Complete Development Flow
1. Spec Architect creates or updates the specification
2. Software Engineer implements the feature
3. Software Engineer creates automated tests
4. Review Agent validates adherence to the spec
5. Corrections are made if necessary
6. The feature is considered complete after Review Agent approval

## Completion Criteria
A feature is considered complete when:
- All acceptance criteria are implemented
- All automated tests pass
- No divergence exists between code and spec
- The Review Agent approves the implementation

## General Rules
- Always read files in /specs before implementing
- Never implement without acceptance criteria
- Code should be simple and readable
- Avoid overengineering

## Required Workflow
1. Read the specs in the /specs directory
2. Read `tasks.md`
3. Implement based on the tasks
4. Create unit tests using mockK
5. Ensure all acceptance criteria pass

## Testing
- Prioritize coverage of acceptance criteria
- Tests should be clear and straightforward

## Constraints
- Do not invent requirements that are not described
- Do not change behavior without updating the spec

## Overview

Tap2Transfer is a Kotlin-only Android application that enables NFC-based fund transfers between users. The architecture follows MVVM with Clean Architecture principles, using Jetpack Compose for the UI, Hilt for dependency injection, Room for local persistence, and KotlinX Serialization for JSON handling. The app is structured as a single `:app` module with internal layer separation through package convention and internal visibility modifiers.

## Build & Development Commands

```bash
# Build
./gradlew assembleDebug          # Debug APK → app/build/outputs/apk/debug/
./gradlew assembleRelease        # Signed release APK (requires signing config)

# Testing
./gradlew test                   # Unit tests (JUnit 4 + MockK + Coroutines Test)
./gradlew connectedAndroidTest   # Instrumented tests (requires emulator/device)
./gradlew :app:testDebugUnitTest --tests "com.felipepalma14.tap2transfer.ClassName.methodName"  # Single test

# Code Quality
./gradlew lint                   # Android Lint
./gradlew lintDebug              # Lint on debug variant
./gradlew detekt                 # Static analysis (if detekt plugin is configured)
./gradlew check                  # Run all checks (lint + detekt + tests)

# Clean
./gradlew clean                  # Clear all build outputs
./gradlew clean assembleDebug    # Clean build
```

**Important**: Always run `./gradlew lint` before committing. CI will fail on lint errors.

## Architecture

### Module Structure

Single `:app` module with internal layer separation via package convention and `internal` visibility:

```
app/src/main/java/com/felipepalma14/tap2transfer/
├── data/           # Repositories (implementations), data sources, DTOs, mappers
│   ├── local/      # Room DAOs, entities, TypeConverters
│   ├── remote/     # API service interfaces, interceptors
│   └── repository/ # Repository implementations
├── domain/         # Use cases, domain models, repository interfaces
│   ├── model/      # Business logic models (sealed classes for transfer status)
│   ├── repository/ # Repository interfaces (abstractions)
│   └── usecase/    # Use cases (one per business action)
├── di/             # Hilt modules (AppModule, DatabaseModule, NetworkModule, RepositoryModule)
└── ui/             # Compose UI layer
    ├── navigation/ # NavHost, Screen sealed class, navigation helpers
    ├── screens/    # Feature screens (home, profile, settings, nfc, transfer, login)
    │   └── <feature>/
    │       ├── <Feature>Screen.kt      # Composable functions
    │       ├── <Feature>ViewModel.kt   # @HiltViewModel
    │       └── <Feature>UiState.kt     # Data classes for UI state
    └── components/ # Reusable composables
```

### Layer Dependencies

Strict unidirectional dependency flow:
```
UI → Domain ← Data
```

- **UI layer** depends on Domain layer only
- **Domain layer** has zero Android/framework dependencies (pure Kotlin)
- **Data layer** implements Domain repository interfaces
- All cross-layer communication uses repository interfaces defined in Domain layer
- `internal` visibility modifier enforces module boundaries

### Key Architectural Patterns

- **MVVM**: ViewModels expose `StateFlow<UiState>` to Compose screens
- **Use Cases**: Single-responsibility classes in Domain layer, invoked by ViewModels
- **Repository Pattern**: Interfaces in Domain, implementations in Data
- **Dependency Injection**: Hilt with `@HiltViewModel`, `@Inject`, `@Module`, `@InstallIn`
- **Unidirectional Data Flow**: UI → ViewModel → UseCase → Repository → DataSource

## Dependencies

### Declared in Version Catalog (`gradle/libs.versions.toml`)

**UI & Compose**:
- Compose BOM 2025.12.01
- Material3, Material Icons Extended
- Activity Compose 1.10.1
- Navigation Compose 2.8.9
- Lifecycle Runtime KTX 2.9.1

**Data & Networking**:
- Room 2.7.2 (with KSP annotation processing)
- Retrofit 2.12.0 + Gson Converter
- OkHttp 4.12.0 + Logging Interceptor
- KotlinX Serialization 1.9.0

**DI**:
- Hilt 2.56.1 + Hilt Navigation Compose 1.2.0
- KSP 2.1.20-1.0.32 (for Hilt and Room annotation processing)

**Testing**:
- JUnit 4.13.2
- MockK 1.13.11 (unit tests), MockK Android 1.13.11 (instrumented tests)
- Coroutines Test 1.8.1
- Turbine 1.2.0 (Flow testing)
- Espresso Core 3.7.0

**Android**:
- Core KTX 1.19.0
- AppCompat 1.6.1
- Material 1.10.0

### Build Configuration

- **compileSdk**: 36 (with `minorApiLevel = 1`)
- **minSdk**: 29 (Android 10)
- **targetSdk**: 36
- **Java**: Source/target compatibility 11
- **Kotlin**: 2.1.20 with Compose compiler plugin
- **JVM Toolchain**: 21
- **Gradle**: 9.4.1 with configuration cache enabled

## Development Patterns
- All composable must be internal and follow the `<Feature>Content` naming convention for reusability
- All composable screens must be stateless; state is hoisted to ViewModel
- All composable must to have @preview annotation for design-time preview
- At least 80% of code coverage for unit tests; aim for 100% on critical business logic

### Creating a New Feature

1. **Domain layer** (pure Kotlin, no Android imports):
   - Create model in `domain/model/` (data class or sealed class)
   - Define repository interface in `domain/repository/`
   - Create use case in `domain/usecase/` with `@Inject constructor`

2. **Data layer**:
   - Implement repository in `data/repository/` with `@Inject constructor`
   - Add Room entities/DAOs in `data/local/` if persistence needed
   - Add API interfaces in `data/remote/` if network calls needed
   - Create Hilt module in `di/` to bind repository interface to implementation

3. **UI layer**:
   - Create screen package in `ui/screens/<feature>/`
   - Implement `@HiltViewModel` ViewModel with `@Inject constructor`
   - Define UiState data class for screen state
   - Create Composable screen function
   - Add navigation route in `ui/navigation/`

4. **Testing**:
   - Write unit tests for use cases and ViewModels
   - Mock repositories with MockK
   - Test Flow emissions with Turbine

### Naming Conventions

- **Files**: PascalCase matching class name (e.g., `TransferUseCase.kt`)
- **Packages**: lowercase, feature-based (e.g., `ui.screens.login`)
- **ViewModels**: `<Feature>ViewModel` (e.g., `TransferViewModel`)
- **Screens**: `<Feature>Screen` composable function
- **Content**: `<Feature>Content` composable function
- **ContentPreview**: `<Feature>ContentPreview` composable function
- **Use Cases**: `<Action>UseCase` (e.g., `ProcessNfcTransferUseCase`)
- **Repositories**: `<Feature>Repository` interface, `<Feature>RepositoryImpl` implementation
- **UiState**: `<Feature>UiState` data class

### Hilt DI Patterns

```kotlin
// ViewModel
@HiltViewModel
class MyViewModel @Inject constructor(
    private val myUseCase: MyUseCase
) : ViewModel() { ... }

// Use Case
class MyUseCase @Inject constructor(
    private val repository: MyRepository
) {
    suspend operator fun invoke(params: Params): Result<T> { ... }
}

// Repository Interface (Domain layer)
interface MyRepository {
    suspend fun getData(): Flow<List<Item>>
}

// Repository Implementation (Data layer)
class MyRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val dao: MyDao
) : MyRepository { ... }

// Hilt Module
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindMyRepository(impl: MyRepositoryImpl): MyRepository
}
```

### Compose Patterns

```kotlin
@Composable
fun MyScreen(
    viewModel: MyViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
   
   MyContent(
       uiState = uiState,
       onAction = { viewModel.handleAction(it) },
       onNavigateBack = onNavigateBack
   )
}
```

```kotlin
@Composable
fun MyContent(
    uiState: MyUiState,
    onAction: (Action) -> Unit,
    onNavigateBack: () -> Unit
) {

    when (uiState) {
        is MyUiState.Loading -> LoadingIndicator()
        is MyUiState.Success -> SuccessContent((uiState as MyUiState.Success).data)
        is MyUiState.Error -> ErrorMessage((uiState as MyUiState.Error).message)
    }
}
```

### Coroutine Usage

- Use `viewModelScope` in ViewModels for UI-related coroutines
- Use `Dispatchers.IO` for network/database operations in repositories
- Use `Dispatchers.Default` for CPU-intensive operations in use cases
- All suspend functions should propagate exceptions (don't catch in use cases)
- Use `Flow` for reactive data streams, `suspend` for one-shot operations

## Testing

### Running Tests

```bash
./gradlew test                                          # All unit tests
./gradlew :app:testDebugUnitTest                       # Debug variant unit tests
./gradlew :app:testDebugUnitTest --tests "*.MyTestClass"  # Single class
./gradlew :app:testDebugUnitTest --tests "*.MyTestClass.methodName"  # Single method
./gradlew connectedAndroidTest                         # Instrumented tests
```

### Test Structure

- **Unit tests**: `app/src/test/java/com/felipepalma14/tap2transfer/`
- **Instrumented tests**: `app/src/androidTest/java/com/felipepalma14/tap2transfer/`
- Mirror main source package structure in test directories

### Test Patterns

```kotlin
// ViewModel test with MockK and Turbine
@Test
fun `when load data succeeds, emit success state`() = runTest {
    val repository = mockk<MyRepository>()
    val useCase = MyUseCase(repository)
    val viewModel = MyViewModel(useCase)
    
    coEvery { repository.getData() } returns flowOf(listOf(item))
    
    viewModel.uiState.test {
        assertThat(awaitItem()).isInstanceOf(MyUiState.Loading::class.java)
        assertThat(awaitItem()).isInstanceOf(MyUiState.Success::class.java)
    }
}

// Use case test
@Test
fun `invoke calls repository and returns success`() = runTest {
    val repository = mockk<MyRepository>()
    val useCase = MyUseCase(repository)
    
    coEvery { repository.getData() } returns flowOf(listOf(item))
    
    val result = useCase(params)
    assertThat(result.isSuccess).isTrue()
}
```

### Test Dependencies

- **JUnit 4**: Test runner and assertions
- **MockK**: Mocking framework for Kotlin (use `mockk()`, `coEvery`, `verify`)
- **Coroutines Test**: `runTest`, `TestDispatcher`, `UnconfinedTestDispatcher`
- **Turbine**: Test `Flow` emissions with `flow.test { }`
- **Truth** (optional): Google's assertion library for readable tests

## CI/CD

### GitHub Actions Workflow

- **Triggers**: Push to `main`, pull requests to `main`
- **Steps**: Checkout → Set up JDK 21 → Gradle cache → Lint → Unit tests → Build debug APK → Instrumented tests (Firebase Test Lab)
- **Artifacts**: APKs, lint reports, test results uploaded as artifacts
- **Firebase Test Lab**: Uses `antonpichta/firebase-testlab-github-action@v1.2.0`
  - Requires `GOOGLE_APPLICATION_CREDENTIALS` secret (base64 encoded service account)
  - Requires `PROJECT_ID` secret (GCP project ID)

### Pre-commit Checklist

Before committing, ensure:
1. `./gradlew lint` passes (no errors)
2. `./gradlew test` passes
3. `./gradlew assembleDebug` succeeds
4. No debug/TODO comments left in code
5. All new code has corresponding unit tests

## Common Pitfalls

1. **Adding dependencies without updating version catalog**: Always add to `gradle/libs.versions.toml` first, then reference with `libs.<alias>`
2. **Forgetting KSP for annotation processors**: Room and Hilt require KSP. Apply `com.google.devtools.ksp` plugin and use `ksp(libs.hilt.compiler)` instead of `annotationProcessor`
3. **Mixing Compose and XML layouts**: This project is Compose-only. Don't add XML layouts or `setContentView()`
4. **Using `findViewById`**: Use Compose's `hiltViewModel()` and state hoisting instead
5. **Adding ProGuard rules**: Release builds have minification disabled (`enable = false`). Don't add ProGuard/R8 rules unless minification is enabled
6. **Creating new modules**: This is a single-module app. Use package convention and `internal` visibility for layer separation instead of Gradle modules
7. **Using `GlobalScope`**: Always use structured concurrency (`viewModelScope`, `lifecycleScope`, or injected `CoroutineScope`)
8. **Ignoring lint errors**: CI will fail. Fix lint errors before pushing

## Version Upgrades

When upgrading dependencies:
1. Update version in `gradle/libs.versions.toml`
2. Run `./gradlew assembleDebug` to verify compilation
3. Run `./gradlew test` to verify tests pass
4. Run `./gradlew lint` to check for deprecated API usage
5. Check release notes for breaking changes (especially Compose, Room, Hilt)
6. For major version bumps, update all related artifacts (e.g., Compose BOM + compiler + runtime)

## Debugging

### Common Issues

- **Build fails with "Could not resolve"**: Run `./gradlew --refresh-dependencies` to clear Gradle cache
- **Lint errors block build**: Run `./gradlew lintDebug --continue` to see all errors at once
- **Tests fail with "No such method"**: Check for dependency version conflicts in `./gradlew :app:dependencies`
- **Hilt compilation errors**: Ensure KSP is applied and `@HiltViewModel` is on ViewModel class
- **Room compilation errors**: Check DAO annotations and entity schemas match database version
- **Compose compiler errors**: Ensure `kotlin-compose` plugin is applied and Compose BOM version matches

### Useful Gradle Tasks

```bash
./gradlew :app:dependencies                  # Show dependency tree
./gradlew :app:compileDebugKotlin            # Compile Kotlin only
./gradlew :app:lintDebug                     # Run lint on debug variant
./gradlew :app:testDebugUnitTest             # Run unit tests for debug
./gradlew tasks --group verification          # List all verification tasks
```

## Notes

- The app uses Material 3 design system with dark/light theme support
- Navigation is handled via Compose Navigation with type-safe routes
- Room database is used for offline data persistence
- Retrofit + OkHttp for REST API calls with logging interceptor
- Hilt for dependency injection across all layers
- KotlinX Serialization for JSON parsing (preferred over Gson for new code)
- Release builds have code minification disabled for faster builds during development
- ProGuard/R8 rules are not configured; add if minification is enabled in the future

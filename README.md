# Tiffin

A single-module Android app for browsing fictional Indian home kitchens and trying a simulated Tiffin Plus subscription.

## Implemented scope

- Kotlin Android app with one `:app` module.
- Jetpack Compose and Material 3 UI.
- Navigation Compose for list, detail and paywall routes.
- Minimum SDK 24.
- Local `assets/kitchens.json` containing 12 fictional kitchens.
- Kitchen list with stable item keys and Loading, Success, Empty and Error/Retry UI states.
- Kitchen detail screen with kitchen information and a seven-day weekly menu.
- DataStore Preferences persistence for paid state, purchase timestamp and cold-launch count.
- Simulated ₹1 trial purchase. The UI displays ₹1 charged today and ₹249/month starting 24 hours later at a dynamically calculated named date and time.
- Logcat analytics with exactly four event names: `kitchen_list_viewed`, `kitchen_detail_viewed`, `paywall_viewed`, and `trial_purchased`.

## Architecture

The app follows a small MVVM structure:

- `data/model`: Kotlin kitchen and weekly-menu models.
- `data/repository`: local JSON loading and parsing. File I/O and parsing run on `Dispatchers.IO`.
- `data/preferences`: DataStore-backed subscription repository.
- `ui/viewmodel`: StateFlow UI state and lifecycle-aware subscription coordination.
- `ui/screens`: Compose list, detail and paywall screens.
- `ui/navigation`: navigation routes; only the kitchen ID is passed to the detail route.
- `analytics`: one `Analytics` interface and its Logcat implementation.

Subscription state is written before the purchase flow navigates away. A paid user cannot purchase again and does not see the paywall again. Cold-launch counting is guarded so rotation does not increment it.

## Build instructions

Run these commands from the project root in PowerShell:

```powershell
.\gradlew.bat clean
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebug
```

Debug APK:

`app/build/outputs/apk/debug/app-debug.apk`

## Task 2: AI-generated code correction

The corrected design keeps loading and parsing out of the composable:

```kotlin
@Composable
fun KitchenList(vm: KitchensViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    when (val result = state) {
        KitchensUiState.Loading -> CircularProgressIndicator()
        KitchensUiState.Empty -> Text("No kitchens available")
        is KitchensUiState.Error -> {
            Column {
                Text("Unable to load kitchens")
                Button(onClick = vm::loadKitchens) { Text("Retry") }
            }
        }
        is KitchensUiState.Success -> {
            LazyColumn {
                items(result.kitchens, key = { it.id }) { kitchen ->
                    KitchenRow(kitchen)
                }
            }
        }
    }
}
```

In this project, `KitchensViewModel` starts the load, `KitchenRepository` performs asset I/O inside `withContext(Dispatchers.IO)`, and `KitchenListScreen` only renders the StateFlow. No API secret is stored in the app; production secrets must remain on a secured backend.

## Task 3: Release notes

This release contains the local kitchen catalogue, Compose list/detail navigation, a simulated DataStore-backed paywall and four Logcat analytics events. The connected emulator used for this audit is Android API 34. The following were manually exercised: kitchen list loading, detail navigation, weekly menu rendering, Subscribe-to-paywall flow, simulated purchase, dynamic billing text, paid-state persistence after force-stop/reopen, and rotation recovery.

Android API 24 was not connected for this audit. Empty JSON, malformed JSON and Retry were implemented in code but were not re-run against the final APK during this audit; they remain pre-submission checks.

The most likely production issue is incorrect subscription persistence, such as a paid user seeing the paywall after process death, force-stop or an app update. Crash reporting should monitor startup, JSON loading, navigation and paywall failures. Subscription monitoring should track persistence read/write failures and unexpected paid-state transitions without recording sensitive payment data.

If a staged rollout shows crashes or subscription-state anomalies, halt the rollout and release the last known-good build with a higher version code. Do not reuse the failed version code.

Next planned features are secure backend billing, delivery slot booking and kitchen search/filtering. They are not implemented in this release.

## Task 4: AI usage report

This section must be completed with the candidate's confirmed personal details before submission. No unverified percentage or personal contribution is stated here.

### AI tools used

Verified for this workspace: Codex operating through Android Studio MCP tools for file discovery, file reading/editing, Gradle commands, emulator UI inspection/input and Logcat inspection.

### AI contribution

Candidate confirmation required: **[enter an honest approximate percentage]**. Do not use 100% unless that is accurate for the complete development history.

### Best prompt

Candidate confirmation required: **[paste the exact prompt you consider best]**. A candidate prompt from the conversation is the subscription requirement beginning: “Implement a subscription paywall using DataStore Preferences…”

### Actual AI mistake

Candidate confirmation required: **[describe only a bug you personally observed during development]**.

### How it was fixed

Candidate confirmation required: **[describe the test evidence and correction for that real bug]**.

### Manual contribution

Candidate confirmation required: **[list the code, decisions, testing, debugging and documentation you personally completed]**.

## Verification record

- `clean`: PASS
- `testDebugUnitTest`: PASS; 1 available unit test completed
- `lintDebug`: PASS
- `assembleDebug`: PASS
- Final debug APK is generated by the build command above.
- API 24 and final empty/invalid/retry device checks remain unverified in this workspace audit.

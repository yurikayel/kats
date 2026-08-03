# Kats

Cat GIF Explorer — one repo, three platforms. Merged from the legacy [`katz`](https://github.com/yurikayel/katz) (Android/Compose) and [`cats`](https://github.com/yurikayel/cats) (web/Cataas) demos into a single Kotlin Multiplatform app.

Browse animated cats from [Cat as a Service](https://cataas.com): pick a tag, add a caption, hit **Surprise me**, or reset for a fresh random GIF. Same UX on **Android**, **Desktop**, and **Web (Wasm)**.

## Stack

| Layer | Choice |
|-------|--------|
| UI | Compose Multiplatform + Material 3 |
| DI | [kotlin-inject](https://github.com/evant/kotlin-inject) (compile-time, all targets) |
| Network | Ktor Client + kotlinx.serialization |
| Images | Coil 3 |
| Architecture | Clean layers: data → domain → presentation → UI |

## Project structure

```
kats/
  shared/       # commonMain UI, ViewModel, Cataas API, DI graph
  androidApp/   # Android launcher
  desktopApp/   # JVM desktop launcher
  webApp/       # Wasm browser launcher
```

## Requirements

- **JDK 17+** to run Gradle (bytecode targets JVM 11)
- Android SDK (for `androidApp` only)
- `local.properties` with `sdk.dir=...` (not committed)

## Run

```bash
# Windows
.\gradlew.bat :androidApp:installDebug
.\gradlew.bat :desktopApp:run
.\gradlew.bat :webApp:wasmJsBrowserDevelopmentRun

# macOS / Linux
./gradlew :androidApp:installDebug
./gradlew :desktopApp:run
./gradlew :webApp:wasmJsBrowserDevelopmentRun
```

Cat images from [cataas.com](https://cataas.com) — third-party API, subject to their terms.

## Tests

```bash
.\gradlew.bat :shared:allTests
```

Runs JVM desktop unit tests (`commonTest`). Android/Wasm targets are compiled in CI but not unit-tested yet.

## Legacy repos

This project replaces the public `katz` and `cats` repositories. Those repos are kept private as archives.

## License

GPL-3.0 (inherited from the original Katz Android demo).

# Stock Price Tracker

Real-time stock price tracker built with Jetpack Compose, Navigation Compose, Kotlin Flow, WebSocket echo updates, and Hilt.

## Features

- Live feed for 25 stock symbols
- WebSocket echo integration using `wss://ws.postman-echo.com/raw`
- Per-symbol updates every 2 seconds
- Feed sorted by highest current price
- Start and stop feed control
- Connection status indicator
- Detail screen for the selected symbol
- Type-safe, data-based navigation between feed and detail screens
- Shared data stream so feed and detail observe the same market updates without duplicate connections

## Bonus Items Implemented

- Price text flashes green for 1 second on increase and red for 1 second on decrease
- Light and dark themes
- Deep link support for `stocks://symbol/{symbol}`
- Compose UI tests
- JVM unit tests for data, domain, and presentation layers

## Tech Stack

- Kotlin
- Jetpack Compose
- Navigation Compose
- Kotlin Flow and StateFlow
- Hilt
- OkHttp WebSocket
- Kotlin Serialization
- JUnit4
- Turbine

## Architecture

The app follows a layered structure inside the `app` module:

- `data`
  - websocket data source
  - repository implementation
- `domain`
  - models
  - repository contracts
  - use cases
- `presentation`
  - MVI state, intents, and events
  - screen ViewModels
  - Compose UI

Shared support modules:

- `core:common`
- `core:network`
- `core:testing`

## How It Works

1. The app opens a WebSocket connection to the Postman echo server.
2. Every 2 seconds, each stock symbol gets a generated price update.
3. Each symbol update is sent through the socket individually.
4. The echoed socket response is parsed and pushed into the shared repository flow.
5. Feed and detail screens both observe the same stream.

## Build

```bash
./gradlew :app:assembleDevDebug
```

## Run Tests

Unit tests:

```bash
./gradlew :app:testDevDebugUnitTest
```

UI test compilation:

```bash
./gradlew :app:compileDevDebugAndroidTestKotlin
```

## Product Flavors

The app includes three flavors:

- `dev`
- `qa`
- `prod`

Each flavor exposes:

- `WS_BASE_URL`

## Deep Link

The details screen supports:

```text
stocks://symbol/{symbol}
```

Example:

```text
stocks://symbol/AAPL
```

If `adb` is available:

```bash
~/Library/Android/sdk/platform-tools/adb shell am start -a android.intent.action.VIEW -d "stocks://symbol/AAPL"
```

## Notes

- The app uses `SavedStateHandle` for the selected symbol in the detail ViewModel.
- Navigation is implemented with typed destinations instead of raw string routes.
- The app theme follows the system dark/light setting.

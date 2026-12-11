# Android Challenge

Fork this repo and work on your own github.

## Tech used
- **Language / UI:** Java 17, XML layouts, Material 3, AppCompat, ConstraintLayout
- **Networking:** gRPC (lite, OkHttp transport) with Protocol Buffers, compiled by the protobuf Gradle plugin
- **Jetpack:** Lifecycle ViewModel and LiveData
- **Build:** Gradle 8.14.5, Android Gradle Plugin 8.12.3, Kotlin plugin 2.2.0
- **SDK:** compileSdk 36, targetSdk 35, minSdk 33
- **Test:** JUnit 4, AndroidX Test, gRPC in-process transport
- **Server (provided):** Java gRPC server in `server/`

## Task
The app should call the `Greeter.SayHello` gRPC service (`app/src/main/proto/hello.proto`) and show the
greeting it returns on screen.

## Expectations
- Use MVVM and modern Android best practices.
- Handle the cases a real user would hit.
- Write the tests you think are necessary.

## Cases handled

| Situation | What the user sees |
|---|---|
| Name is empty or only spaces | "Please write something first." — no request is sent |
| Name has extra spaces | Spaces are trimmed before sending (`"  Biru  "` → "Hello, Biru!") |
| Very long name | Input is limited to 50 characters; the greeting wraps and stays centered |
| No internet connection (e.g. airplane mode) | "No internet connection. Please connect and try again." — no request is sent |
| Server is not running or unreachable | "Can't reach the server. Check your connection and try again." |
| Server does not answer | Gives up after 5 seconds: "The server took too long to respond. Please try again." |
| Any other server error | "Something went wrong. Please try again." |
| Retrying after an error | Tapping the button again sends a fresh request |
| Tapping the button repeatedly | Only one request is sent; the button is disabled and a spinner shows while loading |
| Rotating the screen during or after a request | The result is kept — the state lives in the ViewModel, not the Activity |
| Keyboard opens / system bars | Content is padded so the keyboard and system bars never cover the button |
| Network work | Runs on a background thread, so the screen never freezes |
| Leaving the screen | The gRPC channel is shut down in `onCleared()` |

## Run
1. Use JDK 17-21 for Gradle (Gradle 8.14.5 does not support JDK 25+).
2. Start the server: `./gradlew :server:run` (plaintext, port 50051).
3. Run the `app` on an emulator. It reaches the host at `10.0.2.2:50051`.

## Live session: getting the server update
If you forked this repo before the live session, your fork won't have the newer branch. Pull it from the original repo:

```
git remote add upstream https://github.com/Mereb-Tech/android_challenge.git
git fetch upstream live-message-id
git checkout -b live-message-id upstream/live-message-id
```

To apply only the server change on top of your own work, cherry-pick it instead:

```
git cherry-pick baab716
```

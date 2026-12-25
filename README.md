# Sudoku

A native Android Sudoku game in Kotlin and Jetpack Compose. Offline, no ads, no permissions.

## Build

Needs JDK 21 and the Android SDK (platform 37.2). Android Studio sets both up.

```
./gradlew :app:testDebugUnitTest   # tests; screenshots go to app/build/screenshots
./gradlew :app:installDebug        # run on a connected phone
./gradlew :app:bundleRelease       # Play Store bundle
```

## Publish

1. Choose the final `applicationId` in `app/build.gradle.kts`. It can never change after the first upload.
2. Create an upload key and back it up:
   `keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000`
3. Create `keystore.properties` in the project root (git ignores it and the key):
   ```
   storeFile=upload.jks
   storePassword=...
   keyAlias=upload
   keyPassword=...
   ```
4. Run `./gradlew :app:bundleRelease` and upload `app/build/outputs/bundle/release/app-release.aab`.
5. Add your contact email to `store/privacy-policy.md`, host it at a public URL, and use `store/` for the listing.

Raise `versionCode` for every later upload.

## Layout

- `engine`: solver and puzzle generator, plain Kotlin
- `game`: rules, save format, storage
- `ui`: Compose screens

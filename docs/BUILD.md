# Build and release
## Android
JDK 17, Android SDK 35, Gradle 8.11.1:

    gradle test :app:lintDebug :app:assembleDebug

## Website
    cd website && npm install && npm run build

On Vercel, set the root directory to `website`.

## Release
1. Raise `versionCode` and `versionName`.
2. Make sure both CI workflows pass and test the APK on a real device.
3. Build with `gradle :app:assembleRelease`, then sign with `apksigner` using a key kept outside the repository.
4. Verify with `apksigner verify`, and publish the APK with its SHA-256 on GitHub Releases.

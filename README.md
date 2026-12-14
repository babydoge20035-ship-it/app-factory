# App factory

A ready-to-build Android app skeleton in Kotlin, plus a GitHub Actions
pipeline that turns it into an installable APK on every push.

The app you see now (a tasbih counter) is a placeholder. Replacing one file
gives you a different app.

## Build an app from a description

1. Write the app's UI and logic in
   `app/src/main/java/com/mohamed/appfactory/MainActivity.kt`.
   Keep the `package` line and the class name `MainActivity`.
2. Texts and the app name: `app/src/main/res/values/strings.xml`.
   Colours: `app/src/main/res/values/colors.xml`.
   Icon: `app/src/main/res/mipmap-*/ic_launcher*.png`.
   Version and package id: `app/build.gradle.kts`.
3. Commit and push to `main`. Actions builds `app-release.apk`, uploads it as
   a workflow artifact, and publishes it as a release asset you can download
   straight from the phone.

Nothing else needs editing. Gradle, the manifest, the theme and the icon
skeleton are already in place.

## Build on demand

Actions -> "Build APK" -> Run workflow. The APK appears on the run page under
Artifacts and on the Releases page.

## Facts about the build

- Signed with the keystore committed at `signing/sideload.jks`, so every build
  carries the same certificate and each new version installs straight over the
  previous one. It is a sideload key, not a Google Play upload key.
  Passwords default to `appfactory-sideload` and can be overridden with the
  APPFACTORY_STORE_PASSWORD / APPFACTORY_KEY_ALIAS / APPFACTORY_KEY_PASSWORD
  environment variables.
- `minSdk 23`, `targetSdk 35`, Kotlin 2.0.21, Android Gradle Plugin 8.7.3,
  Gradle 8.9, Java 17.
- Free: public repository, standard GitHub-hosted runners.

## Layout

```
app/src/main/java/com/mohamed/appfactory/MainActivity.kt   the app
app/src/main/res/values/strings.xml                        all on-screen text
app/src/main/res/values/colors.xml                         brand colours
app/src/main/res/mipmap-*/                                 launcher icon
app/src/main/AndroidManifest.xml                           entry point
app/build.gradle.kts                                       version, package id, dependencies
.github/workflows/build-apk.yml                            the build pipeline
```

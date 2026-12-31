# Android Kit

Code shared by the [EternalBuilds](https://github.com/EternalBuilds) Android apps, so they look and
behave the same:

- **Settings look:** a tinted page with rows grouped in rounded cards under coloured headers
  (`SettingsPage`, `SectionHeader`, `SectionCard`, `RowDivider`, `Chevron`, `transparentListItem`).
- **Explanations and errors:** `InfoButton` and `InfoTitle` (a rich tooltip), `Footer`, `Banner`,
  and `ErrorText` / `ErrorLines`.
- **About:** `AboutSection` (version, source code, licenses) and `LicensesPage`, the same in every
  app.
- **Inputs:** `CountField`, a number you can type or step with − and +.
- **Lists:** `FastScroller`, a draggable scroller with a label, for long lazy lists.
- **Automatic backups:** schedules (`Schedule`, `nextRun`) and reading and writing backup files in
  a folder chosen with Android's folder picker.

## Using it in an app

Add the repo as a git submodule at `kit/`, and include it as a Gradle project:

```sh
git submodule add https://github.com/EternalBuilds/Android-Kit kit
```

```kotlin
// settings.gradle.kts
include(":kit")

// app/build.gradle.kts
dependencies { implementation(project(":kit")) }
```

The kit takes its plugin and library versions from the app, so the app's build must have:

- the Android Gradle plugin and the Kotlin Compose plugin in its root `build.gradle.kts`
  (`apply false` is enough), and the AboutLibraries plugin applied in the app, which makes the
  `R.raw.aboutlibraries` file `LicensesPage` reads;
- these entries in `gradle/libs.versions.toml`: `androidx-compose-bom`, `androidx-compose-ui`,
  `androidx-compose-material3`, `androidx-compose-material-icons-extended`, `androidx-core-ktx`
  and `aboutlibraries-compose-m3`.

CI and release builds need the submodule too: use `actions/checkout` with `submodules: true`.

## Changing it

Change the kit here, then move each app's `kit` submodule to the new commit and build the app.
The kit has no app names in it; anything app-specific, such as text, is passed in.

## License

Apache License 2.0. See [LICENSE](LICENSE).

# Versioning

This app uses [Semantic Versioning](https://semver.org): **MAJOR.MINOR.PATCH**,
baselined at **1.0.0** with the initial release.

The version is a single source of truth: `appVersionName` in
[`app/build.gradle.kts`](app/build.gradle.kts). `versionCode` is derived from it
(`MAJOR*10000 + MINOR*100 + PATCH`), and the built APK is named
`CreditDebitTracker-<version>-<buildType>.apk`
(e.g. `CreditDebitTracker-1.5.3-release.apk`).

## When to bump

Bump `appVersionName` on every change merged to `main`, by the highest-impact
change in the PR:

| Change | Bump | Example |
| -------- | ------ | --------- |
| Breaking change — removed/renamed user-facing behaviour, data-format break, raised `minSdk` | **MAJOR** | `feat!:` / a commit with `BREAKING CHANGE:` |
| New backward-compatible feature | **MINOR** | new screen, backup/restore, add-from-contact |
| Bug fix, build/CI/config fix, refactor, docs | **PATCH** | `fix(sonar): …`, `fix(build): …` |

### Dependabot updates

Classify by what the dependency change affects, not merely by its own version jump:

- **Build-tooling / test-only bump** (AGP, Gradle wrapper, Kotlin, KSP, lint,
  CI actions) — no change to what ships on-device → **PATCH**.
- **Security fix** (any Dependabot security alert) → at least **PATCH**.
- **Shipped-runtime library bump that adds app capability** (a minor/feature
  bump of a dependency whose code runs in the APK) → **MINOR**.
- **Shipped-runtime library major bump that changes/removes behaviour the app
  relies on** → **MAJOR**.

Rule of thumb: if it only affects how the app is *built or tested*, it's a
PATCH; if it changes what the app *does on a user's device*, treat it like a
feature (MINOR) or a breaking change (MAJOR).

## How the current version was derived

Starting from `1.0.0` (the initial release, PR #1), each subsequent PR merged to
`main`:

| PR | Change | Type | Version |
| ---- | -------- | ------ | --------- |
| #1 | Initial Credit · Debit Tracker | baseline | **1.0.0** |
| #2 | Light / dark / system appearance mode | feat → MINOR | 1.1.0 |
| #3 | Bump Kotlin 2.2.21 → 2.4.21 | dep (build tool) → PATCH | 1.1.1 |
| #4 | Bump KSP 2.2.21-2.0.5 → 2.3.12 | dep (build tool) → PATCH | 1.1.2 |
| #9 | AGP 9.4.1 / Gradle 9.6 / compileSdk 37 + AndroidX | feat → MINOR | 1.2.0 |
| #10 | Add person from a contact (picker) | feat → MINOR | 1.3.0 |
| #11 | Bump gradle-wrapper 9.6.0 → 9.8.2 | dep (build tool) → PATCH | 1.3.1 |
| #12 | Confirmed delete button for entries | feat → MINOR | 1.4.0 |
| #13 | Backup & restore (JSON file + Drive) | feat → MINOR | 1.5.0 |
| #14 | Resolve SonarCloud main issues | fix → PATCH | 1.5.1 |
| #15 | Clear Dependabot build-classpath alerts | fix (security) → PATCH | 1.5.2 |
| #16 | Sync JVM bytecode target 17 → 21 | fix → PATCH | 1.5.3 |
| … | PRs #17–#29 (features + dependency maintenance) | mixed | 1.6.4 |
| #31 | Bump kotlinx-serialization-json 1.12.0 → 1.13.0 (runtime lib, routine maintenance) | dep → PATCH | 1.6.5 |
| #32 | Bump bcpkix-jdk18on 1.86 → 1.87 (build-classpath pin) | dep (build) → PATCH | 1.6.6 |
| #33 | Bump bcprov-jdk18on 1.86 → 1.87 (build-classpath pin) | dep (build) → PATCH | 1.6.7 |
| #34 | Bump bcutil-jdk18on 1.86 → 1.87 (build-classpath pin; BC family now all 1.87) | dep (build) → PATCH | 1.6.8 |
| #35 | Bump com.google.devtools.ksp 2.3.13 → 2.3.14 (build tool) | dep (build) → PATCH | 1.6.9 |
| #36 | Bump org.sonarqube 7.5.0.8588 → 7.6.0.18749 (build plugin) | dep (build) → PATCH | 1.6.10 |
| #37 | Bump commons-lang3 3.21.0 → 3.22.0 (build-classpath pin) | dep (build) → PATCH | 1.6.11 |
| #38 | Bump gradle-wrapper 9.8.2 → 9.9.2 | dep (build) → PATCH | 1.6.12 |
| #39 | Bump com.android.application (AGP) 9.5.1 → 9.5.3 | dep (build) → PATCH | 1.6.13 |
| #41 | Bump gradle-wrapper 9.9.2 → 9.9.3 | dep (build) → PATCH | 1.6.14 |
| #42 | Delete settled accounts with confirmation | feat → MINOR | 1.7.0 |
| #43 | Track entries by currency and show currency-specific summaries | feat → MINOR | 1.8.0 |
| #44 | Finalize version history after the currency feature | docs → PATCH | 1.8.1 |
| #46 | Bump Gradle wrapper 9.9.3 → 9.9.4 | dep (build) → PATCH | 1.8.2 |
| #47 | Bump KSP 2.3.14 → 2.3.15 | dep (build) → PATCH | 1.8.3 |
| #45 | Bump Kotlin 2.4.21 → 2.5.0 (with KSP 2.3.15) | dep (build) → PATCH | 1.8.4 |
| #48 | Bump Compose BOM 2026.09.00 → 2026.12.00 and compile against API 37.1 | dep (runtime maintenance) → PATCH | 1.8.5 |
| #50 | Bump AndroidX core-ktx 1.19.1 → 1.20.0 (runtime maintenance) | dep → PATCH | 1.8.6 |
| #49 | Bump KSP 2.3.15 → 2.3.16 (build tool) | dep (build) → PATCH | 1.8.7 |

**Version after PR #49: `1.8.7`** (`versionCode 10807`).

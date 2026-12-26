# Aside: complete build specification

You are the engineer who will build this app from an empty folder to a published GitHub release. Every product, design and engineering decision has already been made and is written here. Your job is to build exactly this, check it, and ship it.

Written December 25, 2026.

---

## 0. Read this before you do anything

### 0.1 What you are building

**Aside** is an Android app that looks and behaves like Google Messages, except that nobody else is on the other end. The user texts themselves. Where a messaging app asks for a phone number, Aside asks for a topic. Each topic is a thread. The user fires off short, casual texts into it, leaves, comes back days later, reads the last text or two, and keeps going. Finished threads get swiped away into an archive.

It runs on one phone: a **Samsung Galaxy S23** (360 × 780 dp, 120 Hz, One UI, Android 13 to 17). No tablet, foldable, landscape or web support.

### 0.2 The one thing that matters most

**It must feel like Google Messages.** The user supplied a screenshot of Google Messages and asked for that look and that level of polish. The main list's sizes were measured from that screenshot, then checked by rebuilding the list and comparing positions. Text, avatars and button landed within about 2 pixels. The other screens were not in the screenshot, so they extend the same measurements and style. The numbers are not suggestions. If something looks slightly plain to you, that is correct: the polish *is* the restraint. Even row heights, regular-weight names, small gray times, one quiet gray band at the top.

If the user attached `aside-preview.png`, it shows nine of these screens as designed. Where the picture and the text differ, the text wins.

Do not use Google's logo, the name "Google Messages", or its app icon anywhere. Aside has its own name, mark and icon, given below.

### 0.3 Rules for working

1. **This document wins.** If your habits, a template, or a library default disagree with it, follow the document.
2. **Do not add features, screens, settings, animations, colors or copy** that are not listed. Section 2.2 lists tempting things you must not build.
3. **Do not ask the user design questions.** Everything is decided. If you find a true gap, choose what Google Messages does, write the choice in `NOTES.md`, and continue.
4. **Work in the order of section 15.** Do not start a phase until the previous phase's gate passes.
5. **Blocks marked VERBATIM must be copied exactly.** Each says how far it was tested. If one fails to compile because a library moved on, make the smallest change that compiles and record it in `NOTES.md`. Do not redesign it.
6. **Never leave a stub.** No `TODO`, no empty click handler, no "coming soon", no fake data in the shipped app.
7. **Never claim something works unless you ran it.** "It compiles" and "it works" are different statements.
8. **Keep `NOTES.md` in the repo root** from the first minute: current phase, what passed, decisions, open problems. If your context is cut off, that file is how you resume.
9. **When stuck on the same error three times, stop repeating.** Read the actual library source or its release notes, then try a different approach.

### 0.4 Vocabulary

Use these words in the interface and in code. Do not invent synonyms.

| Word | Meaning |
|---|---|
| thread | One topic and all its texts |
| text | One message the user sent to themselves |
| topic | The thread's name. May be blank |
| draft | Text typed but not sent |
| archived | Out of the main list, still readable and searchable |

Never write "note", "chat", "conversation", "message" or "thought" in the interface. The single exception is the composer hint, which is `Text message`.

---

## 1. How it should feel

- **Instant.** From tapping the icon to typing in an existing thread is two taps. No splash logic, no onboarding, no sign-in, no permission prompts.
- **Nothing is ever lost.** Half-typed text survives leaving the screen, a phone call, and the app being killed. Archive and delete-one-text can be undone.
- **Private.** The app does not request internet permission. That is a promise to the user, and the manifest proves it.
- **Quiet.** Color appears only on avatars, bubbles, the send button and the text cursor. Everything else is gray, black or white.

---

## 2. Scope

### 2.1 Build this

1. Main list of threads, newest activity first
2. New thread: a "To" field for the topic and a composer, on one screen
3. Thread: bubbles, timestamps, composer, drafts
4. Swipe left to archive, with undo. An Archived screen where swiping left brings a thread back
5. Search across topics and texts, including archived threads
6. Copy, edit and delete a single text. Rename, archive, share and delete a thread
7. Settings: enter key behavior, phone colors, save a backup file, restore from one
8. Light and dark themes that follow the phone
9. A launcher shortcut (long-press the icon) for "New thread"
10. A public GitHub repo that builds, signs and publishes an APK release on every push to `main`

### 2.2 Do not build this

Pinning, folders, tags, reminders, notifications, widgets, app lock, cloud sync, accounts, AI features, voice input, images, attachments, reactions, multi-select, read receipts, "typing" indicators, fake replies, statistics, onboarding, ads, analytics, crash reporting, in-app update checks, tablet layouts, localization, a theme picker, or a color picker.

Do not show controls that do nothing. Google Messages has plus, emoji, gallery and microphone buttons in its composer. Aside has none of them, because Aside only sends text. The keyboard already has emoji.

---

## 3. Stack, versions, project setup

### 3.1 Choices, with reasons

| Area | Use | Why |
|---|---|---|
| Language and UI | Kotlin, Jetpack Compose, Material 3 | |
| Structure | One module, `:app`. One activity | Small app |
| State | `ViewModel` + `StateFlow` | |
| Storage | Room | Needs relations, transactions, live queries |
| Settings | DataStore Preferences | Two booleans |
| Navigation | Navigation Compose with `@Serializable` routes | Well known, supports predictive back |
| Dependency injection | None. A hand-written container in the `Application` class | Hilt adds build risk and buys nothing here |
| Code shrinking | **Off** (`isMinifyEnabled = false`) | A shrinker bug would only show up in the release APK, on the user's phone, where you cannot see it. A slightly larger APK is a fine price |
| Icons | Vector files fetched by script | Do not add `material-icons-extended` |

### 3.2 Pinned versions

These were read from the official release pages and tag lists on December 25, 2026. **They were not built together**, so Phase 1 exists to prove the set works before you write any features.

| Item | Version |
|---|---|
| JDK | 21 |
| Gradle | 9.6.0 |
| Android Gradle Plugin (AGP) | 9.5.3 |
| Kotlin and its Compose and serialization plugins | 2.4.21 |
| KSP | 2.3.16 |
| compileSdk / targetSdk / minSdk | 37 / 36 / 33 |
| Build tools | 36.0.0 |
| Compose BOM | 2026.12.00 |
| activity-compose | 1.13.1 |
| lifecycle | 2.11.1 |
| navigation-compose | 2.10.2 |
| Room | 2.8.5 |
| DataStore | 1.3.0 |
| kotlinx-serialization-json | 1.13.0 |
| kotlinx-coroutines | 1.11.0 |
| Robolectric | 4.18.1 |
| Roborazzi | 1.84.0 |
| JUnit | 4.13.2 |

**If a version does not resolve or two of them clash:**

- Stay inside AGP 9.5.x with Gradle 9.6.0. AGP 9.6 needs Gradle 9.9.3 and defaults to Kotlin 2.5.0. Do not wander there.
- Change one version at a time, to the nearest published patch release, and record it in `NOTES.md`.
- Never use `+`, `latest.release`, alpha, beta or RC versions.
- Do not "fix" a clash by downgrading to the AGP 8 setup you remember.

### 3.3 The AGP 9 trap

AGP 9 has Kotlin built in. Most examples you have seen are for AGP 8 and will break the build.

- **Do not** apply `org.jetbrains.kotlin.android`. Not in the root file, not in the app file, not in the version catalog.
- **Do not** write a `kotlinOptions { }` block. It is gone. You do not need `jvmTarget` either: it follows `compileOptions.targetCompatibility`.
- **Do not** use `kapt`. Room's compiler goes through KSP.
- **Do** declare the Compose compiler plugin at 2.4.21 in the root file. That is what pulls the built-in Kotlin up from AGP's bundled version to 2.4.21.

### 3.4 Names

| Item | Value |
|---|---|
| App name | `Aside` |
| Repo name | `aside` (if the user already has one, `aside-app`) |
| Namespace and package root | `app.aside` |
| `applicationId` | `app.aside.thoughts`. **Never change it after the first release** |
| Debug build | `applicationIdSuffix = ".debug"`, app name `Aside debug`, so it can sit beside the real app |

### 3.5 Files

```
aside/
  .github/workflows/      check.yml  release.yml  device-check.yml
  scripts/                fetch-assets.sh  device_check.py
  licenses/               font and icon licenses
  gradle/                 libs.versions.toml, wrapper/
  signing-cert-sha256.txt
  README.md  NOTES.md  .gitignore
  settings.gradle.kts  build.gradle.kts  gradle.properties  gradlew  gradlew.bat
  app/
    build.gradle.kts
    schemas/              Room schema JSON, committed
    src/main/AndroidManifest.xml
    src/main/res/...
    src/main/java/app/aside/
      AsideApp.kt         Application + container
      MainActivity.kt
      data/               Data.kt  ThreadRepository.kt  SettingsRepository.kt  Backup.kt
      domain/             Timeline.kt
      ui/                 AsideNav.kt  UndoBar.kt
      ui/theme/           Theme.kt  AvatarColors.kt
      ui/common/          Avatar.kt  AsideTopBar.kt  AsideMenu.kt
      ui/home/            HomeScreen.kt  HomeViewModel.kt  ThreadRow.kt  SwipeRow.kt
      ui/thread/          ThreadScreen.kt  ThreadViewModel.kt  Bubble.kt  BubbleText.kt  Composer.kt
      ui/archive/         ArchivedScreen.kt  ArchivedViewModel.kt
      ui/search/          SearchScreen.kt  SearchViewModel.kt
      ui/settings/        SettingsScreen.kt  SettingsViewModel.kt
    src/test/java/app/aside/...
    src/test/resources/robolectric.properties
```

### 3.6 Gradle files (VERBATIM; not built, see 3.2)

`settings.gradle.kts`

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "aside"
include(":app")
```

`build.gradle.kts` (root)

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}
```

`gradle.properties`

```properties
org.gradle.jvmargs=-Xmx3g -Dfile.encoding=UTF-8
org.gradle.caching=true
org.gradle.parallel=true
android.useAndroidX=true
kotlin.code.style=official
```

`gradle/libs.versions.toml`

```toml
[versions]
agp = "9.5.3"
kotlin = "2.4.21"
ksp = "2.3.16"
composeBom = "2026.12.00"
activity = "1.13.1"
lifecycle = "2.11.1"
navigation = "2.10.2"
room = "2.8.5"
datastore = "1.3.0"
serialization = "1.13.0"
coroutines = "1.11.0"
robolectric = "4.18.1"
roborazzi = "1.84.0"
junit = "4.13.2"

[libraries]
compose-bom = { module = "androidx.compose:compose-bom", version.ref = "composeBom" }
compose-ui = { module = "androidx.compose.ui:ui" }
compose-foundation = { module = "androidx.compose.foundation:foundation" }
compose-animation = { module = "androidx.compose.animation:animation" }
compose-material3 = { module = "androidx.compose.material3:material3" }
compose-ui-test-junit4 = { module = "androidx.compose.ui:ui-test-junit4" }
compose-ui-test-manifest = { module = "androidx.compose.ui:ui-test-manifest" }
activity-compose = { module = "androidx.activity:activity-compose", version.ref = "activity" }
lifecycle-runtime-compose = { module = "androidx.lifecycle:lifecycle-runtime-compose", version.ref = "lifecycle" }
lifecycle-viewmodel-compose = { module = "androidx.lifecycle:lifecycle-viewmodel-compose", version.ref = "lifecycle" }
navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navigation" }
room-runtime = { module = "androidx.room:room-runtime", version.ref = "room" }
room-ktx = { module = "androidx.room:room-ktx", version.ref = "room" }
room-compiler = { module = "androidx.room:room-compiler", version.ref = "room" }
datastore-preferences = { module = "androidx.datastore:datastore-preferences", version.ref = "datastore" }
serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "serialization" }
coroutines-android = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android", version.ref = "coroutines" }
coroutines-test = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-test", version.ref = "coroutines" }
robolectric = { module = "org.robolectric:robolectric", version.ref = "robolectric" }
roborazzi = { module = "io.github.takahirom.roborazzi:roborazzi", version.ref = "roborazzi" }
roborazzi-compose = { module = "io.github.takahirom.roborazzi:roborazzi-compose", version.ref = "roborazzi" }
junit = { module = "junit:junit", version.ref = "junit" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

`app/build.gradle.kts`

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "app.aside"
    compileSdk = 37

    defaultConfig {
        applicationId = "app.aside.thoughts"
        minSdk = 33
        targetSdk = 36
        versionCode = System.getenv("VERSION_CODE")?.toInt() ?: 1
        versionName = System.getenv("VERSION_NAME") ?: "dev"
    }

    signingConfigs {
        create("release") {
            System.getenv("KEYSTORE_PATH")?.let { path ->
                storeFile = file(path)
                storeType = "PKCS12"
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = "aside"
                keyPassword = System.getenv("KEYSTORE_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = false
            // Without the key the release APK stays unsigned. It must never fall back to the debug key.
            if (System.getenv("KEYSTORE_PATH") != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.maxHeapSize = "2g"
                it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
                it.systemProperty("roborazzi.test.record", "true")
            }
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.animation)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.navigation.compose)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.datastore.preferences)
    implementation(libs.serialization.json)
    implementation(libs.coroutines.android)

    debugImplementation(libs.compose.ui.test.manifest)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
}
```

Set the debug app name with `app/src/debug/res/values/strings.xml` containing `app_name` = `Aside debug`.

`.gitignore`

```
.gradle/
.kotlin/
build/
local.properties
.idea/
*.iml
.DS_Store
*.p12
*.jks
*.keystore
device-shots/
```

Do not ignore `*.jar`. `gradle/wrapper/gradle-wrapper.jar` must be committed or CI cannot build.

### 3.7 Manifest and window setup

- **No `<uses-permission>` lines at all.** After the first release build, inspect the merged manifest and confirm `android.permission.INTERNET` is absent.
- `<application>`: `android:name=".AsideApp"`, `android:label="@string/app_name"`, `android:icon="@mipmap/ic_launcher"`, `android:theme="@style/Theme.Aside"`, `android:allowBackup="true"`, `android:dataExtractionRules="@xml/data_extraction_rules"`, `android:enableOnBackInvokedCallback="true"`.
- `<activity android:name=".MainActivity">`: `exported="true"`, `launchMode="singleTask"`, `windowSoftInputMode="adjustResize"`, `screenOrientation="portrait"`, launcher intent filter, and `<meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts"/>`.
- `MainActivity.onCreate`: call `enableEdgeToEdge()` before `setContent`.

`res/xml/data_extraction_rules.xml`. Texts are personal, so cloud backup happens only when the phone can encrypt it:

```xml
<?xml version="1.0" encoding="utf-8"?>
<data-extraction-rules>
    <cloud-backup disableIfNoEncryptionCapabilities="true">
        <include domain="database" path="." />
        <include domain="file" path="datastore" />
    </cloud-backup>
    <device-transfer>
        <include domain="database" path="." />
        <include domain="file" path="datastore" />
    </device-transfer>
</data-extraction-rules>
```

`Theme.Aside` exists only to color the window before Compose draws. Parent `android:Theme.Material.Light.NoActionBar` in `values/`, and `android:Theme.Material.NoActionBar` in `values-night/`. Set `android:windowBackground` and `android:windowSplashScreenBackground` to `#FFFFFF` in light and `#131314` in dark. Without this the app flashes white when opened in dark mode.

---

## 4. Data

### 4.1 Database (VERBATIM)

*Tested: type-checked with the Kotlin compiler against stand-ins for the Room annotations, and all 19 SQL statements were run against SQLite.*

`data/Data.kt`

```kotlin
package app.aside.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "threads", indices = [Index("uid", unique = true)])
data class ThreadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uid: String,            // UUID string, never changes, used to match backups
    val topic: String,          // may be blank
    val color: Int,             // 0..7, index into the avatar color table
    val draft: String,          // unsent composer text, "" when none
    val createdAt: Long,
    val updatedAt: Long,        // time of the newest text, or createdAt when there are none
    val archivedAt: Long?,      // null: in the main list
)

@Entity(
    tableName = "texts",
    foreignKeys = [ForeignKey(
        entity = ThreadEntity::class, parentColumns = ["id"], childColumns = ["threadId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("uid", unique = true), Index("threadId", "createdAt")],
)
data class TextEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uid: String,
    val threadId: Long,
    val body: String,
    val createdAt: Long,
    val editedAt: Long?,
)

data class ThreadSummary(
    @Embedded val thread: ThreadEntity,
    val firstText: String?,
    val lastText: String?,
    val textCount: Int,
)

data class TextHit(val textId: Long, val threadId: Long, val body: String, val createdAt: Long)

private const val SUMMARY = """
    SELECT t.*,
      (SELECT body FROM texts WHERE threadId = t.id ORDER BY createdAt ASC,  id ASC  LIMIT 1) AS firstText,
      (SELECT body FROM texts WHERE threadId = t.id ORDER BY createdAt DESC, id DESC LIMIT 1) AS lastText,
      (SELECT COUNT(*) FROM texts WHERE threadId = t.id) AS textCount
    FROM threads t"""

@Dao
interface AsideDao {
    @Query("$SUMMARY WHERE t.archivedAt IS NULL ORDER BY t.updatedAt DESC, t.id DESC")
    fun observeActive(): Flow<List<ThreadSummary>>

    @Query("$SUMMARY WHERE t.archivedAt IS NOT NULL ORDER BY t.archivedAt DESC, t.id DESC")
    fun observeArchived(): Flow<List<ThreadSummary>>

    @Query("$SUMMARY WHERE t.id = :id")
    fun observeThread(id: Long): Flow<ThreadSummary?>

    @Query("SELECT * FROM texts WHERE threadId = :threadId ORDER BY createdAt ASC, id ASC")
    fun observeTexts(threadId: Long): Flow<List<TextEntity>>

    // For both searches: escape \ % _ in the query with a backslash first.
    @Query("$SUMMARY WHERE t.topic LIKE '%' || :q || '%' ESCAPE '\\' ORDER BY t.updatedAt DESC LIMIT :limit")
    suspend fun searchTopics(q: String, limit: Int): List<ThreadSummary>

    @Query("SELECT id AS textId, threadId, body, createdAt FROM texts WHERE body LIKE '%' || :q || '%' ESCAPE '\\' ORDER BY createdAt DESC LIMIT 200")
    suspend fun searchTexts(q: String): List<TextHit>

    @Insert suspend fun insertThread(thread: ThreadEntity): Long
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertText(text: TextEntity): Long

    @Query("SELECT * FROM threads") suspend fun allThreads(): List<ThreadEntity>
    @Query("SELECT * FROM texts WHERE threadId = :threadId ORDER BY createdAt ASC, id ASC") suspend fun textsOf(threadId: Long): List<TextEntity>
    @Query("SELECT id FROM threads WHERE uid = :uid") suspend fun threadIdByUid(uid: String): Long?
    @Query("SELECT color FROM threads ORDER BY id DESC LIMIT 1") suspend fun newestColor(): Int?
    @Query("SELECT MAX(createdAt) FROM texts WHERE threadId = :threadId") suspend fun newestTextAt(threadId: Long): Long?

    @Query("UPDATE threads SET topic = :topic WHERE id = :id") suspend fun setTopic(id: Long, topic: String)
    @Query("UPDATE threads SET draft = :draft WHERE id = :id") suspend fun setDraft(id: Long, draft: String)
    @Query("UPDATE threads SET archivedAt = :at WHERE id = :id") suspend fun setArchivedAt(id: Long, at: Long?)
    @Query("UPDATE texts SET body = :body, editedAt = :at WHERE id = :id") suspend fun editText(id: Long, body: String, at: Long)
    @Query("UPDATE threads SET updatedAt = :at, archivedAt = NULL, draft = '' WHERE id = :id") suspend fun markSent(id: Long, at: Long)
    @Query("UPDATE threads SET updatedAt = COALESCE((SELECT MAX(createdAt) FROM texts WHERE threadId = :id), createdAt) WHERE id = :id") suspend fun refreshUpdatedAt(id: Long)
    @Query("DELETE FROM threads WHERE id = :id") suspend fun deleteThread(id: Long)
    @Query("DELETE FROM texts WHERE id = :id") suspend fun deleteTextRow(id: Long)

    /** Order is always the order of sending, even if the phone's clock jumps backwards. */
    @Transaction
    suspend fun send(threadId: Long, uid: String, body: String, now: Long): Long {
        val at = maxOf(now, (newestTextAt(threadId) ?: 0L) + 1)
        val id = insertText(TextEntity(uid = uid, threadId = threadId, body = body, createdAt = at, editedAt = null))
        markSent(threadId, at)
        return id
    }

    @Transaction
    suspend fun deleteText(text: TextEntity) {
        deleteTextRow(text.id)
        refreshUpdatedAt(text.threadId)
    }

    /** Undo for deleteText: the same row, same id, same time. */
    @Transaction
    suspend fun restoreText(text: TextEntity) {
        insertText(text)
        refreshUpdatedAt(text.threadId)
    }
}

@Database(entities = [ThreadEntity::class, TextEntity::class], version = 1, exportSchema = true)
abstract class AsideDatabase : RoomDatabase() {
    abstract fun dao(): AsideDao
}
```

### 4.2 Repository rules

`ThreadRepository` is the only class that touches the DAO. It takes `clock: () -> Long` as a constructor parameter so tests can control time.

1. **The database is the only truth.** The interface never keeps its own copy of a list, and never hides a row "until the undo expires". Archive writes at once. Undo writes again.
2. **Create a thread:** new random UUID, `color = ((newestColor() ?: -1) + 1) % 8`, `createdAt = updatedAt = now`, `archivedAt = null`.
3. **Send:** call `dao.send(...)`. Trim the body's leading and trailing whitespace. Ignore blank bodies. Sending into an archived thread moves it back to the main list; `markSent` already does this.
4. **Archive** sets `archivedAt = now`. **Undo** sets it back to null. Neither changes `updatedAt`, so the row returns to exactly where it was.
5. **Delete one text:** keep the deleted `TextEntity` in memory and offer undo through `restoreText`.
6. **Delete a thread:** confirm first, then delete. No undo.
7. **Edit a text:** change `body` and `editedAt`. Never change `createdAt`; the text stays where it is.
8. **Search input:** escape `\` first, then `%` and `_`, each with a backslash, before passing to the DAO.

### 4.3 Backup file

Settings can save everything to one JSON file and merge one back in. Use the system file pickers (`CreateDocument("application/json")` and `OpenDocument`), which need no permission. Suggested name: `aside-backup-2026-12-25.json`.

```json
{
  "app": "aside",
  "format": 1,
  "exportedAt": 1798200000000,
  "threads": [
    {
      "uid": "…", "topic": "Quit in March?", "color": 1, "draft": "",
      "createdAt": 0, "updatedAt": 0, "archivedAt": null,
      "texts": [ { "uid": "…", "body": "…", "createdAt": 0, "editedAt": null } ]
    }
  ]
}
```

Use `@Serializable` classes and `Json { ignoreUnknownKeys = true }`.

**Restore merges and never deletes.** In one transaction, for each thread in the file: find it by `uid`; if absent, insert it; if present, leave its topic, color, draft and archive state alone. Then insert each text (the DAO ignores any `uid` that already exists) and call `refreshUpdatedAt`. Count what was actually added.

If the file is not JSON, or `app` is not `aside`, or `format` is greater than 1, change nothing and show `That file isn't an Aside backup`.

Read and write on `Dispatchers.IO`. Open the output stream with mode `"wt"` so saving over a longer old file does not leave trailing junk.

### 4.4 What the screens receive

ViewModels do the formatting. Composables receive finished values and draw them.

```kotlin
@Serializable data object HomeRoute
@Serializable data class ThreadRoute(val threadId: Long, val focusTextId: Long = 0)   // threadId 0 = New thread
@Serializable data object ArchivedRoute
@Serializable data object SearchRoute
@Serializable data object SettingsRoute

@Immutable data class ThreadRowUi(
    val id: Long, val name: String, val glyph: String, val color: Int,
    val preview: String, val isDraft: Boolean, val time: String, val textCount: Int,
)
@Immutable data class HomeUi(val loading: Boolean = true, val rows: List<ThreadRowUi> = emptyList())

@Immutable data class ThreadUi(
    val loading: Boolean = true,
    val threadId: Long? = null,          // null until the row exists (10.2)
    val name: String = "", val glyph: String = "", val color: Int = 0,
    val archived: Boolean = false,
    val rows: List<TimelineRow> = emptyList(),   // oldest first
    val editingTextId: Long? = null,
)
```

Expose each as one `StateFlow` built with `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), …)`. The topic field and the composer are `TextFieldState` objects owned by `ThreadViewModel`, not strings inside `ThreadUi`.

---

## 5. Time and naming logic

### 5.1 The code (VERBATIM)

*Tested: compiled and run. Every expectation in 5.2 passed.*

`domain/Timeline.kt`

```kotlin
package app.aside.domain

import java.text.BreakIterator
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Everything about time and naming. Pure Kotlin: no Android imports, no clock reads. */

const val SITTING_BREAK_MS = 60 * 60_000L   // an hour or more of silence shows a timestamp
const val BURST_BREAK_MS = 5 * 60_000L      // five minutes or more starts a new group of bubbles

data class TextInput(val id: Long, val body: String, val createdAt: Long)

data class TimelineRow(
    val id: Long,
    val body: String,
    val createdAt: Long,
    val stamp: String?,        // centered timestamp above this text, or null
    val opensGroup: Boolean,   // true: top-right corner 20dp, false: 4dp
    val closesGroup: Boolean,  // true: bottom-right corner 20dp, false: 4dp
)

private fun fmt(pattern: String) = DateTimeFormatter.ofPattern(pattern, Locale.US)

fun clockTime(at: ZonedDateTime, is24h: Boolean): String =
    at.format(fmt(if (is24h) "HH:mm" else "h:mm a"))

fun stampText(atMs: Long, now: Long, zone: ZoneId, is24h: Boolean): String {
    val at = Instant.ofEpochMilli(atMs).atZone(zone)
    val d = at.toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val day = when (ChronoUnit.DAYS.between(d, today)) {
        0L -> "Today"
        1L -> "Yesterday"
        in 2L..6L -> d.format(fmt("EEEE"))
        else -> d.format(fmt(if (d.year == today.year) "EEEE, MMM d" else "MMM d, yyyy"))
    }
    return "$day \u2022 ${clockTime(at, is24h)}"
}

/** [texts] oldest first. Returns rows oldest first; the screen reverses them. */
fun buildTimeline(texts: List<TextInput>, now: Long, zone: ZoneId, is24h: Boolean): List<TimelineRow> {
    fun gapBefore(i: Int) = if (i == 0) Long.MAX_VALUE else texts[i].createdAt - texts[i - 1].createdAt
    return texts.mapIndexed { i, text ->
        TimelineRow(
            id = text.id,
            body = text.body,
            createdAt = text.createdAt,
            stamp = if (gapBefore(i) >= SITTING_BREAK_MS) stampText(text.createdAt, now, zone, is24h) else null,
            opensGroup = gapBefore(i) >= BURST_BREAK_MS,
            closesGroup = i == texts.lastIndex || gapBefore(i + 1) >= BURST_BREAK_MS,
        )
    }
}

/** Time at the right of a thread row: Now, 12 min, 3:42 PM, Wed, Feb 27, Feb 27, 2025. */
fun listTime(atMs: Long, now: Long, zone: ZoneId, is24h: Boolean): String {
    val at = Instant.ofEpochMilli(atMs).atZone(zone)
    val d = at.toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val minutes = (now - atMs).coerceAtLeast(0) / 60_000
    val days = ChronoUnit.DAYS.between(d, today)
    return when {
        minutes < 1 -> "Now"
        minutes < 60 -> "$minutes min"
        days <= 0L -> clockTime(at, is24h)
        days < 7 -> d.format(fmt("EEE"))
        d.year == today.year -> d.format(fmt("MMM d"))
        else -> d.format(fmt("MMM d, yyyy"))
    }
}

/** The name shown for a thread. A thread may have no topic; then its first text names it. */
fun displayTopic(topic: String, firstText: String?, draft: String): String {
    val source = listOf(topic, firstText.orEmpty(), draft)
        .map { it.trim().lineSequence().first().trim() }
    if (source[0].isNotEmpty()) return source[0]
    val line = source.drop(1).firstOrNull { it.isNotEmpty() } ?: return "Untitled"
    if (line.length <= 40) return line
    val cut = line.take(40)
    val space = if (line[40] == ' ') 40 else cut.lastIndexOf(' ')
    return (if (space >= 20) cut.take(space) else cut).trimEnd(' ', ',', '.', ';', ':') + "…"
}

/** First visible character of a name, for the avatar. Handles emoji; skips opening punctuation. */
fun avatarGlyph(name: String): String {
    val s = name.trim()
    if (s.isEmpty()) return "?"
    val it = BreakIterator.getCharacterInstance(Locale.US).apply { setText(s) }
    var start = it.first()
    var end = it.next()
    var fallback: String? = null
    while (end != BreakIterator.DONE) {
        val g = s.substring(start, end)
        if (fallback == null) fallback = g
        val c = g.codePointAt(0)
        if (Character.isLetterOrDigit(c) || c > 0x2190) return g.uppercase(Locale.US)
        start = end
        end = it.next()
    }
    return fallback ?: "?"
}
```

### 5.2 Tests to include

Port these into `TimelineTest`. Zone `America/New_York`, "now" is Friday 2026-12-25 12:00, 12-hour clock unless noted. **O** means `opensGroup`, **C** means `closesGroup`.

| Texts sent at | Expected |
|---|---|
| (none) | empty list |
| Dec 4 15:42 | `Friday, Dec 4 • 3:42 PM`, O C |
| today 9:00, 9:01, 9:02 | `Today • 9:00 AM` O; then neither; then C |
| today 9:00, 9:04:59 | second joins the first group |
| today 9:00, 9:05 | second opens a new group, no timestamp |
| yesterday 9:00, 9:59:59 | second opens a new group, no timestamp |
| yesterday 9:00, 10:00 | second gets `Yesterday • 10:00 AM` |
| Dec 18 9:00 (7 days ago) | `Friday, Dec 18 • 9:00 AM` |
| Dec 19 9:00 (6 days ago) | `Saturday • 9:00 AM` |
| 2025-12-18 21:05, 24-hour | `Dec 18, 2025 • 21:05` |

`listTime`: 30 s ago → `Now`; 3 minutes in the future → `Now`; 2 min ago → `2 min`; 59.5 min ago → `59 min`; exactly 60 min → `11:00 AM`; yesterday → `Thu`; 6 days → `Sat`; 7 days → `Dec 18`; last year → `Dec 18, 2025`; ten to midnight seen at ten past → `20 min`.

`displayTopic`: `"  Quit in March?\n"` → `Quit in March?`; blank topic with first text "what if the whole reason I like airports is waiting" → `what if the whole reason I like airports…`; blank topic, no texts, draft "half a thou" → `half a thou`; nothing at all → `Untitled`.

`avatarGlyph`: `why` → `W`; `“quoted”` → `Q`; `🌱 garden` → `🌱`; a family emoji stays whole; `42 things` → `4`; `(maybe)` → `M`; empty → `?`.

### 5.3 Using it

- `is24h` comes from `android.text.format.DateFormat.is24HourFormat(context)`.
- Relative times go stale. While a list is visible, re-emit "now" every 30 seconds and whenever the app resumes, and recompute `listTime` from it. Stop when the app is in the background (`repeatOnLifecycle(STARTED)` or `collectAsStateWithLifecycle`).

---

## 6. Visual system

### 6.1 Colors

Use **only** `MaterialTheme.colorScheme` roles in screens. No hex values outside `Theme.kt` and `AvatarColors.kt`.

| Role | Used for | Light | Dark |
|---|---|---|---|
| `surfaceContainerLowest` | List and thread background | `#FFFFFF` | `#131314` |
| `surfaceContainer` | Top band, including behind the status bar | `#F3F3F3` | `#1E1F20` |
| `surfaceContainerHigh` | Composer field, idle send button, menus in dark | `#EDEDED` | `#282A2C` |
| `surfaceContainerHighest` | "Start thread" button | `#E3E3E3` | `#333537` |
| `onSurface` | Names, titles, icons | `#1F1F1F` | `#E3E3E3` |
| `onSurfaceVariant` | Previews, times, hints | `#444746` | `#C4C7C5` |
| `outlineVariant` | Hairlines in Settings | `#E0E0E0` | `#37393B` |
| `primary` / `onPrimary` | Active send button, cursor, links, armed swipe | `#0B57D0` / `#FFFFFF` | `#A8C7FA` / `#062E6F` |
| bubble / text on bubble | see below | `#0B57D0` / `#FFFFFF` | `#0842A0` / `#D3E3FD` |
| `inverseSurface` / `inverseOnSurface` / `inversePrimary` | Undo bar | `#303030` / `#F2F2F2` / `#A8C7FA` | `#E3E3E3` / `#303030` / `#0B57D0` |
| `error` | Delete | `#B3261E` | `#F2B8B5` |

**Bubbles** use `primary`/`onPrimary` in light and `primaryContainer`/`onPrimaryContainer` in dark. Expose them as two small helpers, `bubbleColor()` and `onBubbleColor()`, so no screen has to know this.

`ui/theme/Theme.kt` (VERBATIM; role names checked against the Material 3 source, not compiled; imports left out):

```kotlin
val LocalDarkTheme = staticCompositionLocalOf { false }

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B57D0), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E3FD), onPrimaryContainer = Color(0xFF0842A0),
    inversePrimary = Color(0xFFA8C7FA),
    secondary = Color(0xFF444746), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3E3E3), onSecondaryContainer = Color(0xFF1F1F1F),
    tertiary = Color(0xFF444746), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE3E3E3), onTertiaryContainer = Color(0xFF1F1F1F),
    background = Color(0xFFFFFFFF), onBackground = Color(0xFF1F1F1F),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF1F1F1F),
    surfaceVariant = Color(0xFFE3E3E3), onSurfaceVariant = Color(0xFF444746),
    surfaceTint = Color(0xFF0B57D0),
    inverseSurface = Color(0xFF303030), inverseOnSurface = Color(0xFFF2F2F2),
    error = Color(0xFFB3261E), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC), onErrorContainer = Color(0xFF8C1D18),
    outline = Color(0xFF747775), outlineVariant = Color(0xFFE0E0E0), scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFFFF), surfaceDim = Color(0xFFDADADA),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF8F8F8),
    surfaceContainer = Color(0xFFF3F3F3), surfaceContainerHigh = Color(0xFFEDEDED),
    surfaceContainerHighest = Color(0xFFE3E3E3),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8C7FA), onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0842A0), onPrimaryContainer = Color(0xFFD3E3FD),
    inversePrimary = Color(0xFF0B57D0),
    secondary = Color(0xFFC4C7C5), onSecondary = Color(0xFF1F1F1F),
    secondaryContainer = Color(0xFF333537), onSecondaryContainer = Color(0xFFE3E3E3),
    tertiary = Color(0xFFC4C7C5), onTertiary = Color(0xFF1F1F1F),
    tertiaryContainer = Color(0xFF333537), onTertiaryContainer = Color(0xFFE3E3E3),
    background = Color(0xFF131314), onBackground = Color(0xFFE3E3E3),
    surface = Color(0xFF131314), onSurface = Color(0xFFE3E3E3),
    surfaceVariant = Color(0xFF333537), onSurfaceVariant = Color(0xFFC4C7C5),
    surfaceTint = Color(0xFFA8C7FA),
    inverseSurface = Color(0xFFE3E3E3), inverseOnSurface = Color(0xFF303030),
    error = Color(0xFFF2B8B5), onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18), onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF8E918F), outlineVariant = Color(0xFF37393B), scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF37393B), surfaceDim = Color(0xFF131314),
    surfaceContainerLowest = Color(0xFF131314), surfaceContainerLow = Color(0xFF1B1C1D),
    surfaceContainer = Color(0xFF1E1F20), surfaceContainerHigh = Color(0xFF282A2C),
    surfaceContainerHighest = Color(0xFF333537),
)

@Composable
fun AsideTheme(usePhoneColors: Boolean, dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val context = LocalContext.current
    val colors = when {
        usePhoneColors && dark -> dynamicDarkColorScheme(context)
        usePhoneColors -> dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }
    CompositionLocalProvider(LocalDarkTheme provides dark) {
        MaterialTheme(colorScheme = colors, typography = AsideTypography, content = content)
    }
}
```

Every role is set on purpose. Any role you leave out falls back to Material's default **purple**, which then leaks into a dialog or menu weeks later. If you ever see purple or lavender, this is why.

**Phone colors:** Google Messages follows the color palette the phone picks from the wallpaper. The Settings switch "Use phone colors" turns that on. It is off by default, so that out of the box Aside matches the gray look in the user's screenshot.

### 6.2 Avatar colors

White glyph on all eight, same in light and dark. All are at least 3.5:1 against white.

| Index | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
|---|---|---|---|---|---|---|---|---|
| Color | `#D9660A` | `#D6438F` | `#0F87A8` | `#DB4A40` | `#7E57D6` | `#2B8A4B` | `#3574E0` | `#8A7100` |

### 6.3 Type

One family: **Google Sans**, which is published under the SIL Open Font License. The script in 6.5 downloads it and cuts it down to about 130 KB. Characters outside the Latin set fall back to the phone's own font, which is what you want.

```kotlin
@OptIn(ExperimentalTextApi::class)
private fun googleSans(weight: Int) = Font(
    R.font.google_sans,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)
val GoogleSans = FontFamily(googleSans(400), googleSans(500), googleSans(700))
```

| Token | Size / line height | Weight | Where |
|---|---|---|---|
| `screenTitle` | 20 / 28 sp | 400 | "Aside", "New thread", "Archived", "Settings" |
| `threadTitle` | 18 / 24 sp | 400 | Topic in the thread header |
| `rowName` | 16 / 24 sp | 400 | Names in lists, menu items, setting names |
| `rowPreview` | 14 / 20 sp | 400 | Previews, setting descriptions |
| `rowTime` | 12 / 16 sp | 400, `tnum` | Times, timestamps in the thread |
| `bubble` | 16 / 22 sp | 400 | Bubbles, composer |
| `field` | 16 / 24 sp | 400 | To field, search field |
| `button` | 14 / 20 sp | 500 | Start thread, Undo, dialog buttons |
| `sectionLabel` | 14 / 20 sp | 500 | "Continue a thread", search headings |
| `avatar` | 24 dp-based | 400 | Glyph in a 40 dp avatar (18 dp-based at 32 dp) |

Letter spacing is **0 everywhere**. Map every Material typography slot to one of these, with `fontFamily = GoogleSans` and `letterSpacing = 0.sp`, because Material's defaults add tracking that makes the text look wrong. Use `LineHeightStyle(Alignment.Center, Trim.None)`.

**Names are weight 400, not 500 or 600.** Making list names bold is the single most likely way for you to ruin the look. The only 500-weight text in a list is the word "Draft:".

### 6.4 Shape and elevation

| Thing | Radius | Shadow |
|---|---|---|
| Avatar | Circle | none |
| Bubble | 20 dp, with 4 dp on joined right-hand corners (7.4) | none |
| Composer field, send button | 24 dp (fully round at 48 dp tall) | none |
| Start thread button | 16 dp | Material default, 3 dp level |
| Menus | 16 dp | 3 dp level |
| Dialogs | 28 dp | Material default |
| Undo bar | 8 dp | 3 dp level |
| Lists, top band | 0 | none |

Set `tonalElevation = 0.dp` everywhere, so Material does not tint surfaces.

### 6.5 Icons and font (VERBATIM script; run and tested)

`scripts/fetch-assets.sh`. Run it once and commit what it downloads.

```bash
#!/usr/bin/env bash
# Downloads the icons and the typeface. Run once from the repo root, then commit the results.
set -euo pipefail
res=app/src/main/res
mkdir -p "$res/drawable" "$res/font" licenses

base=https://raw.githubusercontent.com/google/material-design-icons/master
for name in arrow_back search more_vert archive unarchive content_copy edit delete close check keyboard_arrow_down share; do
  curl -fsSL "$base/symbols/android/$name/materialsymbolsrounded/${name}_24px.xml" |
    sed 's/ *android:tint="[^"]*"//' > "$res/drawable/ic_$name.xml"
done
curl -fsSL "$base/symbols/android/send/materialsymbolsrounded/send_fill1_24px.xml" |
  sed 's/ *android:tint="[^"]*"//' > "$res/drawable/ic_send.xml"
curl -fsSL "$base/LICENSE" -o licenses/MaterialSymbols-Apache-2.0.txt

fonts=https://raw.githubusercontent.com/google/fonts/main/ofl/googlesans
work=$(mktemp -d)
curl -fsSL "$fonts/GoogleSans%5BGRAD,opsz,wght%5D.ttf" -o "$work/full.ttf"
curl -fsSL "$fonts/OFL.txt" -o licenses/GoogleSans-OFL.txt
python3 -m pip install --quiet fonttools 2>/dev/null ||
  python3 -m pip install --quiet --break-system-packages fonttools
# Subset first, then pin the axes. The other order takes many minutes.
python3 -m fontTools.subset "$work/full.ttf" --output-file="$work/latin.ttf" --name-IDs='*' \
  --layout-features='kern,liga,ccmp,locl,mark,mkmk,tnum,case' \
  --unicodes="U+0020-007E,U+00A0-024F,U+0259,U+02BB-02BC,U+02C6-02DC,U+1E00-1EFF,U+2010-2027,U+2030-203A,U+2044,U+20A0-20BF,U+2122,U+2190-2193,U+2212,U+2248,U+2260,U+2264-2265"
python3 -m fontTools.varLib.instancer "$work/latin.ttf" opsz=18 GRAD=0 -o "$res/font/google_sans.ttf"
ls -l "$res/font" "$res/drawable"
```

It strips the `android:tint` attribute from each icon. Leave that in: the originals reference `?attr/colorControlNormal`, which does not exist in a project without AppCompat and fails the build.

If `python3` is not available, commit the full font file instead (about 5 MB) and say so in `NOTES.md`.

Icons are 24 dp, tinted `onSurface` in top bars and menus. Touch targets are 48 × 48 dp.

**Two icons are drawn for this app.** Do not substitute library icons.

`drawable/ic_start_thread.xml`, a pill-shaped bubble with a small tail:

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:pathData="M8,4.9H16A4.8,4.8 0 0 1 16,14.5H12.6L9.4,18.6V14.5H8A4.8,4.8 0 0 1 8,4.9Z"
        android:strokeColor="#FF000000" android:strokeWidth="1.8" android:strokeLineJoin="round" />
</vector>
```

`drawable/ic_mark_top.xml` and `ic_mark_bottom.xml`, the Aside mark as two layers (24 × 24, viewport 24). Stack them in a `Box`: tint the top layer `primary` at 50% alpha and the bottom layer `primary`.

```
top:    M14.75,3.5H18.25A3.75,3.75 0 0 1 22,7.25V10A1,1 0 0 1 21,11H14.75A3.75,3.75 0 0 1 11,7.25V7.25A3.75,3.75 0 0 1 14.75,3.5Z
bottom: M6,12.5H21A1,1 0 0 1 22,13.5V16.5A4,4 0 0 1 18,20.5H6A4,4 0 0 1 2,16.5V16.5A4,4 0 0 1 6,12.5Z
```

### 6.6 App icon

Adaptive icon, 108 × 108 viewport. Background solid `#0B57D0`. Foreground two paths: the upper bubble `#A8C7FA`, the lower bubble `#FFFFFF`. Monochrome layer: both paths in one color, so themed icons work.

```
upper: M61,34H69A8,8 0 0 1 77,42V48A2,2 0 0 1 75,50H61A8,8 0 0 1 53,42V42A8,8 0 0 1 61,34Z
lower: M41,53H75A2,2 0 0 1 77,55V63A10,10 0 0 1 67,73H41A10,10 0 0 1 31,63V63A10,10 0 0 1 41,53Z
```

Files: `mipmap-anydpi/ic_launcher.xml` (`<adaptive-icon>` with `background`, `foreground`, `monochrome`), `drawable/ic_launcher_foreground.xml`, `drawable/ic_launcher_monochrome.xml`, and a `color/ic_launcher_background` value. No PNG versions are needed at minSdk 33.

---

## 7. Components

All measurements are in dp unless marked sp. The frame is 360 wide.

### 7.1 Top band

A solid `surfaceContainer` block that starts at the very top of the screen, behind the status bar. It does **not** change color or gain a shadow when the list scrolls.

- Height: status bar inset + 64.
- Build it yourself as a `Row`. Do not use Material's `TopAppBar`: its scroll colors and paddings fight these numbers.

**Home variant**

| Item | Position |
|---|---|
| Aside mark | 24 × 24, left edge at x = 24, vertically centered |
| Title `Aside` | left edge at **x = 72**, exactly in line with the names below it |
| Search button | 48 × 48 target, second from right |
| More button | 48 × 48 target, 8 from the right edge |

**Sub-screen variant** (New thread, Archived, Settings): back button 48 × 48 with its left edge at x = 4; title at x = 72.

**Thread variant**: back button at x = 4; avatar 32 at x = 56; topic 12 after the avatar, `threadTitle`, one line, ellipsis; more button at the right, 4 from the edge.

### 7.2 Avatar

Circle, `avatarColors[thread.color]`, showing `avatarGlyph(displayTopic(...))` in white, centered. 40 in lists, 32 in the thread header. Size the glyph in dp converted to sp (`with(density) { 24.dp.toSp() }`) so large-font settings do not push it out of the circle. Hide it from screen readers: the name beside it says everything.

### 7.3 Thread row

Every row is the same height. This even rhythm is most of what makes the reference look polished.

```
x: 0    16        56   72                                   336  360
        ┌──────────┐    Why do I like airports so m…     39 min       name line starts at y = 16
        │    W     │    ok but maybe it's the only place wher…        preview line starts at y = 42
        └──────────┘
        avatar 40, y = 16                                             row height 72
```

- Minimum height 72. Structure it as padding, not absolute positions, so it grows with large fonts: top padding 16, name line 24, gap 2, preview line 20, bottom padding 10.
- Name: `rowName`, `onSurface`, one line, ellipsis. It takes the width left over by the time, with at least 8 between them.
- Time: `rowTime`, `onSurfaceVariant`, right edge at 24 from the screen edge, top at y = 17.
- Preview: `rowPreview`, `onSurfaceVariant`, **one line**, ellipsis, right edge 40 from the screen edge. Replace line breaks with spaces.
- No divider. No chevron. No card. No background tint. No unread dot.
- The list has 2 of padding at the top and 104 + navigation bar inset at the bottom, so the last row clears the button.

**What the preview shows**, first match wins:
1. A non-blank draft: `Draft:` in weight 500 `onSurface`, then a space and the draft in the normal preview style
2. The newest text
3. `No texts yet`

Use `combinedClickable`. Tap opens the thread. Long-press opens a menu at the row with `Archive` and `Delete` (in the Archived screen, `Move back to threads` and `Delete`).

### 7.4 Bubble

- Right-aligned. Right edge 16 from the screen edge. Maximum width 280.
- Padding 16 horizontal, 10 vertical. One line of text gives a 42-tall bubble.
- Corners, from `TimelineRow`: top-left and bottom-left always 20. Top-right is 20 if `opensGroup`, else 4. Bottom-right is 20 if `closesGroup`, else 4.
- Space above: 2 inside a group, 10 when a new group opens without a timestamp.
- With a timestamp: 24 of space, then the timestamp centered on the screen in `rowTime`/`onSurfaceVariant`, then 12, then the bubble. The first timestamp in a thread has 24 above it too.
- Web links are underlined in the bubble's text color and open in the browser (`LinkAnnotation.Url`, found with `android.util.Patterns.WEB_URL`).
- **Tap** shows the exact time under the bubble, right-aligned, 4 below it, `rowTime`: `3:42 PM`, or `3:42 PM, edited`. Tap again, or tap another bubble, to hide it. Only one shows at a time.
- **Long-press** opens a menu: `Copy`, `Edit`, `Delete`.

**Bubbles must hug their text.** Compose gives wrapped text the full maximum width, which leaves an ugly empty strip on the right of multi-line bubbles. Use this (VERBATIM; type-checked against stand-ins for the Compose API, not run on a device):

`ui/thread/BubbleText.kt`

```kotlin
package app.aside.ui.thread

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import kotlin.math.ceil
import kotlin.math.floor

private class LayoutHolder { var value: TextLayoutResult? = null }

/** Text that is only as wide as its longest wrapped line, so bubbles hug their words. */
@Composable
fun BubbleText(text: AnnotatedString, color: Color, style: TextStyle, modifier: Modifier = Modifier) {
    val holder = remember { LayoutHolder() }   // a plain holder, not State: it is written during measure
    Text(
        text = text,
        color = color,
        style = style,
        onTextLayout = { holder.value = it },
        modifier = modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            val lines = holder.value
            if (lines == null || lines.lineCount <= 1) {
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            } else {
                val left = floor((0 until lines.lineCount).minOf { lines.getLineLeft(it) }).toInt().coerceAtLeast(0)
                val right = ceil((0 until lines.lineCount).maxOf { lines.getLineRight(it) }).toInt().coerceAtMost(placeable.width)
                layout((right - left).coerceAtLeast(0), placeable.height) { placeable.place(-left, 0) }
            }
        },
    )
}
```

### 7.5 Composer

Sits at the bottom of New thread and Thread, on the body background, with no line or shadow above it.

- Row: 16 left, 12 right, 8 top, 8 bottom, then the larger of the keyboard and navigation bar insets. 8 between field and button. Items align to the bottom.
- Field: `surfaceContainerHigh`, radius 24, minimum height 48, padding 20 horizontal and 13 vertical. Grows to 6 lines, then scrolls inside. Text `bubble` style in `onSurface`, cursor `primary`. Hint: `Text message` in `onSurfaceVariant`.
- Send button: 48 circle with `ic_send` at 24.
  - Nothing to send: `surfaceContainerHigh`, icon `onSurfaceVariant` at 60% alpha, disabled.
  - Something to send: `primary`, icon `onPrimary`.
  - Colors cross-fade over 150 ms. While pressed the button scales to 0.92.
  - Content description: `Send`.
- Keyboard: sentence capitalization, autocorrect on. `ImeAction.Default` normally, so Enter makes a new line. If "Enter key sends" is on, use `ImeAction.Send` and send from `onKeyboardAction`.
- Use the state-based `BasicTextField(state: TextFieldState, …)` with `TextFieldLineLimits.MultiLine(1, 6)`. Do not use the `value`/`onValueChange` version: fast typing on Samsung Keyboard can drop or reorder letters when the state makes a round trip through a ViewModel.

**Editing a text:** a strip 40 tall appears above the field: `Editing` in `sectionLabel`/`primary` at x = 20, and a close button on the right. The send icon becomes `ic_check` with the description `Save`. Any draft is set aside in memory and returns when editing ends.

### 7.6 Start thread button

Material `ExtendedFloatingActionButton` with an `expanded` parameter. Container `surfaceContainerHighest`, content `onSurface`, height 56, radius 16, icon `ic_start_thread`, label `Start thread` in `button` style. Right edge 20 from the screen edge, bottom edge 20 above the navigation bar.

It shrinks to just the icon when the user scrolls down the list, and expands when they scroll up or reach the top.

### 7.7 Menus

Material `DropdownMenu`: `surfaceContainerLowest` in light and `surfaceContainerHigh` in dark, radius 16, width 192, items 48 tall in `rowName` style. Bubble and row menus have a leading 24 icon. Top-bar menus are text only. `Delete` is always last, in `error`.

### 7.8 Undo bar

One bar for the whole app, hosted above the navigation graph so it survives moving between screens.

- 12 from each side, minimum height 48, radius 8, `inverseSurface`. Text 14 / 20 sp in `inverseOnSurface`. Action in `button` style, `inversePrimary`, with a 48-tall touch target.
- Bottom position: navigation bar inset (or keyboard) plus 88 on Home, 72 on Thread, 12 elsewhere.
- Stays 5 seconds. A new bar replaces the old one at once. Material's `Short` is 4 seconds and `Long` is 10, so use `Indefinite` inside `withTimeoutOrNull(5_000)`.

### 7.9 Dialogs

Material `AlertDialog` with `containerColor = surfaceContainerHigh`. Only two exist:

| | Rename | Delete thread |
|---|---|---|
| Title | `Topic` | `Delete this thread?` |
| Body | A single-line text field, prefilled, focused, cursor at the end | `42 texts will be gone for good.` (`1 text will…`, or `This can't be undone.` when there are none) |
| Buttons | `Cancel`, `Save` | `Cancel`, `Delete` in `error` |

### 7.10 Swipe to archive (VERBATIM)

*Type-checked against stand-ins for the Compose API, not run on a device.*

Do not use Material's `SwipeToDismissBox`. It saves its state with `rememberSaveable`, so when the user taps Undo the row comes back still swiped away, as a blank gap. It also fires on light flicks. This replacement avoids both.

`ui/home/SwipeRow.kt`

```kotlin
package app.aside.ui.home

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Finger moves left, the row follows, color floods in behind it. Let go past 38% of the width, or
 * flick left, and the row leaves; otherwise it springs back.
 *
 * State is plain `remember`, never rememberSaveable: a row that returns through Undo
 * must come back at rest.
 */
@Composable
fun SwipeRow(
    restColor: Color,        // behind the row before the threshold: surfaceContainerHighest
    onRestColor: Color,      // icon before the threshold: onSurfaceVariant
    armedColor: Color,       // behind the row past the threshold: primary
    onArmedColor: Color,     // icon past the threshold: onPrimary
    icon: Painter,
    actionLabel: String,     // "Archive" or "Move back to threads", read by TalkBack
    onSwiped: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val currentOnSwiped by rememberUpdatedState(onSwiped)

    var offset by remember { mutableFloatStateOf(0f) }   // px, 0 at rest, negative while open
    var width by remember { mutableIntStateOf(0) }
    var armed by remember { mutableStateOf(false) }
    val open by remember { derivedStateOf { offset != 0f } }   // so a drag never recomposes the row
    var settling by remember { mutableStateOf<Job?>(null) }

    val flick = with(density) { 900.dp.toPx() }          // px per second
    val flickMinimum = with(density) { 48.dp.toPx() }

    val dragState = rememberDraggableState { delta ->
        offset = (offset + delta).coerceIn(-width.toFloat(), 0f)
        val nowArmed = width > 0 && -offset > width * 0.38f
        if (nowArmed != armed) {
            armed = nowArmed
            haptics.performHapticFeedback(
                if (nowArmed) HapticFeedbackType.GestureThresholdActivate
                else HapticFeedbackType.SegmentTick
            )
        }
    }

    val flood by animateFloatAsState(if (armed) 1f else 0f, tween(140), label = "flood")
    val iconScale by animateFloatAsState(
        if (armed) 1f else 0.8f, spring(dampingRatio = 0.5f, stiffness = 600f), label = "icon",
    )

    Box(
        modifier
            .clipToBounds()
            .onSizeChanged { width = it.width }
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(actionLabel) { currentOnSwiped(); true }
                )
            }
            // The gesture lives on this box, which never moves. Put it on the moving child
            // and the drag fights its own translation.
            .draggable(
                state = dragState,
                orientation = Orientation.Horizontal,
                onDragStarted = { settling?.cancel() },
                onDragStopped = { velocity ->
                    val flickedAway = velocity < -flick && -offset > flickMinimum
                    val flickedBack = velocity > flick
                    val leave = !flickedBack && (armed || flickedAway)
                    settling = scope.launch {
                        if (leave) {
                            armed = true
                            animate(offset, -width.toFloat(), 0f, tween(170, easing = FastOutLinearInEasing)) { v, _ -> offset = v }
                            currentOnSwiped()
                        } else {
                            armed = false
                            animate(offset, 0f, velocity, spring(dampingRatio = 0.86f, stiffness = 500f)) { v, _ -> offset = v.coerceAtMost(0f) }
                        }
                    }
                },
            )
    ) {
        if (open) {
            Box(Modifier.matchParentSize().background(lerp(restColor, armedColor, flood))) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = lerp(onRestColor, onArmedColor, flood),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 24.dp)
                        .size(24.dp)
                        .graphicsLayer { scaleX = iconScale; scaleY = iconScale },
                )
            }
        }
        Box(
            Modifier.graphicsLayer {
                translationX = offset
                val r = (-offset).coerceIn(0f, 20.dp.toPx())
                shape = RoundedCornerShape(topEnd = r, bottomEnd = r)
                clip = r > 0f
            }
        ) { content() }
    }
}
```

Calling it:

| | Main list | Archived |
|---|---|---|
| `icon` | `ic_archive` | `ic_unarchive` |
| `actionLabel` | `Archive` | `Move back to threads` |
| Undo bar text | `Archived` | `Moved back to your threads` |

`restColor = surfaceContainerHighest`, `onRestColor = onSurfaceVariant`, `armedColor = primary`, `onArmedColor = onPrimary`. The row content passed in must paint its own `surfaceContainerLowest` background, or the color behind it will show through. Swiping right does nothing.

---

## 8. Screens

### 8.1 Home

Top band (home variant), list of `ThreadRow` inside `SwipeRow`, Start thread button.

- More menu: `Archived`, `Settings`.
- `LazyColumn` with `key = { it.thread.id }`. Give each `SwipeRow` `Modifier.animateItem()`, so rows slide up to close the gap when one leaves.
- **Empty state**, only once loading has finished: centered at 40% of the height, `No threads yet` in `rowName`, and 4 below it `Start one with a topic, then text whatever comes to mind.` in `rowPreview`/`onSurfaceVariant`, centered, maximum width 260. No illustration.
- Until the first database result arrives, draw nothing in the list area. Do not flash the empty state.
- Returning after sending in another thread: that thread is now first. Lazy lists hold their position by key, so the moved row lands *above* the visible area. If the list was within one row of the top, call `listState.requestScrollToItem(0)` when the first id changes.

### 8.2 New thread

The same destination and the same `ThreadScreen` composable as an open thread, in a different state. **Do not make it a separate screen.** Moving from one screen to another on first send would close and reopen the keyboard, which looks broken.

A thread with zero texts shows this header; a thread with at least one text shows the normal header.

- Top band: sub-screen variant with title `New thread`, plus a second row, 56 tall, on the same gray: `To` at x = 24 in `field`/`onSurfaceVariant`, and the topic field at **x = 72** in `field`/`onSurface`, hint `Type a topic`.
- Topic field: single line, sentence capitalization, `ImeAction.Next`, which moves focus to the composer.
- On opening from the button or shortcut: wait 200 ms for the screen transition, then focus the topic field and show the keyboard.
- Body, below the band:
  - Heading `Continue a thread` in `sectionLabel`/`onSurfaceVariant`, padding 24 horizontal, 16 top, 8 bottom.
  - Up to 20 existing threads, most recent first, in rows 56 tall: avatar 40 at x = 16, name at x = 72. As the user types a topic, keep only threads whose name contains what was typed, ignoring case. Include archived ones, with `Archived` in `rowTime` at the right.
  - If nothing matches, or there are no threads, hide the heading too.
  - Tapping one opens that thread in place of this screen. If text was already typed in the composer, carry it over, appended to that thread's draft on a new line.
- Composer at the bottom, always usable. The topic is optional.
- **First send:** the To row collapses (180 ms), the title cross-fades to the avatar and topic, the list of threads fades out, and the first bubble arrives. The keyboard stays up and focus stays in the composer.

### 8.3 Thread

Top band (thread variant), texts, composer.

- Opens at the newest text. Does not open the keyboard by itself, so the user can read first.
- Tapping the topic, or `Rename` in the menu, opens the rename dialog.
- More menu: `Rename`, `Archive` (or `Move back to threads`), `Share`, `Delete`.
- `Archive` returns to Home and shows the undo bar there.
- `Share` sends plain text through the system share sheet: the topic, a blank line, then every text on its own line, with each timestamp on its own line before the texts it covers. If the result is longer than 100,000 characters, send the last 100,000 with `(earlier texts left out)` as the second line, because the system crashes on very large shares.
- When scrolled up more than 3 texts, show a 40 circle at the bottom right, 16 from the edge and 12 above the composer: `surfaceContainerHighest`, `ic_keyboard_arrow_down`, description `Go to newest`. Tapping scrolls down smoothly.

**Structure (a sketch, not compiled). The order of these modifiers matters:**

```kotlin
Column(Modifier.fillMaxSize().background(colorScheme.surfaceContainerLowest)) {
    ThreadHeader(Modifier.background(colorScheme.surfaceContainer).statusBarsPadding())
    Box(Modifier.weight(1f).fillMaxWidth()) {
        LazyColumn(
            state = listState,
            reverseLayout = true,                       // index 0 is the newest, at the bottom
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(newestFirst, key = { it.id }) { row -> TextItem(row, Modifier.animateItem(…)) }
        }
        GoToNewest(Modifier.align(Alignment.BottomEnd))
    }
    Composer(Modifier.windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)))
}
```

- Do not wrap this in `Scaffold`. It adds its own insets and you will get a double gap above the keyboard.
- `reverseLayout = true` is what keeps the newest text pinned above the keyboard as it opens. Do not simulate it with manual scrolling.
- Put the timestamp, its spacing and the bubble in **one** lazy item. Separate items for timestamps make the arrival animation jump.

**Keeping the newest text in view.** With keys and `reverseLayout`, a new item at index 0 is inserted *below* what is on screen and stays hidden. When the newest id increases, and either the list was at the bottom or the user just pressed Send, call `listState.requestScrollToItem(0)` from a `SideEffect`, so it takes effect in the same frame. Do not use `animateScrollToItem` for this: it fights the arrival animation.

### 8.4 Archived

Sub-screen band titled `Archived`, then the same `ThreadRow` list, sorted by when each was archived, newest first. Swiping left moves a thread back. Tapping opens it normally. Empty state: `Nothing archived`, and below it `Swipe a thread left when you're done with it.`

### 8.5 Search

- Band: back button at x = 4; search field at x = 72 in `field` style, hint `Search topics and texts`; a clear button when not empty. The field is focused with the keyboard open on arrival.
- Search as the user types, 150 ms after the last keystroke, from the first character.
- Results: heading `Threads`, up to 5 matching topics, as 56-tall rows. Heading `Texts`, up to 200 matches, as `ThreadRow`-shaped rows: avatar, topic, time of that text, and the text as the preview.
- Center the match in the preview: if it starts after character 30, begin the preview 20 characters before it with a leading `…`. Show the matched part in weight 500 `onSurface`.
- Tapping a text opens its thread scrolled so that text is roughly centered, and the bubble fades to 55% and back twice over 700 ms.
- No results: `Nothing matches "airprot"` in `rowPreview`, centered at 40% height. Blank field: show nothing.

### 8.6 Settings

Rows with 24 horizontal and 16 vertical padding. Name in `rowName`, description in `rowPreview`/`onSurfaceVariant`.

| Row | Description | Control |
|---|---|---|
| Enter key sends | When off, Enter starts a new line | Switch, default off |
| Use phone colors | Follow the color palette set on your phone | Switch, default off |
| *hairline* | | |
| Save a backup file | Every thread and text, archived ones included | Opens the file picker |
| Restore from a backup file | Adds what's missing. Never deletes anything | Opens the file picker |
| *hairline* | | |
| *(plain text)* | Your texts stay on this phone. Aside has no internet access. If Android backup is on, your Google account keeps a copy too. | |
| *(plain text)* | Aside 1.0.42 | from `BuildConfig.VERSION_NAME` |

The whole row toggles its switch, not just the switch.

Results appear in the undo bar without an action: `Backup saved`, `Added 3 threads and 41 texts`, `Everything in that backup is already here`, `That file isn't an Aside backup`, `Couldn't save the backup`. Write `1 thread` and `1 text` in the singular.

---

## 9. Motion and touch

Motion shows what changed and then gets out of the way. Nothing moves unless the user did something.

| Moment | Exactly this |
|---|---|
| Open a screen | New screen slides in from +30 dp and fades in: 300 ms, `CubicBezierEasing(0.2f, 0f, 0f, 1f)`; the fade starts after 60 ms and takes 180 ms. The old screen slides to −30 dp and fades out in 90 ms |
| Go back | The mirror image. Set it through `popEnterTransition` and `popExitTransition`, so the back gesture preview follows the finger |
| New bubble | Scale 0.85 → 1, fade 0 → 1, rise 16 dp → 0, from its bottom-right corner (`TransformOrigin(1f, 1f)`). Spring, damping 0.8, stiffness 450 |
| Bubbles above it | `animateItem(fadeInSpec = null, placementSpec = spring(0.9f, 500f), fadeOutSpec = tween(120))` |
| Corner change as a group grows | Animate the bottom-right radius 20 → 4 over 150 ms |
| Send button turning on | Color 150 ms |
| Time under a bubble | Expand and fade, 150 ms |
| Row leaving | In `SwipeRow`; rows below close the gap with a spring, damping 1.0, stiffness 500 |
| Start thread button | Material's built-in expand and collapse |
| Header changing on first send | To row collapses 180 ms, title cross-fades 180 ms |
| Theme change | None |

**The new-bubble animation runs once.** Remember the newest id when the thread first loads. Animate a row only if its id is larger than that, it is the newest, and its id is not in a `played` set held by the screen; add it when it starts. Without the `played` set, scrolling up and back down replays it.

**Haptics**, through `LocalHapticFeedback`:

| Moment | Type |
|---|---|
| Send | `HapticFeedbackType.ContextClick` |
| Swipe passes the threshold | `GestureThresholdActivate` (in `SwipeRow`) |
| Swipe drops back below it | `SegmentTick` (in `SwipeRow`) |
| Long-press | `LongPress` |

No sounds. If the phone's animations are turned off (`Settings.Global.ANIMATOR_DURATION_SCALE` is 0), Compose already skips durations. Do not add your own handling.

---

## 10. Behavior that must be right

### 10.1 Drafts

- Each thread keeps its own unsent text in `threads.draft`.
- Save 400 ms after the last keystroke, using `collectLatest { delay(400); save(it) }` on `snapshotFlow { state.text.toString() }`.
- Also save immediately on `ON_STOP` and when leaving the screen. Run that save in an **application-wide** scope. `viewModelScope` is cancelled as the screen closes, and the last words would be lost.
- When a thread opens, fill the composer from the draft **once**. Do not keep observing the draft, or typing will fight the database.
- Sending clears the field first, then writes. If the write throws, put the text back and show `Couldn't save that. Your text is back in the box.`

### 10.2 When a new thread becomes real

- Opening New thread creates nothing in the database.
- The row is created the first time one of these happens: a send; the screen is left with a non-blank topic or text; or the app is stopped with a non-blank topic or text.
- All of those call one function, `ensureThread()`, guarded by a `Mutex`. Without the lock, a send and an `ON_STOP` arriving together create two threads.
- Keep the topic and composer text in `SavedStateHandle` too, so they survive the app being killed in the background.
- On leaving, if a thread has no texts, a blank topic and a blank draft, delete the row.

### 10.3 Everything else

| Situation | Do this |
|---|---|
| Send pressed twice quickly | The first press empties the field at once, so the second finds nothing to send |
| Very long text | Allowed. The bubble grows. No limit |
| Topic pasted with line breaks | Replace line breaks with spaces |
| Two threads with the same topic | Allowed |
| Every text in a thread deleted | The New thread header returns, with the topic filled in |
| Phone's clock moves backwards | `send` keeps order correct. Nothing else to do |
| Time zone changes | Times recompute on resume |
| Thread deleted while open | Return to Home |
| Font size at 130% | Rows grow, nothing overlaps or gets cut off |
| Keyboard open, back pressed | Closes the keyboard first, then leaves |
| Opened from the shortcut while running | `onNewIntent` navigates to a fresh New thread, saving what was on screen |

### 10.4 Launcher shortcut

`res/xml/shortcuts.xml`: one static shortcut, short label `New thread`, icon `ic_start_thread` on a plain background, an explicit intent to `MainActivity` with action `app.aside.NEW_THREAD`. The debug build has a different package name, so give it its own copy in `src/debug/res/xml/shortcuts.xml`. The class name stays `app.aside.MainActivity` in both.

---

## 11. Accessibility

- Touch targets at least 48 × 48.
- Every icon button has a content description: `Search`, `More options`, `Back`, `Send`, `Save`, `Clear`, `Go to newest`, `Cancel editing`.
- A thread row reads as one item: topic, preview, time.
- `SwipeRow` already offers its action to TalkBack. Keep that.
- A bubble reads its text and then its time, and exposes Copy, Edit and Delete as custom actions.
- The undo bar is a live region (`LiveRegionMode.Polite`).
- All text pairs in 6.1 were checked and are at least 4.9:1.

---

## 12. Where you are likely to go wrong

This list exists because these are the usual failures. Read it before Phase 1 and again before you call the app finished.

**Look**

1. **Bold names in the list.** They are weight 400.
2. **Two-line previews.** One line. Always.
3. **Cards, dividers, tinted rows, extra shadows.** None of them.
4. **Material defaults leaking in**: purple, letter spacing, tinted dialogs, `TopAppBar` scroll colors.
5. **Title not lined up with the names.** Both start at x = 72. Check it in a screenshot.
6. **"Improving" the design** with gradients, emoji, taglines, illustrations or a bigger header. Do not.
7. **Showing raw hex values in screens.** Dark mode then breaks in one place nobody checks.

**Compose**

8. **Drag offset updated with `scope.launch { animatable.snapTo(...) }`.** Several drag events arrive per frame, each launch reads an old value, and the row lags the finger. `SwipeRow` uses a plain float state for this reason.
9. **Reading fast-changing state during composition** (scroll offset, drag offset). Read it inside `graphicsLayer { }` or `derivedStateOf`.
10. **Double insets.** `imePadding()` plus `navigationBarsPadding()` plus `Scaffold` leaves a gap above the keyboard. Use the single `union` in 8.3.
11. **`LazyColumn` without keys**, or with the index as key. Undo and animations break.
12. **Creating formatters, regexes or lists inside a row composable** on every recomposition. Do it in the ViewModel.
13. **`collectAsState` instead of `collectAsStateWithLifecycle`.**
14. **Calling experimental APIs from memory.** If a parameter does not exist, look at the source jar in `~/.gradle/caches`. Do not guess a second time.

**Data**

15. **Two sources of truth**: a mutable list in the ViewModel *and* a database flow.
16. **Database work on the main thread**, or `allowMainThreadQueries()`. Use `suspend` functions.
17. **`fallbackToDestructiveMigration()`.** Never. It erases the user's thoughts on an update. If the schema ever changes, write a migration and a test for it.
18. **Losing the last half-second of typing** because the save ran in a scope that was cancelled (10.1).

**Build and release**

19. **Applying the Kotlin Android plugin with AGP 9** (3.3).
20. **Signing with a debug key, or generating a key during CI.** Each release would then have a different signature, Android would refuse the update, and the only way forward would be to uninstall, **which deletes every thought the user has saved**. This is the worst mistake available to you. Section 14 prevents it.
21. **Committing the keystore or printing its password.** The repo is public.
22. **Missing `gradle-wrapper.jar`, or `gradlew` not executable** (`git update-index --chmod=+x gradlew`).
23. **Declaring victory because the debug build compiled.** Look at screenshots. Install the release APK.

---

## 13. Testing, and seeing your own work

You probably cannot hold the phone. So make the app show itself to you.

### 13.1 Tests to write

- `TimelineTest`: everything in 5.2.
- `RepositoryTest` (Robolectric, in-memory Room): order after sends; archive then undo restores the same position; sending into an archived thread brings it back; deleting the newest text moves `updatedAt` back; undoing that restores it; color rotation 0…7 then 0; searching `100%` and `_` treats them as plain characters.
- `BackupTest`: save then restore into an empty database gives identical data; restoring twice adds nothing; restoring over existing data deletes nothing; a random JSON file is refused.
- `ThreadFlowTest` (Compose + Robolectric, real `MainActivity`): start thread → type topic → send two texts → back → the row is there with the right preview → archive → undo → open → draft survives leaving and returning.
- `ScreenshotTest`: below.

`src/test/resources/robolectric.properties`

```properties
sdk=35
qualifiers=w360dp-h780dp-xxhdpi
graphicsMode=NATIVE
application=app.aside.TestApp
```

Make `AsideApp` an `open class` with `open val container`. `TestApp` extends it and overrides the container with an in-memory database and a fixed clock. `MainActivity` then works unchanged in tests, and tests never share state.

### 13.2 Screenshots

Run with `@RunWith(RobolectricTestRunner::class)`. Capture with `composeRule.onRoot().captureRoboImage("build/shots/home-light.png")`, imported from `com.github.takahirom.roborazzi`. The Roborazzi *Gradle plugin* is deliberately not used; the system property in `app/build.gradle.kts` turns recording on.

Capture these, in light and dark (dark uses the qualifier `w360dp-h780dp-night-xxhdpi`):

`home`, `home-empty`, `home-swipe-armed`, `thread`, `thread-typing`, `thread-menu`, `thread-editing`, `new-thread`, `new-thread-matches`, `archived`, `search-results`, `settings`, `delete-dialog`, and `home` and `thread` at font scale 1.3.

Use this data so your screenshots can be compared with the design. Now = Friday, Dec 25, 2026, 9:41 AM, New York.

| # | Topic | Color | Newest text | Time shown |
|---|---|---|---|---|
| 1 | Why do I like airports so much | 0 | ok but maybe it's the only place where waiting counts as doing something | 39 min |
| 2 | Quit in March? | 1 | what would I regret more in 5 years, honestly | 8:15 AM |
| 3 | Garden along the back fence | 2 | beans need something to climb. the old ladder? | Thu |
| 4 | Names for the band | 3 | Late Checkout | Thu |
| 5 | Mom's 60th | 4 | not a party. a long lunch, 8 people max | Mon |
| 6 | Is the app idea any good | 5 | the switching between topics is the whole point | Dec 18 |
| 7 | Letter to J | 6 | *(draft)* I keep starting this in the middle | Dec 11 |
| 8 | Things I'd tell a new hire | 7 | nobody reads the doc. say it out loud | Dec 2 |

Thread 1: Dec 4, 3:42 PM "why do I like airports so much", 3:43 "I don't even like flying", 3:43 "nobody expects anything from you there"; 5:51 PM "you're allowed to just sit"; today 8:56 AM "thought about this again in the dentist's waiting room. hated it there. so it's not the waiting"; 9:02 AM, the newest text above.

### 13.3 Then actually look

Open every PNG. For each one, check against this list and write the result in `NOTES.md`:

- [ ] The title and all names start on the same vertical line, x = 72 dp
- [ ] All rows are the same height
- [ ] Names look regular, not bold
- [ ] The top band is gray and reaches the very top of the screen
- [ ] Previews are one line
- [ ] Multi-line bubbles have equal space on their left and right
- [ ] Joined bubbles have small corners on the right, large on the left
- [ ] Timestamps are centered, bubbles are at the right
- [ ] Nothing is purple
- [ ] In dark mode, no white rectangles anywhere
- [ ] At font scale 1.3, nothing is cut off or overlapping

If you can view images, look at them. If you cannot, measure them with a script: sample pixel colors at known positions, and find the left edge of the text in each row.

### 13.4 Real-device check without a device

Robolectric does not show the keyboard, real fonts or gestures. `device-check.yml` runs the app on a GitHub-hosted emulator set to the S23's exact size, drives it, and uploads real screenshots. Trigger it by pushing to a branch named `device-check`, then `gh run download`.

---

## 14. GitHub, signing and releases

### 14.1 Create the repo

```bash
gh auth status                      # confirm it is logged in; look for the 'workflow' scope
gh auth setup-git
git init -b main
# first commit: README.md, NOTES.md, .gitignore only
gh repo create aside --public --source=. --push
git switch -c build
```

Do all work on `build`. `main` publishes a release on every push, so nothing reaches `main` until Phase 7.

If a push is refused with a message about the `workflow` scope, the login is not allowed to add workflow files. Ask the user to run `gh auth refresh -h github.com -s workflow`, and wait. Do not work around it.

### 14.2 The signing key. Do this exactly once, ever

First check that no key exists: `gh secret list`. If `ASIDE_KEYSTORE_BASE64` is there, **stop: never replace it.**

Save this as a script outside the repo and run it from the repo root. *The key commands were run and tested; the `gh` lines were not.*

```bash
umask 077
mkdir -p ~/aside-signing-key
[ -e ~/aside-signing-key/aside.p12 ] && { echo "Key already exists. Stop."; exit 1; }
openssl rand -hex 24 > ~/aside-signing-key/password.txt
PW=$(cat ~/aside-signing-key/password.txt)
keytool -genkeypair -storetype PKCS12 -keystore ~/aside-signing-key/aside.p12 -alias aside \
  -keyalg RSA -keysize 4096 -validity 20000 -storepass "$PW" -keypass "$PW" -dname "CN=Aside"

base64 -w0 ~/aside-signing-key/aside.p12 | gh secret set ASIDE_KEYSTORE_BASE64
printf '%s' "$PW" | gh secret set ASIDE_KEYSTORE_PASSWORD

# The public fingerprint is safe to commit. CI refuses to publish an APK that does not match it.
keytool -exportcert -keystore ~/aside-signing-key/aside.p12 -storepass "$PW" -alias aside \
  | sha256sum | awk '{print $1}' > signing-cert-sha256.txt
```

On macOS use `base64 -i file` and `shasum -a 256`. Never print the password, never commit anything from `~/aside-signing-key`, and tell the user in your final report to copy that folder somewhere safe. GitHub never shows a secret again after it is saved, so that folder is the only copy.

### 14.3 Versions

`versionCode` is the number of commits on `main`, and the name is `1.0.<that number>`. It only ever goes up, which Android requires. **Never force-push or rewrite `main`**, because that can lower the count and Android would then refuse the update.

### 14.4 Workflows (VERBATIM)

*All three pass `actionlint`. They have not been run on GitHub.*

`.github/workflows/check.yml` runs on every branch except `main`.

```yaml
name: Check

on:
  push:
    branches-ignore: [main, device-check]
  pull_request:

permissions:
  contents: read

concurrency:
  group: check-${{ github.ref }}
  cancel-in-progress: true

jobs:
  check:
    runs-on: ubuntu-24.04
    timeout-minutes: 30
    steps:
      - uses: actions/checkout@v7
      - uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: 21
          cache: gradle
      - run: ./gradlew --no-daemon testDebugUnitTest assembleDebug
      - name: Keep the screenshots
        if: always()
        uses: actions/upload-artifact@v7
        with:
          name: screenshots
          path: app/build/shots/
          if-no-files-found: warn
      - name: Keep the test reports
        if: failure()
        uses: actions/upload-artifact@v7
        with:
          name: test-reports
          path: app/build/reports/
```

`.github/workflows/release.yml` runs on `main`.

```yaml
name: Release

on:
  push:
    branches: [main]
    paths-ignore:
      - "**.md"
      - "docs/**"
  workflow_dispatch:

permissions:
  contents: write

concurrency:
  group: release
  cancel-in-progress: false

jobs:
  release:
    runs-on: ubuntu-24.04
    timeout-minutes: 30
    steps:
      - uses: actions/checkout@v7
        with:
          fetch-depth: 0   # the version number is the commit count, so full history is required

      - uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: 21
          cache: gradle

      - name: Work out the version
        run: |
          count=$(git rev-list --count HEAD)
          {
            echo "VERSION_CODE=$count"
            echo "VERSION_NAME=1.0.$count"
          } >> "$GITHUB_ENV"

      - name: Unpack the signing key
        env:
          KEYSTORE_BASE64: ${{ secrets.ASIDE_KEYSTORE_BASE64 }}
        run: |
          if [ -z "$KEYSTORE_BASE64" ]; then
            echo "::error::Secret ASIDE_KEYSTORE_BASE64 is missing. Do not generate a new key here."
            exit 1
          fi
          printf '%s' "$KEYSTORE_BASE64" | base64 -d > "$RUNNER_TEMP/aside.p12"

      - name: Test and build
        env:
          KEYSTORE_PATH: ${{ runner.temp }}/aside.p12
          KEYSTORE_PASSWORD: ${{ secrets.ASIDE_KEYSTORE_PASSWORD }}
        run: ./gradlew --no-daemon testDebugUnitTest assembleRelease

      - name: Refuse to ship an APK signed with the wrong key
        run: |
          apk="aside-v$VERSION_NAME.apk"
          cp app/build/outputs/apk/release/app-release.apk "$apk"
          tool=$(find "$ANDROID_HOME/build-tools" -name apksigner | sort -V | tail -1)
          actual=$("$tool" verify --print-certs "$apk" | grep -m1 'certificate SHA-256 digest' | awk '{print $NF}')
          expected=$(tr -d '[:space:]' < signing-cert-sha256.txt)
          echo "expected $expected"
          echo "actual   $actual"
          [ -n "$actual" ] && [ "$actual" = "$expected" ]

      - name: Publish the release
        env:
          GH_TOKEN: ${{ github.token }}
        run: |
          tag="v$VERSION_NAME"
          apk="aside-$tag.apk"
          previous=$(git describe --tags --abbrev=0 2>/dev/null || true)
          git log --no-merges --pretty='- %s' "${previous:+$previous..}HEAD" | head -40 > notes.md
          if gh release view "$tag" > /dev/null 2>&1; then
            gh release upload "$tag" "$apk" --clobber
          else
            gh release create "$tag" "$apk" --title "Aside $VERSION_NAME" --notes-file notes.md --target "$GITHUB_SHA" --latest
          fi

      - name: Remove the signing key
        if: always()
        run: rm -f "$RUNNER_TEMP/aside.p12"
```

`.github/workflows/device-check.yml`

```yaml
name: Device check

on:
  workflow_dispatch:
  push:
    branches: [device-check]

permissions:
  contents: read

jobs:
  emulator:
    runs-on: ubuntu-24.04
    timeout-minutes: 45
    steps:
      - uses: actions/checkout@v7
      - uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: 21
          cache: gradle
      - run: ./gradlew --no-daemon assembleDebug
      - name: Allow hardware acceleration
        run: |
          echo 'KERNEL=="kvm", GROUP="kvm", MODE="0666", OPTIONS+="static_node=kvm"' | sudo tee /etc/udev/rules.d/99-kvm4all.rules
          sudo udevadm control --reload-rules
          sudo udevadm trigger --name-match=kvm
      - uses: ReactiveCircus/android-emulator-runner@v2
        with:
          api-level: 35
          target: google_apis
          arch: x86_64
          profile: pixel_6
          disable-animations: false
          script: python3 scripts/device_check.py
      - uses: actions/upload-artifact@v7
        if: always()
        with:
          name: device-shots
          path: device-shots/
```

`scripts/device_check.py` (its screen-reading function was tested; the rest needs an emulator)

```python
"""Drives the debug build on an emulator shaped like a Galaxy S23 and saves screenshots."""
import pathlib
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = "app.aside.thoughts.debug"
OUT = pathlib.Path("device-shots")
OUT.mkdir(exist_ok=True)


def adb(*args, binary=False):
    done = subprocess.run(["adb", *args], capture_output=True, timeout=60)
    return done.stdout if binary else done.stdout.decode(errors="replace")


def shot(name):
    time.sleep(1.2)
    (OUT / f"{name}.png").write_bytes(adb("exec-out", "screencap", "-p", binary=True))


def center_of(dump, label):
    for node in ET.fromstring(dump).iter("node"):
        if label in (node.get("text"), node.get("content-desc")):
            x1, y1, x2, y2 = map(int, re.findall(r"-?\d+", node.get("bounds")))
            return (x1 + x2) // 2, (y1 + y2) // 2
    return None


def find(label, tries=8):
    for _ in range(tries):
        adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
        dump = adb("shell", "cat", "/sdcard/ui.xml")
        if dump.startswith("<?xml"):
            spot = center_of(dump, label)
            if spot:
                return spot
        time.sleep(1)
    shot("FAILED-looking-for-" + re.sub(r"\W+", "-", label))
    sys.exit(f"Could not find '{label}' on screen")


def tap(label):
    x, y = find(label)
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(0.8)


def type_text(text):
    adb("shell", "input", "text", text.replace(" ", "%s"))
    time.sleep(0.6)


adb("shell", "wm", "size", "1080x2340")
adb("shell", "wm", "density", "480")
adb("install", "-r", "app/build/outputs/apk/debug/app-debug.apk")
adb("logcat", "-c")
adb("shell", "am", "start", "-W", "-n", f"{PKG}/app.aside.MainActivity")
shot("01-empty")

tap("Start thread")
type_text("Airports")
shot("02-new-thread")
adb("shell", "input", "keyevent", "61")  # Tab: topic field to text field
for number, line in enumerate(["why do I like airports", "nobody expects anything from you there"]):
    type_text(line)
    tap("Send")
shot("03-thread-keyboard-up")

adb("shell", "input", "keyevent", "4")
adb("shell", "input", "keyevent", "4")
shot("04-list")

x, y = find("Airports")
adb("shell", "input", "swipe", "900", str(y), "150", str(y), "250")
shot("05-archived-with-undo")
tap("Undo")
shot("06-undone")
find("Airports")

adb("shell", "cmd", "uimode", "night", "yes")
shot("07-list-dark")
tap("Airports")
shot("08-thread-dark")

crashes = adb("logcat", "-d", "AndroidRuntime:E", "*:S")
(OUT / "crashes.txt").write_text(crashes)
if "FATAL EXCEPTION" in crashes:
    sys.exit(crashes)
print("Device check passed")
```

### 14.5 If you cannot build locally

Install JDK 21 and the Android command-line tools (the current link is on `developer.android.com/studio`, under "Command line tools only"), then:

```bash
sdkmanager "platform-tools" "platforms;android-37.0" "build-tools;36.0.0"
yes | sdkmanager --licenses
```

If that is impossible in your environment, use GitHub as your compiler: push to `build`, `gh run watch --exit-status`, read failures with `gh run view --log-failed`, and fetch screenshots with `gh run download`. Slower, but complete.

To create the wrapper without Gradle installed, download `https://services.gradle.org/distributions/gradle-9.6.0-bin.zip`, unzip it outside the repo, and run its `bin/gradle wrapper --gradle-version 9.6.0`.

---

## 15. Build order

Finish each phase, pass its gate, commit, update `NOTES.md`, then go on.

| Phase | Do | Gate |
|---|---|---|
| **0. Setup** | Check tools, create the repo and `build` branch, start `NOTES.md` | `gh repo view` works, first push succeeded |
| **1. Skeleton** | Gradle files, wrapper, manifest, an activity showing the word "Aside", `check.yml` | `assembleDebug` succeeds **and** the Check workflow is green. Do not write features before this |
| **2. Logic and data** | `Timeline.kt`, `Data.kt`, repository, settings, backup, their tests | All unit tests pass |
| **3. Look** | Assets, theme, type, avatar, top band, thread row, bubble, composer. Show each in a screenshot test with the sample data | You looked at the images against 13.3 |
| **4. Screens** | Navigation, Home, Thread and New thread, Archived | `ThreadFlowTest` passes |
| **5. Gestures and motion** | `SwipeRow`, undo bar, menus, dialogs, section 9 | Swipe, undo and re-swipe work in a test |
| **6. The rest** | Search, Settings, backup screens, shortcut, accessibility | All tests pass, all screenshots checked |
| **7. Release** | Signing key, `release.yml`, `device-check`, README, merge `build` into `main` | A release exists with an APK, and the fingerprint check passed |
| **8. Verify the release** | Download the APK from the release page, run the checks in section 16 | Section 16 complete |

Commit in small steps with plain messages that say what changed for the user. They become the release notes.

---

## 16. Final acceptance

Do not report the work as finished until every line is true. If one cannot be checked, say so instead of ticking it.

**Release**
- [ ] `gh release view` shows a release with one APK attached
- [ ] `apksigner verify --print-certs` on the *downloaded* APK matches `signing-cert-sha256.txt`
- [ ] `aapt2 dump badging` shows package `app.aside.thoughts`, minSdk 33, and no `INTERNET` permission
- [ ] A second push to `main` produced a second release with a higher version code and the same signature
- [ ] No key, password or personal text anywhere in the Git history

**Use**
- [ ] Start thread, type a topic, press Next, send five texts without the keyboard ever closing
- [ ] Leave with half a sentence typed, force-stop the app, reopen: the half sentence is there
- [ ] Swipe a thread away, undo, swipe it again
- [ ] Find it in Archived, bring it back
- [ ] Send into an archived thread: it returns to the main list
- [ ] Search finds a word in an archived thread and jumps to it
- [ ] Save a backup, delete a thread, restore: the thread is back
- [ ] The back gesture previews the previous screen smoothly
- [ ] Dark mode: no flash of white on launch

**Look**
- [ ] The 13.3 list passes on the emulator screenshots, not only on Robolectric's

---

## 17. README to write

Short and for the user, not for developers. In this order:

1. One sentence saying what Aside is, and one screenshot (`docs/home.png`, from the sample data).
2. **Install on a Galaxy S23**
   1. Open the repo's Releases page on the phone and download the `.apk`.
   2. Samsung blocks apps from outside its stores while Auto Blocker is on. Turn it off in Settings → Security and privacy → Auto Blocker. Turn it back on afterwards if you like, but it has to be off again for each update.
   3. Open the file, and allow the browser to install unknown apps when asked.
   4. In some countries, and in more from 2027, Android asks for a one-time setup before it installs apps from developers who have not registered with Google. If that appears, follow it once.
3. **Update:** download the newer APK and open it. Texts are kept. Do not uninstall first, because that deletes them.
4. **Back up:** Settings → Save a backup file.
5. **Privacy:** no internet permission; where the data lives.
6. **Build it yourself:** three lines.
7. Credits: Google Sans (SIL OFL 1.1) and Material Symbols (Apache 2.0), texts in `licenses/`.

Do not add a project license. That is the user's choice, so mention it in your report.

---

## 18. Your final report to the user

Keep it under 200 words, in plain language:

- The link to the latest release
- That `~/aside-signing-key` must be copied somewhere safe, and why: without it no future version can update the app
- Anything in section 16 you could not check
- Anything you changed from this document, and why
- That the repo has no license yet

Nothing else. Do not describe the architecture.

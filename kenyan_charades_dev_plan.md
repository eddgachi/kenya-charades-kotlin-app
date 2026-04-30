# Kenyan Charades – Development Plan
## Kotlin + Jetpack Compose · Android · MVVM + Clean Architecture

---

## How to Read This Document

Each phase is self-contained. Every task has an acceptance criterion — a concrete, testable statement of "done". Dependencies are called out explicitly so you never start a task on a broken foundation. Estimated hours are honest single-developer estimates on a mid-range machine.

**Total estimated duration: 8 weeks (solo developer, ~6 focused hours/day)**

---

## Phase 0 — Environment & Project Foundation
**Duration: Day 1–2 | ~10 hours**

This phase produces a running app skeleton with zero features but a fully wired dependency graph, navigation shell, and CI-ready structure. Nothing else gets built until this is solid.

---

### 0.1 — Android Studio & SDK Setup

**Tasks:**
- Install Android Studio Hedgehog (2023.1.1) or later
- Install SDK API 26 (min), API 34 (target), API 35 (compile)
- Install emulator image: Pixel 6 API 34 (primary dev device)
- Configure AVD with RAM 2048MB, storage 8GB
- Verify ADB works on a real device (Tecno/Samsung preferred for local testing)

**Version pins (add to `libs.versions.toml`):**
```toml
[versions]
agp = "8.5.2"
kotlin = "2.0.21"
ksp = "2.0.21-1.0.26"
compose-bom = "2024.09.00"
hilt = "2.51.1"
room = "2.6.1"
lifecycle = "2.8.6"
navigation = "2.8.1"
coroutines = "1.8.1"
datastore = "1.1.1"
lottie-compose = "6.4.1"
```

**Acceptance criterion:** `./gradlew build` passes. App installs and shows a blank white screen on emulator.

---

### 0.2 — Project Structure (Package Layout)

Create the following package tree under `com.yourname.kenyanchards`:

```
app/
└── src/main/
    ├── java/com/yourname/kenyanchards/
    │   ├── MainActivity.kt
    │   ├── CharadesApplication.kt
    │   ├── di/
    │   │   ├── AppModule.kt
    │   │   ├── DatabaseModule.kt
    │   │   └── SensorModule.kt
    │   ├── data/
    │   │   ├── local/
    │   │   │   ├── AppDatabase.kt
    │   │   │   ├── dao/
    │   │   │   │   ├── WordDao.kt
    │   │   │   │   ├── MatchDao.kt
    │   │   │   │   └── RoundRecordDao.kt
    │   │   │   └── entity/
    │   │   │       ├── WordEntity.kt
    │   │   │       ├── MatchEntity.kt
    │   │   │       └── RoundRecordEntity.kt
    │   │   ├── repository/
    │   │   │   ├── WordRepositoryImpl.kt
    │   │   │   ├── MatchRepositoryImpl.kt
    │   │   │   └── SettingsRepositoryImpl.kt
    │   │   └── seeder/
    │   │       └── WordSeeder.kt
    │   ├── domain/
    │   │   ├── model/
    │   │   │   ├── Word.kt
    │   │   │   ├── Team.kt
    │   │   │   ├── Match.kt
    │   │   │   ├── RoundRecord.kt
    │   │   │   └── GameSettings.kt
    │   │   ├── repository/
    │   │   │   ├── WordRepository.kt
    │   │   │   ├── MatchRepository.kt
    │   │   │   └── SettingsRepository.kt
    │   │   └── usecase/
    │   │       ├── BuildRoundQueueUseCase.kt
    │   │       ├── SaveRoundRecordUseCase.kt
    │   │       ├── GetMatchHistoryUseCase.kt
    │   │       └── CheckWinConditionUseCase.kt
    │   ├── sensor/
    │   │   ├── TiltDetector.kt
    │   │   ├── TiltDetectorImpl.kt
    │   │   └── TiltGesture.kt
    │   ├── ui/
    │   │   ├── theme/
    │   │   │   ├── Color.kt
    │   │   │   ├── Type.kt
    │   │   │   ├── Theme.kt
    │   │   │   └── Shape.kt
    │   │   ├── navigation/
    │   │   │   ├── NavGraph.kt
    │   │   │   └── Screen.kt
    │   │   ├── home/
    │   │   ├── teamsetup/
    │   │   ├── difficulty/
    │   │   ├── matchdashboard/
    │   │   ├── categoryselect/
    │   │   ├── preround/
    │   │   ├── roundgame/
    │   │   ├── roundsummary/
    │   │   ├── steal/
    │   │   ├── winner/
    │   │   ├── history/
    │   │   ├── customwords/
    │   │   ├── settings/
    │   │   └── tutorial/
    │   └── util/
    │       ├── TimerFactory.kt
    │       └── SoundManager.kt
    └── assets/
        └── kenyan_words.json
```

**Acceptance criterion:** Package tree exists. All files are empty stubs (no red errors in IDE).

---

### 0.3 — Gradle & Dependency Configuration

**`build.gradle.kts` (app):**
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    compileSdk = 35
    defaultConfig {
        applicationId = "com.yourname.kenyanchards"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Compose BOM
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.animation)
    debugImplementation(libs.compose.ui.tooling)

    // Lifecycle + ViewModel
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)

    // Navigation
    implementation(libs.navigation.compose)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // DataStore
    implementation(libs.datastore.preferences)

    // Coroutines
    implementation(libs.coroutines.android)

    // Lottie
    implementation(libs.lottie.compose)

    // Gson (JSON seed parsing)
    implementation(libs.gson)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.turbine)
    androidTestImplementation(libs.compose.ui.test.junit4)
}
```

**Acceptance criterion:** `./gradlew assembleDebug` succeeds with zero warnings about version conflicts.

---

### 0.4 — Application Class & Hilt Bootstrap

```kotlin
// CharadesApplication.kt
@HiltAndroidApp
class CharadesApplication : Application()

// MainActivity.kt
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KenyanCharadesTheme {
                CharadesNavGraph()
            }
        }
    }
}
```

**Acceptance criterion:** App launches, Hilt compiles, no `@HiltAndroidApp` runtime crash.

---

### 0.5 — Design System (Theme)

Implement the full design system from the PRD palette.

**`Color.kt`:**
```kotlin
object CharadesColors {
    val MidnightBase    = Color(0xFF111111)
    val DarkSurface     = Color(0xFF1C1917)
    val OffWhite        = Color(0xFFFAFAF8)
    val KenyaRed        = Color(0xFFBF0000)
    val HotRed          = Color(0xFFFF2B2B)
    val RedTint         = Color(0xFFFFEEEE)
    val KenyaGreen      = Color(0xFF006B3C)
    val CorrectGreen    = Color(0xFF00A857)
    val GreenTint       = Color(0xFFE6F9EF)
    val ShillingGold    = Color(0xFFF5A623)
    val GoldTint        = Color(0xFFFFF3DC)
    val SkyBlue         = Color(0xFF4A90D9)
}
```

**`Type.kt`:** Register Bungee (display) + DM Sans (body) via `downloadable fonts` or bundled TTFs in `res/font/`.

**Acceptance criterion:** A `@Preview` of a red button with Bungee text renders correctly in Android Studio.

---

### 0.6 — Navigation Shell

```kotlin
sealed class Screen(val route: String) {
    object Home           : Screen("home")
    object TeamSetup      : Screen("team_setup")
    object Difficulty     : Screen("difficulty")
    object MatchDashboard : Screen("match_dashboard")
    object CategorySelect : Screen("category_select")
    object PreRound       : Screen("pre_round")
    object RoundGame      : Screen("round_game")
    object RoundSummary   : Screen("round_summary")
    object Winner         : Screen("winner")
    object History        : Screen("history")
    object CustomWords    : Screen("custom_words")
    object Settings       : Screen("settings")
    object Tutorial       : Screen("tutorial")
}
```

Wire all routes with empty `Composable` placeholders. Test that navigation calls don't crash.

**Acceptance criterion:** Tapping a button on HomeScreen navigates to TeamSetup stub without crash. Back press works.

---

## Phase 1 — Data Layer
**Duration: Day 3–4 | ~12 hours**

Before any UI, the data foundation must be complete and tested in isolation.

---

### 1.1 — Domain Models

```kotlin
// Word.kt
data class Word(
    val id: Int = 0,
    val text: String,
    val category: String,
    val pack: WordPack,            // KENYA_CORE, CLASSIC, CUSTOM
    val difficulty: Difficulty,    // EASY, MEDIUM, HARD
    val wordCount: Int = 1,
    val isCustom: Boolean = false,
    val timesPlayed: Int = 0,
    val timesCorrect: Int = 0
)

// Team.kt
data class Team(
    val id: Int,
    val name: String,
    val colour: TeamColour,
    val totalScore: Int = 0
)

// RoundScore.kt
data class RoundScore(
    val correct: Int = 0,
    val wrong: Int = 0,
    val skipped: Int = 0,
    val nearHits: Int = 0,
    val longestStreak: Int = 0,
    val currentStreak: Int = 0,
    val wordsAttempted: List<WordAttempt> = emptyList()
) {
    val pointsEarned get() = correct
}

data class WordAttempt(val word: Word, val outcome: WordOutcome)
enum class WordOutcome { CORRECT, WRONG, SKIPPED, NEAR_HIT }
enum class Difficulty { EASY, MEDIUM, HARD }
enum class WordPack { KENYA_CORE, CLASSIC, CUSTOM }
enum class GameMode { TARGET, ROUNDS, TIMED }
```

**Acceptance criterion:** All domain models compile with no Room annotations (pure Kotlin).

---

### 1.2 — Room Entities & DAOs

```kotlin
// WordEntity.kt
@Entity(
    tableName = "words",
    indices = [Index(value = ["text", "category"], unique = true)]
)
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val category: String,
    val pack: String,
    val difficulty: String,
    val wordCount: Int,
    val isCustom: Boolean = false,
    val timesPlayed: Int = 0,
    val timesCorrect: Int = 0
)

// WordDao.kt
@Dao
interface WordDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<WordEntity>)

    @Query("""
        SELECT * FROM words
        WHERE (:category IS NULL OR category = :category)
        AND difficulty = :difficulty
        ORDER BY RANDOM()
        LIMIT :limit
    """)
    suspend fun getWords(category: String?, difficulty: String, limit: Int): List<WordEntity>

    @Query("UPDATE words SET timesPlayed = timesPlayed + 1 WHERE id = :id")
    suspend fun incrementPlayed(id: Int)

    @Query("UPDATE words SET timesCorrect = timesCorrect + 1 WHERE id = :id")
    suspend fun incrementCorrect(id: Int)

    @Query("SELECT COUNT(*) FROM words WHERE isCustom = 0")
    suspend fun countSeedWords(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomWord(word: WordEntity): Long

    @Delete
    suspend fun deleteWord(word: WordEntity)

    @Query("SELECT * FROM words WHERE isCustom = 1 ORDER BY text ASC")
    fun getCustomWords(): Flow<List<WordEntity>>
}
```

Write `MatchEntity`, `MatchDao`, `RoundRecordEntity`, `RoundRecordDao` following the same pattern.

**Acceptance criterion:** Room in-memory test inserts 10 words, queries by category, returns correct count.

---

### 1.3 — AppDatabase

```kotlin
@Database(
    entities = [WordEntity::class, MatchEntity::class, RoundRecordEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun matchDao(): MatchDao
    abstract fun roundRecordDao(): RoundRecordDao
}
```

**Migration strategy:** Version 1 is the only version for local release. Document that v2 will require a migration when cloud sync is added.

**Acceptance criterion:** Database builds without KSP errors. Schema JSON exported to `schemas/`.

---

### 1.4 — Word Seeder

```kotlin
class WordSeeder @Inject constructor(
    private val wordDao: WordDao,
    @ApplicationContext private val context: Context
) {
    suspend fun seedIfEmpty() {
        if (wordDao.countSeedWords() > 0) return
        val json = context.assets.open("kenyan_words.json")
            .bufferedReader().readText()
        val words = Gson().fromJson(json, Array<WordSeedDto>::class.java)
        wordDao.insertAll(words.map { it.toEntity() })
    }
}
```

**`kenyan_words.json` structure:**
```json
[
  {
    "text": "Nyama Choma",
    "category": "Kenyan Foods",
    "pack": "KENYA_CORE",
    "difficulty": "EASY",
    "wordCount": 2
  }
]
```

Populate the JSON file with 700+ words across all categories defined in the PRD.

**Acceptance criterion:** On first cold launch, `wordDao.countSeedWords()` returns ≥ 700. On second launch, seeder exits early (no duplicate insert).

---

### 1.5 — Repository Implementations

```kotlin
@Singleton
class WordRepositoryImpl @Inject constructor(
    private val wordDao: WordDao
) : WordRepository {

    override suspend fun buildRoundQueue(
        category: String?,
        difficulty: Difficulty,
        batchSize: Int
    ): List<Word> {
        return wordDao.getWords(category, difficulty.name, batchSize)
            .map { it.toDomain() }
            .shuffled()
    }

    override suspend fun recordAttempt(wordId: Int, outcome: WordOutcome) {
        wordDao.incrementPlayed(wordId)
        if (outcome == WordOutcome.CORRECT) wordDao.incrementCorrect(wordId)
    }

    override suspend fun addCustomWord(word: Word): Long =
        wordDao.insertCustomWord(word.toEntity())

    override fun getCustomWords(): Flow<List<Word>> =
        wordDao.getCustomWords().map { list -> list.map { it.toDomain() } }
}
```

**Acceptance criterion:** Unit test injects mock DAO, calls `buildRoundQueue("Kenyan Foods", EASY, 20)`, asserts 20 items returned in non-deterministic order.

---

### 1.6 — DataStore (Settings Repository)

```kotlin
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private object Keys {
        val TILT_THRESHOLD   = floatPreferencesKey("tilt_threshold")
        val TIMER_DURATION   = intPreferencesKey("timer_duration")
        val STEAL_ENABLED    = booleanPreferencesKey("steal_enabled")
        val WRONG_PENALTY    = booleanPreferencesKey("wrong_penalty")
        val SOUND_ENABLED    = booleanPreferencesKey("sound_enabled")
        val VIBRATION        = booleanPreferencesKey("vibration")
        val WORD_FONT_SIZE   = intPreferencesKey("word_font_size")
        val FIRST_LAUNCH     = booleanPreferencesKey("first_launch")
    }

    override val settings: Flow<GameSettings> = dataStore.data.map { prefs ->
        GameSettings(
            tiltThreshold  = prefs[Keys.TILT_THRESHOLD]  ?: 22f,
            timerDuration  = prefs[Keys.TIMER_DURATION]  ?: 60,
            stealEnabled   = prefs[Keys.STEAL_ENABLED]   ?: true,
            wrongPenalty   = prefs[Keys.WRONG_PENALTY]   ?: false,
            soundEnabled   = prefs[Keys.SOUND_ENABLED]   ?: true,
            vibration      = prefs[Keys.VIBRATION]       ?: true,
            wordFontSize   = prefs[Keys.WORD_FONT_SIZE]  ?: 40,
            isFirstLaunch  = prefs[Keys.FIRST_LAUNCH]    ?: true
        )
    }

    override suspend fun updateThreshold(value: Float) {
        dataStore.edit { it[Keys.TILT_THRESHOLD] = value }
    }
    // ... other update functions
}
```

**Acceptance criterion:** Writing a setting and reading it back in a test returns the updated value. Default values match PRD spec.

---

### 1.7 — Hilt Modules

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "charades.db")
            .fallbackToDestructiveMigration()   // dev only — remove before v1 release
            .build()

    @Provides fun provideWordDao(db: AppDatabase): WordDao = db.wordDao()
    @Provides fun provideMatchDao(db: AppDatabase): MatchDao = db.matchDao()
    @Provides fun provideRoundRecordDao(db: AppDatabase): RoundRecordDao = db.roundRecordDao()
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDataStore(@ApplicationContext ctx: Context): DataStore<Preferences> =
        PreferencesDataStore.create(ctx, "charades_prefs")

    @Provides @Singleton
    fun provideSensorManager(@ApplicationContext ctx: Context): SensorManager =
        ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun bindWordRepo(impl: WordRepositoryImpl): WordRepository
    @Binds abstract fun bindMatchRepo(impl: MatchRepositoryImpl): MatchRepository
    @Binds abstract fun bindSettingsRepo(impl: SettingsRepositoryImpl): SettingsRepository
    @Binds abstract fun bindTiltDetector(impl: TiltDetectorImpl): TiltDetector
}
```

**Acceptance criterion:** `./gradlew hiltJavaCompile` passes. Hilt graph generates without missing bindings.

---

## Phase 2 — Sensor Layer (Tilt Detection)
**Duration: Day 5–6 | ~10 hours**

This is the most technically risky component. It gets its own phase and must be fully working in isolation before the game loop touches it.

---

### 2.1 — TiltGesture Sealed Class

```kotlin
sealed class TiltGesture {
    object Up         : TiltGesture()   // Head tilts back → correct
    object Down       : TiltGesture()   // Head tilts forward → wrong
    object Left       : TiltGesture()   // Roll left → skip/pass
    object Right      : TiltGesture()   // Roll right → near-hit
    object NearHit    : TiltGesture()   // Up→Down within 300ms combo
    object Neutral    : TiltGesture()   // Returned to centre
}
```

---

### 2.2 — TiltDetectorImpl

```kotlin
@Singleton
class TiltDetectorImpl @Inject constructor(
    private val sensorManager: SensorManager,
    private val settingsRepository: SettingsRepository
) : TiltDetector {

    private val _gestureEvents = MutableSharedFlow<TiltGesture>(
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    override val gestureEvents: SharedFlow<TiltGesture> = _gestureEvents.asSharedFlow()

    private var neutralPitch = 0f
    private var neutralRoll = 0f
    private var threshold = 22f
    private var canTrigger = true
    private var lastTriggerTime = 0L
    private var lastGesture: TiltGesture = TiltGesture.Neutral
    private val rotMatrix = FloatArray(9)
    private val orientation = FloatArray(3)

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
            SensorManager.getOrientation(rotMatrix, orientation)
            val pitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
            val roll  = Math.toDegrees(orientation[2].toDouble()).toFloat()

            val dp = pitch - neutralPitch
            val dr = roll  - neutralRoll
            val now = SystemClock.elapsedRealtime()

            if (canTrigger && (now - lastTriggerTime) >= COOLDOWN_MS) {
                val gesture: TiltGesture? = when {
                    dp >  threshold -> TiltGesture.Up
                    dp < -threshold -> TiltGesture.Down
                    dr < -threshold -> TiltGesture.Left
                    dr >  threshold -> TiltGesture.Right
                    else -> null
                }
                gesture?.let { g ->
                    val isNearHit = g == TiltGesture.Down &&
                        lastGesture == TiltGesture.Up &&
                        (now - lastTriggerTime) < NEAR_HIT_WINDOW_MS
                    _gestureEvents.tryEmit(if (isNearHit) TiltGesture.NearHit else g)
                    canTrigger = false
                    lastTriggerTime = now
                    lastGesture = g
                }
            } else if (abs(dp) < NEUTRAL_ZONE && abs(dr) < NEUTRAL_ZONE) {
                canTrigger = true
            }
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    override fun startListening() {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        sensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
    }

    override fun stopListening() = sensorManager.unregisterListener(listener)

    override fun calibrate(samples: Int) {
        // Collect `samples` readings and average them as the neutral orientation.
        // In practice: call startListening(), collect 10 pitch/roll readings
        // over 500ms, average them, store as neutralPitch/neutralRoll.
    }

    override fun setThreshold(degrees: Float) { threshold = degrees }

    companion object {
        private const val COOLDOWN_MS         = 400L
        private const val NEAR_HIT_WINDOW_MS  = 300L
        private const val NEUTRAL_ZONE        = 10f
    }
}
```

---

### 2.3 — Calibration Flow

The calibration routine collects 10 sensor samples over ~500ms and averages them. Called just before the round starts (the user places the phone on their forehead in their natural resting position).

```kotlin
// In TiltDetectorImpl
override suspend fun calibrate() = withContext(Dispatchers.Default) {
    val pitches = mutableListOf<Float>()
    val rolls   = mutableListOf<Float>()
    val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            if (pitches.size >= 10) return
            SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
            SensorManager.getOrientation(rotMatrix, orientation)
            pitches += Math.toDegrees(orientation[1].toDouble()).toFloat()
            rolls   += Math.toDegrees(orientation[2].toDouble()).toFloat()
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }
    val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
    sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
    delay(600)
    sensorManager.unregisterListener(listener)
    neutralPitch = pitches.average().toFloat()
    neutralRoll  = rolls.average().toFloat()
}
```

---

### 2.4 — Sensor Unit Tests (Robolectric)

Write tests for:
- Up tilt above threshold fires `TiltGesture.Up`
- Down tilt fires `TiltGesture.Down`
- Second trigger fires only after return to neutral zone
- Near-hit combo: Up followed by Down within 300ms fires `TiltGesture.NearHit`
- Cooldown: two Up gestures within 400ms only fires once
- Sub-threshold movement fires nothing

Use `mockk` to inject a `SensorManager` mock that pushes synthetic `SensorEvent` values.

**Acceptance criterion:** All 6 sensor unit tests pass. Manual test: physical phone held upside-down detects UP correctly within 1 second of tilting.

---

### 2.5 — Tilt Debug Screen (Developer Tool)

Build a simple debug screen (accessible from Settings → Developer Options) that shows:
- Live pitch value
- Live roll value
- Current threshold lines (drawn as horizontal lines on a gauge)
- Last detected gesture (flashes on trigger)
- Calibrated neutral values

This is invaluable for tuning threshold values across different devices (Tecno sensors differ from Samsung significantly).

**Acceptance criterion:** Debug screen shows real-time values updating at sensor rate. Tilting the phone updates the display within 50ms.

---

## Phase 3 — Game State & Business Logic
**Duration: Day 7–9 | ~14 hours**

Pure ViewModels and use cases. No UI yet. All game logic is written and unit tested here.

---

### 3.1 — TimerFactory

```kotlin
class TimerFactory @Inject constructor() {
    fun countdown(seconds: Int): Flow<Int> = flow {
        for (i in seconds downTo 0) {
            emit(i)
            if (i > 0) delay(1_000L)
        }
    }.flowOn(Dispatchers.Default)
}
```

Unit tests:
- Flow emits N+1 values (60 down to 0 = 61 emissions)
- Cancellation mid-flow doesn't hang the coroutine
- First emission is immediate (no initial delay)

---

### 3.2 — MatchViewModel

Manages cross-round state: which teams exist, whose turn it is, total scores, win condition.

```kotlin
@HiltViewModel
class MatchViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _teams = MutableStateFlow<List<Team>>(emptyList())
    val teams: StateFlow<List<Team>> = _teams.asStateFlow()

    private val _currentTeamIndex = MutableStateFlow(0)
    val currentTeamIndex: StateFlow<Int> = _currentTeamIndex.asStateFlow()

    val currentTeam: StateFlow<Team?> = combine(_teams, _currentTeamIndex) { teams, idx ->
        teams.getOrNull(idx)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _matchStatus = MutableStateFlow<MatchStatus>(MatchStatus.Setup)
    val matchStatus: StateFlow<MatchStatus> = _matchStatus.asStateFlow()

    fun createTeams(names: List<String>) { /* assign colours, init scores */ }
    fun addPointsToCurrentTeam(delta: Int) { /* update _teams[currentTeamIndex] */ }
    fun manualScoreAdjust(teamId: Int, delta: Int) { /* for dashboard ±1 */ }
    fun nextTeam() { _currentTeamIndex.update { (_teams.value.size + it + 1) % _teams.value.size } }
    fun endMatch() { viewModelScope.launch { matchRepository.saveMatch(buildMatchRecord()) } }

    private fun checkWinCondition(settings: GameSettings): Boolean { /* target/rounds/timed */ }
}

sealed class MatchStatus {
    object Setup   : MatchStatus()
    object Ongoing : MatchStatus()
    data class Won(val winner: Team) : MatchStatus()
}
```

**Unit tests:**
- `createTeams(["A","B","C"])` → `teams.value.size == 3`
- `addPointsToCurrentTeam(3)` → current team score increases by 3
- `nextTeam()` cycles correctly across 2, 3, 4 teams
- Win condition fires when target reached
- Manual score adjust respects negative values (doesn't go below 0)

---

### 3.3 — RoundViewModel

The core game loop. Manages the active round lifecycle as a state machine.

```kotlin
@HiltViewModel
class RoundViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val tiltDetector: TiltDetector,
    private val timerFactory: TimerFactory,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _roundState = MutableStateFlow<RoundState>(RoundState.Idle)
    val roundState: StateFlow<RoundState> = _roundState.asStateFlow()

    private var wordQueue: ArrayDeque<Word> = ArrayDeque()
    private var currentRoundScore = RoundScore()
    private var roundTimerJob: Job? = null
    private var gestureJob: Job? = null

    fun startRound(team: Team, category: String, settings: GameSettings) {
        viewModelScope.launch {
            wordQueue = ArrayDeque(
                wordRepository.buildRoundQueue(category, difficultyFromMode(settings.gameMode), 30)
            )
            _roundState.value = RoundState.PreRound(team)
        }
    }

    fun beginActive() {
        val word = wordQueue.removeFirstOrNull() ?: return
        currentRoundScore = RoundScore()
        _roundState.value = RoundState.Active(currentWord = word, timeLeft = settings.timerDuration, score = currentRoundScore)
        startTimer()
        listenToGestures()
    }

    private fun listenToGestures() {
        gestureJob = viewModelScope.launch {
            tiltDetector.gestureEvents.collect { gesture ->
                handleGesture(gesture)
            }
        }
    }

    private fun handleGesture(gesture: TiltGesture) {
        val current = _roundState.value as? RoundState.Active ?: return
        val word = current.currentWord

        when (gesture) {
            TiltGesture.Up   -> recordAndAdvance(word, WordOutcome.CORRECT)
            TiltGesture.Down -> recordAndAdvance(word, WordOutcome.WRONG)
            TiltGesture.Left -> recordAndAdvance(word, WordOutcome.SKIPPED)
            TiltGesture.Right, TiltGesture.NearHit -> recordAndAdvance(word, WordOutcome.NEAR_HIT)
            else -> {}
        }
    }

    private fun recordAndAdvance(word: Word, outcome: WordOutcome) {
        viewModelScope.launch {
            wordRepository.recordAttempt(word.id, outcome)
        }
        val updatedScore = currentRoundScore.record(word, outcome)
        currentRoundScore = updatedScore

        val next = wordQueue.removeFirstOrNull()
        if (next != null) {
            _roundState.value = (_roundState.value as RoundState.Active).copy(
                currentWord = next,
                score = updatedScore
            )
        } else {
            endRound()  // word deck exhausted
        }
    }

    private fun startTimer() {
        roundTimerJob = viewModelScope.launch {
            timerFactory.countdown(settings.timerDuration).collect { seconds ->
                val active = _roundState.value as? RoundState.Active ?: return@collect
                if (seconds == 0) {
                    endRound()
                } else {
                    _roundState.value = active.copy(timeLeft = seconds)
                }
            }
        }
    }

    fun endRound() {
        roundTimerJob?.cancel()
        gestureJob?.cancel()
        tiltDetector.stopListening()
        val lastWord = (_roundState.value as? RoundState.Active)?.currentWord
        if (settings.stealEnabled && lastWord != null) {
            _roundState.value = RoundState.StealOpportunity(lastWord, stealTimeLeft = settings.stealDuration)
            startStealTimer()
        } else {
            _roundState.value = RoundState.Ended(buildSummary())
        }
    }

    fun confirmSteal(correct: Boolean) { /* emit steal result, move to Ended */ }
    fun undoLastGesture() { /* pop last WordAttempt, restore word to queue */ }

    private fun buildSummary(): RoundSummary = RoundSummary(
        score = currentRoundScore,
        teamName = currentTeam.name
    )
}
```

**Unit tests:**
- `handleGesture(TiltGesture.Up)` → correct count increments, next word loads
- Streak tracking: 3 consecutive UP → `longestStreak == 3`; one DOWN resets current streak
- Timer reaching 0 → state transitions to `StealOpportunity` when steal enabled
- Timer reaching 0 → state transitions to `Ended` when steal disabled
- `undoLastGesture()` decrements correct count and restores word to front of queue
- Word queue exhausted → round ends early

---

### 3.4 — TeamViewModel (Setup)

```kotlin
@HiltViewModel
class TeamViewModel @Inject constructor() : ViewModel() {
    private val _teamNames = MutableStateFlow(listOf("", ""))
    val teamNames: StateFlow<List<String>> = _teamNames.asStateFlow()

    val isValid: StateFlow<Boolean> = _teamNames.map { names ->
        names.size >= 2 && names.all { it.isNotBlank() }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun updateName(index: Int, name: String) { /* update list at index */ }
    fun addTeam() { if (_teamNames.value.size < 4) _teamNames.update { it + "" } }
    fun removeTeam(index: Int) { if (_teamNames.value.size > 2) _teamNames.update { it.toMutableList().also { l -> l.removeAt(index) } } }
}
```

---

### 3.5 — HistoryViewModel

```kotlin
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val matchRepository: MatchRepository
) : ViewModel() {
    val matches: StateFlow<List<MatchSummary>> =
        matchRepository.getAllMatches()
            .map { list -> list.map { it.toSummary() } }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}
```

---

## Phase 4 — UI: Home, Teams, Difficulty, Dashboard
**Duration: Day 10–12 | ~14 hours**

All screens before the round starts. These use standard Compose; no sensor or game loop involved.

---

### 4.1 — HomeScreen

```kotlin
@Composable
fun HomeScreen(onNewGame: () -> Unit, onHistory: () -> Unit, onCustomWords: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CharadesColors.MidnightBase)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("KENYAN", style = CharadesTypography.displaySmall.copy(color = CharadesColors.ShillingGold))
            Text("CHARADES", style = CharadesTypography.displayLarge.copy(color = Color.White))
            Text("Head-Tilt Edition", style = CharadesTypography.bodySmall.copy(color = Color.Gray))

            Spacer(Modifier.height(48.dp))

            CharadesButton(text = "NEW GAME", onClick = onNewGame, variant = ButtonVariant.Primary)
            Spacer(Modifier.height(12.dp))
            CharadesButton(text = "HISTORY", onClick = onHistory, variant = ButtonVariant.Secondary)
            Spacer(Modifier.height(12.dp))
            CharadesButton(text = "CUSTOM WORDS", onClick = onCustomWords, variant = ButtonVariant.Ghost)
        }

        Text(
            "One phone. Zero shame. All Kenyan.",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp),
            style = CharadesTypography.labelSmall.copy(color = Color.DarkGray)
        )
    }
}
```

Build a reusable `CharadesButton` composable with variants: `Primary` (red fill), `Secondary` (dark surface), `Ghost` (outline).

**Acceptance criterion:** HomeScreen renders on both light and dark emulator themes. All three buttons navigate to their destinations.

---

### 4.2 — TeamSetupScreen

Key implementation notes:
- `LazyColumn` of team name fields (not a plain `Column` — supports up to 4 gracefully)
- `AnimatedVisibility` on the remove icon (only shown when > 2 teams)
- `+ Add Team` button disabled and greyed at 4 teams
- `START GAME` button disabled when any name is blank
- Each team card shows a coloured dot indicating its assigned colour

**Acceptance criterion:** Adding/removing teams updates list reactively. Blank name disables start button. Names persist on configuration change (ViewModel survives rotation).

---

### 4.3 — DifficultySelectScreen

Four `DifficultyCard` composables in a 2×2 grid. Each card shows:
- Mode name in Bungee font
- Timer duration, steal on/off, penalty on/off as icon rows
- Difficulty badge (Kids green, Family gold, Party red, Savage black)
- Selected state: 2px coloured border + subtle background tint

```kotlin
@Composable
fun DifficultyCard(mode: GameMode, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                width = if (isSelected) 2.dp else 0.5.dp,
                color = if (isSelected) mode.accentColour else Color.Gray.copy(alpha = 0.3f),
                shape = RoundedCornerShape(12.dp)
            )
    ) { /* content */ }
}
```

**Acceptance criterion:** Selecting a mode highlights its card and deselects others. Tapping CONTINUE passes the selected mode to `MatchViewModel`.

---

### 4.4 — MatchDashboardScreen

```kotlin
@Composable
fun MatchDashboardScreen(
    viewModel: MatchViewModel = hiltViewModel(),
    onStartRound: () -> Unit,
    onSettings: () -> Unit
) {
    val teams by viewModel.teams.collectAsStateWithLifecycle()
    val currentTeam by viewModel.currentTeam.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().background(CharadesColors.OffWhite)) {
        // Current team banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(currentTeam?.colour?.value ?: CharadesColors.KenyaRed)
                .padding(24.dp)
        ) {
            Text("${currentTeam?.name}'s Turn", style = CharadesTypography.headlineMedium.copy(color = Color.White))
        }

        // Score cards — LazyVerticalGrid or Row of cards
        LazyColumn { items(teams) { team -> TeamScoreCard(team, onAdjust = { delta -> viewModel.manualScoreAdjust(team.id, delta) }) } }

        Spacer(Modifier.weight(1f))

        // Action buttons
        CharadesButton("START ROUND", onClick = onStartRound, variant = ButtonVariant.Primary)
    }
}
```

Long-press on a score card opens an `AlertDialog` with +1 / −1 buttons for manual correction.

**Acceptance criterion:** All teams and scores display correctly. Scores update instantly when adjusted. Current team banner updates after `nextTeam()` is called.

---

### 4.5 — CategorySelectScreen

```kotlin
// Categories in a LazyVerticalGrid(columns = GridCells.Fixed(2))
@Composable
fun CategoryCard(category: WordCategory, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().aspectRatio(1.2f).clickable(onClick = onClick)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(category.emoji, fontSize = 28.sp)
            Spacer(Modifier.height(6.dp))
            Text(category.displayName, style = CharadesTypography.labelMedium, textAlign = TextAlign.Center)
        }
    }
}
```

**Acceptance criterion:** All defined categories display. Tapping one immediately navigates to PreRound with the selected category passed as a nav argument.

---

## Phase 5 — UI: The Round (Core Gameplay)
**Duration: Day 13–15 | ~16 hours**

This is the most important UI phase. Performance and sensor responsiveness are the priority.

---

### 5.1 — PreRoundBriefingScreen

```kotlin
@Composable
fun PreRoundBriefingScreen(teamName: String, onReady: () -> Unit) {
    val alpha by remember { mutableStateOf(Animatable(0f)) }
    LaunchedEffect(Unit) { alpha.animateTo(1f, tween(400)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(alpha.value)
            .background(CharadesColors.MidnightBase),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🤫", fontSize = 48.sp)
            Spacer(Modifier.height(16.dp))
            Text("NO SPEAKING", style = CharadesTypography.displayMedium.copy(color = Color.White))
            Text("Act only!", style = CharadesTypography.bodyLarge.copy(color = Color.Gray))
            Spacer(Modifier.height(48.dp))
            Text(teamName, style = CharadesTypography.headlineLarge.copy(color = CharadesColors.ShillingGold))
            Spacer(Modifier.height(48.dp))
            CharadesButton("PLACE PHONE ON FOREHEAD →", onClick = onReady, variant = ButtonVariant.Primary)
        }
    }
}
```

---

### 5.2 — RoundGameScreen

**Critical implementation requirements:**
1. `WindowManager.FLAG_KEEP_SCREEN_ON` must be set and cleared
2. Sensor listener must start on `onResume` and stop on `onPause`
3. Word text must be ≥ 40sp, high contrast on dark bg
4. Timer must be a visual ring, not just numbers
5. Gesture feedback must flash full-screen briefly (300ms) on each tilt

```kotlin
@Composable
fun RoundGameScreen(viewModel: RoundViewModel = hiltViewModel()) {
    val roundState by viewModel.roundState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Keep screen on
    DisposableEffect(Unit) {
        val window = (context as Activity).window
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    // Start tilt detector when screen is active
    LaunchedEffect(Unit) { viewModel.onRoundScreenActive() }

    Box(modifier = Modifier.fillMaxSize().background(CharadesColors.MidnightBase)) {
        when (val state = roundState) {
            is RoundState.Active -> {
                ActiveRoundContent(
                    state = state,
                    onPass = { viewModel.handleGestureOverride(TiltGesture.Left) },
                    onEndRound = { viewModel.endRound() },
                    onSignalGuide = { /* open overlay */ }
                )
            }
            is RoundState.StealOpportunity -> StealOverlay(state, viewModel)
            is RoundState.Ended -> { /* navigate to summary — use LaunchedEffect */ }
            else -> {}
        }
    }
}

@Composable
fun ActiveRoundContent(state: RoundState.Active, ...) {
    Box(modifier = Modifier.fillMaxSize()) {

        // Gesture flash overlay
        var flashColour by remember { mutableStateOf<Color?>(null) }
        LaunchedEffect(state.score.correct, state.score.wrong) {
            flashColour = when {
                state.lastOutcome == WordOutcome.CORRECT -> CharadesColors.CorrectGreen
                state.lastOutcome == WordOutcome.WRONG   -> CharadesColors.HotRed
                else -> null
            }
            delay(250)
            flashColour = null
        }
        flashColour?.let { Box(Modifier.fillMaxSize().background(it.copy(alpha = 0.35f))) }

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Streak indicator
            if (state.score.currentStreak >= 3) {
                Text("🔥 ${state.score.currentStreak}", color = CharadesColors.ShillingGold, fontSize = 14.sp)
            }

            Spacer(Modifier.weight(0.5f))

            // Circular timer
            CircularTimer(seconds = state.timeLeft, total = state.settings.timerDuration)

            Spacer(Modifier.height(32.dp))

            // The word
            Text(
                text = state.currentWord.text.uppercase(),
                style = CharadesTypography.displayLarge.copy(
                    color = Color.White,
                    textAlign = TextAlign.Center
                ),
                fontSize = state.settings.wordFontSizeSp.sp
            )

            Spacer(Modifier.weight(1f))

            // Audience buttons row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                AudienceButton("⏩ PASS", onClick = onPass)
                AudienceButton("? SIGNALS", onClick = onSignalGuide)
                AudienceButton("■ END", onClick = onEndRound)
            }
        }
    }
}

@Composable
fun CircularTimer(seconds: Int, total: Int) {
    val progress = seconds.toFloat() / total.toFloat()
    val colour = when {
        progress > 0.5f -> CharadesColors.CorrectGreen
        progress > 0.25f -> CharadesColors.ShillingGold
        else -> CharadesColors.KenyaRed
    }
    Box(contentAlignment = Alignment.Center) {
        CircularProgressIndicator(progress = { progress }, color = colour, strokeWidth = 4.dp, modifier = Modifier.size(72.dp))
        Text(seconds.toString(), style = CharadesTypography.headlineMedium.copy(color = Color.White))
    }
}
```

**Acceptance criterion:**
- Word displays at 40sp minimum on a real device held at arm's length
- Timer ring changes from green → gold → red as time runs out
- Screen stays on throughout the round (FLAG_KEEP_SCREEN_ON verified)
- Gesture flash visible for 250ms on each tilt
- PASS and END ROUND buttons are reachable without moving phone from forehead position

---

### 5.3 — Signal Cheat Sheet Overlay

A `ModalBottomSheet` or custom overlay that shows all 8 charades signals. Does NOT pause the timer.

```kotlin
@Composable
fun SignalCheatSheet(onDismiss: () -> Unit) {
    // Semi-transparent overlay, dismisses on tap outside
    // Does NOT stop or affect the timer
    val signals = listOf(
        Signal("🖐", "N fingers", "How many words"),
        Signal("💪", "Tap forearm", "Sounds like…"),
        Signal("✂️", "Rub fingers", "Shorter word"),
        Signal("↔️", "Stretch hands", "Longer word"),
        Signal("🔄", "Circle wrist", "Say again"),
        Signal("👂", "Touch ear", "Sounds like whole word"),
        Signal("🔢", "Tap wrist N times", "N syllables"),
        Signal("💡", "Tap temple", "Think differently")
    )
    // Display as a non-blocking sheet
}
```

---

### 5.4 — Steal Prompt Overlay

```kotlin
@Composable
fun StealOverlay(state: RoundState.StealOpportunity, viewModel: RoundViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CharadesColors.GoldTint.copy(alpha = 0.97f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("⚡ STEAL OPPORTUNITY!", style = CharadesTypography.headlineLarge.copy(color = CharadesColors.ShillingGold))
            Spacer(Modifier.height(16.dp))
            Text(state.stealingTeam.name, style = CharadesTypography.displayMedium)
            Spacer(Modifier.height(8.dp))
            Text("Can you name this word?", style = CharadesTypography.bodyLarge)
            Spacer(Modifier.height(24.dp))
            Text(state.lastWord.text.uppercase(), style = CharadesTypography.displayLarge.copy(color = CharadesColors.KenyaRed))
            Spacer(Modifier.height(32.dp))
            Text(state.timeLeft.toString(), style = CharadesTypography.displayMedium)
            Spacer(Modifier.height(32.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CharadesButton("✅ CORRECT", onClick = { viewModel.confirmSteal(true) }, variant = ButtonVariant.Success)
                CharadesButton("❌ WRONG", onClick = { viewModel.confirmSteal(false) }, variant = ButtonVariant.Danger)
            }
        }
    }
}
```

---

## Phase 6 — UI: Post-Round Screens
**Duration: Day 16–17 | ~10 hours**

---

### 6.1 — RoundSummaryDialog

Displayed as a `Dialog` overlay on top of the MatchDashboard after each round. Not a separate screen.

Four stat boxes in a 2×2 grid: Correct (green), Wrong (red), Skipped (grey), Streak (gold). Below: points earned + new total. Expandable "View Words" section showing each word with its outcome icon.

**Acceptance criterion:** All four stats display the correct values from the last round. "View Words" toggles without recomposing the parent screen.

---

### 6.2 — WinnerScreen

```kotlin
@Composable
fun WinnerScreen(winner: Team, allTeams: List<Team>, onRematch: () -> Unit, onNewGame: () -> Unit) {

    // Flag stripe decoration at top
    // Green background
    // Gold champion text
    // Scoreboard card (dark overlay)
    // Two buttons

    // Confetti: use Canvas + coroutine to animate falling particles
    val particles = remember { List(60) { ConfettiParticle() } }
    val infiniteTransition = rememberInfiniteTransition()
    // Animate Y position of each particle over 3 seconds, loop

    Box(modifier = Modifier.fillMaxSize().background(CharadesColors.KenyaGreen)) {
        // Flag stripes at top
        Column(modifier = Modifier.align(Alignment.TopStart).fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().height(8.dp).background(CharadesColors.KenyaRed))
            Box(Modifier.fillMaxWidth().height(8.dp).background(Color.Black))
        }

        // Confetti canvas
        Canvas(modifier = Modifier.fillMaxSize()) { /* draw particles */ }

        // Main content
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🏆", fontSize = 56.sp)
            Text("CHAMPIONS", style = CharadesTypography.labelLarge.copy(color = Color(0xFFa8d8b0), letterSpacing = 4.sp))
            Text(winner.name.uppercase(), style = CharadesTypography.displayLarge.copy(color = CharadesColors.ShillingGold))

            Spacer(Modifier.height(32.dp))

            // Full scoreboard
            allTeams.sortedByDescending { it.totalScore }.forEach { team ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(team.name, color = if (team.id == winner.id) Color.White else Color(0xFFa8d8b0))
                    Text(team.totalScore.toString(), color = if (team.id == winner.id) CharadesColors.ShillingGold else Color(0xFFa8d8b0), fontFamily = BungeeFont)
                }
            }

            Spacer(Modifier.height(40.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CharadesButton("REMATCH", onClick = onRematch, variant = ButtonVariant.Danger)
                CharadesButton("NEW GAME", onClick = onNewGame, variant = ButtonVariant.Ghost)
            }
        }
    }
}
```

---

### 6.3 — Tutorial Screen

Shown automatically on first launch (gated by DataStore `isFirstLaunch` flag). Also accessible from Settings.

Pages (use `HorizontalPager`):
1. "Place phone on your forehead, screen facing out"
2. "Tilt UP = ✅ Correct"
3. "Tilt DOWN = ❌ Wrong / Skip"
4. "Tilt LEFT = ⏩ Pass"
5. "Use hand signals for syllables, word count, and 'sounds like'"
6. "Your team guesses while you act — NO SPEAKING!"

Each page has a large illustrative icon (SVG or emoji), a bold headline, and a short body sentence.

**Acceptance criterion:** Tutorial shows on first launch. "Skip" and "Got it" buttons both mark `isFirstLaunch = false`. Second launch does not show tutorial.

---

## Phase 7 — Supporting Screens
**Duration: Day 18–19 | ~10 hours**

---

### 7.1 — SettingsScreen

```kotlin
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    LazyColumn {
        item { SettingsSectionHeader("Gameplay") }
        item {
            SliderSetting(
                label = "Tilt sensitivity",
                value = settings.tiltThreshold,
                range = 15f..35f,
                onValueChange = viewModel::updateThreshold,
                valueLabel = { "${it.toInt()}°" }
            )
        }
        item { SwitchSetting("Steal mechanic", settings.stealEnabled, viewModel::updateStealEnabled) }
        item { SwitchSetting("Wrong tilt penalty (–1)", settings.wrongPenalty, viewModel::updateWrongPenalty) }

        item { SettingsSectionHeader("Timer") }
        item {
            SegmentedSetting(
                label = "Round duration",
                options = listOf("30s", "60s", "90s"),
                selected = settings.timerDurationLabel,
                onSelect = viewModel::updateTimerDuration
            )
        }

        item { SettingsSectionHeader("Audio & Feedback") }
        item { SwitchSetting("Sound effects", settings.soundEnabled, viewModel::updateSound) }
        item { SwitchSetting("Vibration on tilt", settings.vibration, viewModel::updateVibration) }

        item { SettingsSectionHeader("Display") }
        item {
            SegmentedSetting(
                label = "Word font size",
                options = listOf("32sp", "40sp", "48sp"),
                selected = settings.wordFontSizeLabel,
                onSelect = viewModel::updateWordFontSize
            )
        }

        item { SettingsSectionHeader("Developer") }
        item { NavigationSetting("Tilt Debug Screen", onClick = onTiltDebug) }
        item { NavigationSetting("Tutorial", onClick = onTutorial) }
    }
}
```

---

### 7.2 — Custom Words Screen

```kotlin
@Composable
fun CustomWordsScreen(viewModel: WordManagerViewModel = hiltViewModel()) {
    val customWords by viewModel.customWords.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = CharadesColors.KenyaRed) {
                Icon(Icons.Default.Add, contentDescription = "Add word", tint = Color.White)
            }
        }
    ) { padding ->
        if (customWords.isEmpty()) {
            EmptyState("No custom words yet.\nTap + to add your own.", modifier = Modifier.padding(padding))
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(customWords, key = { it.id }) { word ->
                    CustomWordItem(word = word, onDelete = { viewModel.deleteWord(word) })
                }
            }
        }
    }

    if (showAddDialog) {
        AddWordDialog(onAdd = { text, category, difficulty ->
            viewModel.addWord(text, category, difficulty)
            showAddDialog = false
        }, onDismiss = { showAddDialog = false })
    }
}
```

`AddWordDialog` fields: word text, category dropdown, difficulty radio group. Validation: text cannot be blank, must be ≤ 40 characters.

---

### 7.3 — History Screen

```kotlin
@Composable
fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
    val matches by viewModel.matches.collectAsStateWithLifecycle()

    if (matches.isEmpty()) {
        EmptyState("No matches yet.\nPlay a game to see your history.")
    } else {
        LazyColumn {
            items(matches) { match ->
                MatchHistoryCard(match = match, onClick = { /* navigate to detail */ })
            }
        }
    }
}

@Composable
fun MatchHistoryCard(match: MatchSummary, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clickable(onClick = onClick)) {
        Row(modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(match.winnerName, style = CharadesTypography.labelLarge)
                Text(match.dateFormatted, style = CharadesTypography.bodySmall, color = Color.Gray)
                Text(match.teamsSummary, style = CharadesTypography.bodySmall)
            }
            Text("🏆 ${match.winnerScore}", style = CharadesTypography.headlineMedium.copy(color = CharadesColors.ShillingGold))
        }
    }
}
```

---

## Phase 8 — Sound, Polish & Animations
**Duration: Day 20–21 | ~10 hours**

---

### 8.1 — SoundManager

```kotlin
@Singleton
class SoundManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build())
        .build()

    private val correctSoundId  = soundPool.load(context, R.raw.correct_ding, 1)
    private val wrongSoundId    = soundPool.load(context, R.raw.wrong_buzz, 1)
    private val skipSoundId     = soundPool.load(context, R.raw.skip_whoosh, 1)
    private val timerBeepId     = soundPool.load(context, R.raw.timer_beep, 1)
    private val winnerSoundId   = soundPool.load(context, R.raw.winner_fanfare, 1)

    fun playCorrect() = soundPool.play(correctSoundId, 1f, 1f, 0, 0, 1f)
    fun playWrong()   = soundPool.play(wrongSoundId, 1f, 1f, 0, 0, 1f)
    fun playSkip()    = soundPool.play(skipSoundId, 0.7f, 0.7f, 0, 0, 1f)
    fun playTimerBeep() = soundPool.play(timerBeepId, 0.5f, 0.5f, 0, 0, 1.5f)
    fun playWinner()  = soundPool.play(winnerSoundId, 1f, 1f, 0, 0, 1f)

    fun release() = soundPool.release()
}
```

Sound files: Use royalty-free short clips. Timer beep plays for last 5 seconds of round.

Source royalty-free sounds from: Freesound.org or Zapsplat.com. Keep each clip < 500KB.

---

### 8.2 — Vibration Manager

```kotlin
@Singleton
class VibrationManager @Inject constructor(@ApplicationContext private val context: Context) {
    private val vibrator = if (Build.VERSION.SDK_INT >= 31)
        context.getSystemService(VibrationManager::class.java)?.defaultVibrator
    else @Suppress("DEPRECATION") context.getSystemService(Vibrator::class.java)

    fun correct()   = vibrate(longArrayOf(0, 30))           // short sharp
    fun wrong()     = vibrate(longArrayOf(0, 60, 30, 60))   // double bump
    fun streak()    = vibrate(longArrayOf(0, 20, 10, 20, 10, 20)) // triple tap

    private fun vibrate(pattern: LongArray) {
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION") vibrator?.vibrate(pattern, -1)
        }
    }
}
```

---

### 8.3 — Transition Animations

- `AnimatedVisibility` with `fadeIn() + slideInVertically()` on word changes in round screen
- `AnimatedContent` on the timer value (slide up on decrement)
- Confetti `Canvas` animation on winner screen using `LaunchedEffect` + `withFrameMillis` loop
- Screen-to-screen transitions: `enterTransition = fadeIn(tween(250))` via Navigation Compose

---

### 8.4 — Edge Case Handling

- **Empty word deck:** If `buildRoundQueue` returns < 5 words, show "Add more custom words" toast and disable start
- **Sensor unavailable:** If `TYPE_GAME_ROTATION_VECTOR` and `TYPE_ROTATION_VECTOR` both absent, show fallback message and disable gesture mode. Suggest manual scoring via audience tap
- **App backgrounded mid-round:** `onPause` stops timer and sensor. On resume, show "Resume or End?" dialog. Timer does NOT continue in background
- **Configuration change (rotation):** All game state survives via ViewModel. Round screen locked to portrait (`screenOrientation = "portrait"` in manifest)
- **All words exhausted:** Round ends early with current score; no crash

---

## Phase 9 — Testing
**Duration: Day 22–24 | ~14 hours**

---

### 9.1 — Unit Test Coverage Targets

| Component | Target Coverage | Key Test Cases |
|-----------|----------------|----------------|
| TiltDetectorImpl | 90% | All 4 directions, debounce, combo |
| RoundViewModel | 85% | State machine transitions, scoring |
| MatchViewModel | 85% | Turn rotation, win condition |
| TimerFactory | 100% | Emission count, cancellation |
| WordRepository | 80% | Queue building, record attempt |
| CheckWinConditionUseCase | 100% | TARGET/ROUNDS/TIMED all modes |

Run with: `./gradlew test`

---

### 9.2 — Integration Tests (Room In-Memory)

```kotlin
@RunWith(AndroidJUnit4::class)
class WordDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: WordDao

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = db.wordDao()
    }

    @Test
    fun insertWords_andQueryByCategory() = runBlocking {
        dao.insertAll(listOf(
            WordEntity(text = "Nyama Choma", category = "Kenyan Foods", pack = "KENYA_CORE", difficulty = "EASY", wordCount = 2),
            WordEntity(text = "Ugali", category = "Kenyan Foods", pack = "KENYA_CORE", difficulty = "EASY", wordCount = 1),
            WordEntity(text = "Sauti Sol", category = "Kenyan Celebrities", pack = "KENYA_CORE", difficulty = "MEDIUM", wordCount = 2),
        ))
        val foods = dao.getWords("Kenyan Foods", "EASY", 10)
        assertEquals(2, foods.size)
    }

    @After
    fun teardown() = db.close()
}
```

---

### 9.3 — Manual Device Testing Matrix

Test each scenario on at minimum 3 physical devices:

| Scenario | Pixel 6 | Tecno Spark | Samsung A35 |
|----------|---------|-------------|-------------|
| Tilt UP detected correctly | | | |
| Tilt DOWN detected correctly | | | |
| Tilt LEFT (skip) works | | | |
| False trigger from laughter / walking | | | |
| Screen stays on during round | | | |
| Sound plays on correct tilt | | | |
| Vibration triggers on correct | | | |
| App backgrounded mid-round → resume | | | |
| Steal prompt appears on timeout | | | |
| Word font readable at 2m distance | | | |
| Cold start < 2 seconds | | | |
| 700+ words seeded on first launch | | | |

Threshold may need adjustment per device family. Use the tilt debug screen (Phase 2.5) to tune.

---

### 9.4 — Compose UI Tests

```kotlin
@HiltAndroidTest
class TeamSetupScreenTest {

    @get:Rule val hiltRule = HiltAndroidRule(this)
    @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun addTeam_enablesStartButton_whenBothNamesFilled() {
        composeRule.onNodeWithText("Team 1").performTextInput("Wakanda")
        composeRule.onNodeWithText("Team 2").performTextInput("Simba Squad")
        composeRule.onNodeWithText("START GAME").assertIsEnabled()
    }

    @Test
    fun blankTeamName_disablesStartButton() {
        composeRule.onNodeWithText("Team 1").performTextInput("Wakanda")
        composeRule.onNodeWithText("START GAME").assertIsNotEnabled()
    }
}
```

---

## Phase 10 — Release Preparation
**Duration: Day 25–26 | ~8 hours**

---

### 10.1 — AndroidManifest Final Review

```xml
<manifest>
    <uses-permission android:name="android.permission.VIBRATE"/>

    <uses-feature android:name="android.hardware.sensor.accelerometer" android:required="false"/>
    <uses-feature android:name="android.hardware.sensor.gyroscope" android:required="false"/>

    <application
        android:name=".CharadesApplication"
        android:label="Kenyan Charades"
        android:icon="@mipmap/ic_launcher"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:theme="@style/Theme.KenyanCharades">

        <activity
            android:name=".MainActivity"
            android:screenOrientation="portrait"
            android:windowSoftInputMode="adjustResize"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity>
    </application>
</manifest>
```

Note: No internet permission. This enforces the offline-only commitment at the OS level.

---

### 10.2 — ProGuard / R8 Rules

```proguard
# Gson word seeder
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.yourname.kenyanchards.data.seeder.WordSeedDto { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *

# Hilt
-keep class dagger.hilt.** { *; }
```

Run `./gradlew assembleRelease` and verify APK size is < 25MB.

---

### 10.3 — APK Signing & Build Variants

```kotlin
// build.gradle.kts
android {
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("KEYSTORE_PATH") ?: "keystore/release.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: ""
            keyAlias = System.getenv("KEY_ALIAS") ?: ""
            keyPassword = System.getenv("KEY_PASSWORD") ?: ""
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            applicationIdSuffix = ".debug"
            isDebuggable = true
        }
    }
}
```

---

### 10.4 — App Icon

Design app icon using Android Studio's Image Asset tool or Figma:
- Foreground: Bungee "KC" monogram in white on Kenya red circle
- Background: Kenya green
- Adaptive icon: foreground layer with safe zone padding
- Export at all densities: mdpi, hdpi, xhdpi, xxhdpi, xxxhdpi

---

### 10.5 — Final Checklist Before Sideload Distribution

- [ ] `VERSION_CODE` incremented, `VERSION_NAME` set to `1.0.0`
- [ ] ProGuard enabled and release APK tested on a clean device (no dev tools)
- [ ] All TODO comments resolved or filed as GitHub issues
- [ ] Database `fallbackToDestructiveMigration()` removed and proper migration added (or noted as acceptable for v1 sideload)
- [ ] Tilt debug screen hidden behind a secret tap sequence (not a visible menu item)
- [ ] Sound files are included in the APK (`res/raw/` folder verified)
- [ ] 700+ seed words confirmed present after clean install
- [ ] Tutorial shows on first launch, skips on second
- [ ] Test on API 26 device (minimum supported — Tecno Spark 6 is API 28, verify separately)
- [ ] APK size ≤ 25MB
- [ ] Screen orientation locked to portrait in Manifest

---

## Appendix A — Word JSON Seed Template

```json
[
  { "text": "Nyama Choma",     "category": "Kenyan Foods",       "pack": "KENYA_CORE", "difficulty": "EASY",   "wordCount": 2 },
  { "text": "Mukimo",          "category": "Kenyan Foods",       "pack": "KENYA_CORE", "difficulty": "EASY",   "wordCount": 1 },
  { "text": "Khaligraph Jones","category": "Kenyan Celebrities", "pack": "KENYA_CORE", "difficulty": "MEDIUM", "wordCount": 2 },
  { "text": "Kayole",          "category": "Kenyan Places",      "pack": "KENYA_CORE", "difficulty": "EASY",   "wordCount": 1 },
  { "text": "Nganya",          "category": "Matatu Culture",     "pack": "KENYA_CORE", "difficulty": "EASY",   "wordCount": 1 },
  { "text": "Sema Nanii",      "category": "Kenyan Slang",       "pack": "KENYA_CORE", "difficulty": "MEDIUM", "wordCount": 2 }
]
```

---

## Appendix B — Git Branching Strategy

```
main                    ← always releasable
develop                 ← integration branch
feature/phase-0-setup
feature/phase-1-data
feature/phase-2-sensor
feature/phase-3-viewmodels
feature/phase-4-setup-screens
feature/phase-5-round-game
feature/phase-6-post-round
feature/phase-7-support-screens
feature/phase-8-polish
feature/phase-9-testing
```

Merge each phase branch into `develop` when its acceptance criteria pass. Merge `develop` into `main` only when the full phase group is stable.

---

## Appendix C — Daily Standup Template (Self-Accountability)

```
Date: ___________
Phase: ___________
Yesterday: What did I complete? Which acceptance criteria did I pass?
Today: What am I building? Which acceptance criteria am I targeting?
Blockers: What is slowing me down? Do I need to research anything?
Risk flag: Is any estimate looking wrong? What am I doing about it?
```

---

*Kenyan Charades — Development Plan v1.0*
*Total: 10 Phases · 26 Days · ~140 Hours*

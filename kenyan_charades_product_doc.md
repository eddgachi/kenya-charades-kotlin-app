# Kenyan Charades – Head-Tilt Edition
## Product Requirements Document v2.0

---

## Table of Contents

1. Executive Summary
2. Vision & Core Value Proposition
3. User Personas & Stories
4. Feature Set
   - 4.1 Team & Player Management
   - 4.2 Classic Charades Rules Engine
   - 4.3 Gesture Control System
   - 4.4 Word & Category Packs
   - 4.5 Scoring & Steal Mechanic
   - 4.6 Round Summary & Match History
   - 4.7 Difficulty Modes
   - 4.8 Clue Signal System
   - 4.9 Settings & Accessibility
5. Game Loop
6. Technical Architecture
   - 6.1 Layer Diagram
   - 6.2 Technology Rationale
   - 6.3 Key Classes & Responsibilities
   - 6.4 Database Schema
   - 6.5 Gesture Detection
   - 6.6 Timer as Flow
   - 6.7 Hilt Modules
7. UI / UX Flows
   - 7.1 Navigation Graph
   - 7.2 Screen-by-Screen Descriptions
8. Non-Functional Requirements
9. Testing Strategy
10. Future Enhancements
11. Development Milestones
12. Risks & Mitigations

---

## 1. Executive Summary

**Kenyan Charades – Head-Tilt Edition** is an offline, motion-controlled party game for Android that brings the energy of classic charades to a single-device experience. One player places the phone on their forehead (screen facing the audience), who can then see the word on screen. The guesser tilts their head to respond — **up for correct, down for wrong, left/right to skip** — while the phone tracks every gesture using its built-in sensors.

The game is built around the classic rules of charades: no speaking allowed, team-based play, a strict timer per round, category selection, and the iconic manual clue signals (fingers for syllables, wrist circles for "longer", etc.). It layers on top of that an entirely Kenyan content library — Sheng, Swahili celebrities, counties, foods, matatu slangs, TV shows, and more.

**Target audience:** Campus parties, family gatherings, corporate icebreakers, and social events across Kenya.

**Tech stack:**
Kotlin · Jetpack Compose · Coroutines & Flow · Hilt · Room · DataStore · SensorManager · MVVM + Clean Architecture

---

## 2. Vision & Core Value Proposition

| Pillar | Description |
|--------|-------------|
| **Classic Charades** | Full rule fidelity — teams, silence rule, turn rotation, steal mechanic, category pick |
| **Hands-Free** | Phone on forehead; no buttons needed during a round — just tilt naturally |
| **Culturally Kenyan** | Word packs built from real Kenyan life: slang, celebs, counties, foods, matatus |
| **Offline-First** | 100% functional with zero internet or Bluetooth — one phone, a group of friends |
| **Expressive Gesture Set** | Up · Down · Left · Right · Near-hit combo — richer than a single-axis game |

---

## 3. User Personas & Stories

| Persona | Scenario | Key Needs |
|---------|----------|-----------|
| **Caroline, 22 (student)** | Hosting a campus party in Nairobi | Fast setup, 2–8 players, loud sounds, quick rounds |
| **Brian, 30 (uncle)** | Family gathering in Kericho | Swahili + easy mode, all ages can join, no tech barrier |
| **Zawadi, 26 (HR)** | Corporate icebreaker at work | Professional-safe words, team mode, score board visible |
| **Audience member** | Watching the guesser flail | Clear big word on screen, PASS button accessible, live scores |
| **Guesser** | Phone on forehead, eyes closed | Zero UI interaction needed — just tilt, no accidental presses |
| **Scorekeeper** | Managing the match | Manual score correction, end-round override, steal prompt |

---

## 4. Feature Set

### 4.1 Team & Player Management

- Support **2–8 players**, grouped into **2–4 teams**
- Custom team names; defaults include: *Wakanda*, *Kazi Iendelee*, *Simba Squad*, *Nairobi FC*
- Each team assigned a distinct colour from the Kenyan palette (green, red, black, white, amber)
- Player names optional — team names are sufficient for basic play
- **Turn rotation:** Automatic round-robin across teams after each turn
- Manual score adjustment (±1) per team on the Match Dashboard for false gesture reads
- Team edit allowed between rounds (not mid-round)

---

### 4.2 Classic Charades Rules Engine

The app enforces authentic charades rules as a first-class feature:

#### No-Speaking Rule Reminder
- A prominent banner displays **"🤫 NO SPEAKING – Act Only!"** on the guesser's countdown screen (shown for 3 seconds before phone is flipped to forehead position)
- The round does NOT start until the guesser confirms they are ready by tapping "Place on Forehead"

#### Category Selection
Before each round, the acting player (or team rep) picks a category from the deck. Categories:

**Kenyan Packs (Core):**
- Kenyan Celebrities
- Kenyan Foods & Drinks
- Kenyan Counties & Places
- Kenyan Slang & Sheng
- Kenyan Music & Songs
- Kenyan Football & Sports
- Matatu Culture
- Kenyan TV Shows & Radio
- Kenyan Proverbs (Methali)
- Kenyan Politicians (Party Mode only)

**Classic Packs:**
- Movies & Series
- Animals & Nature
- Actions & Verbs
- Famous People (Global)
- Books & Stories
- Random Mix

#### Clue Signal System (Classic Charades Signals)
A **visual signal guide** is displayed on the audience screen. The audience can request clarification; the guesser uses physical gestures to respond:

| Signal Gesture | Meaning | Visual Guide on Screen |
|----------------|---------|------------------------|
| Hold up N fingers | "N words in the phrase" | 🖐 "How many words?" |
| Tap forearm | "Sounds like…" | 💪 "Sounds like" |
| Rub fingers together | "Shorter word" | ✂️ "Shorter" |
| Stretch hands apart | "Longer word" | ↔️ "Longer" |
| Circle wrist | "Go faster / say again" | 🔄 "Repeat" |
| Touch ear | "Sounds like the whole word" | 👂 "Sounds like" |
| Tap N fingers on wrist | "N syllables" | 🔢 "Syllables" |
| Tap temple | "Think of it differently" | 💡 "Think different" |

> These are displayed as a scrollable **cheat-sheet overlay** the audience can consult by tapping a "?" button on the round screen — without interrupting the timer.

---

### 4.3 Gesture Control System

The guesser places the phone on their forehead. All scoring happens via head tilt — zero button presses required during active guessing.

#### Gesture Map

| Gesture | Action | Score Impact |
|---------|--------|--------------|
| **Tilt Up** (pitch > +threshold°) | ✅ Correct answer | +1 point for current team |
| **Tilt Down** (pitch < –threshold°) | ❌ Wrong / Give up on word | Word skips; no point change (configurable: –1) |
| **Tilt Left** (roll < –threshold°) | ⏩ Skip / Pass | Word skips; –1 point or –5 seconds (configurable) |
| **Tilt Right** (roll > +threshold°) | 💛 Near-hit / "Close" | Word marked as near-hit in round summary; no point |
| **Combo: Up then Down fast** | 🔁 "Undo last" signal | Cancels last gesture (edge case protection) |

#### Gesture Rules
- **Debounce:** Must return to neutral (within ±10° of calibrated zero) before next gesture registers
- **Cooldown:** 400ms minimum between consecutive triggers
- **Calibration:** On-demand "Calibrate" button before placing phone — takes 10-sample average of current orientation as neutral
- **Threshold:** Configurable 15°–35°; default 22°
- **Sensor source:** `Sensor.TYPE_GAME_ROTATION_VECTOR` preferred; fallback to accelerometer + magnetometer fusion

#### Anti-False-Trigger Protections
- Require return to neutral between triggers (prevents laugh-shakes counting as tilts)
- Sensor listener registered only during active round (battery + accuracy)
- Optional vibration confirmation on each registered tilt

---

### 4.4 Word & Category Packs

#### Storage
- All words stored in **Room** database, preloaded from `assets/kenyan_words.json` on first launch
- Duplicate-prevention on seed: checked by `(text, category)` composite unique index

#### Word Structure

```
Word {
  id: Int (PK, auto)
  text: String           // "Nyama Choma"
  category: String       // "Kenyan Foods"
  pack: String           // "KENYA_CORE" | "CLASSIC" | "CUSTOM"
  difficulty: Enum       // EASY | MEDIUM | HARD
  wordCount: Int         // Number of words in phrase (for clue signals)
  isCustom: Boolean
  timesPlayed: Int
  timesCorrect: Int
}
```

#### Word Selection Algorithm
- Per round: draw a shuffled queue of N words from chosen category + difficulty
- Words already played in the current match are deprioritised (not excluded — small decks on small devices)
- Custom words get equal weight to core words

#### Custom Word Manager Screen
- Add / edit / delete custom words
- Assign category, difficulty, and word count
- Import from plain text (comma-separated list)

#### Minimum Pack Sizes (Shipped v1.0)

| Pack | Minimum Words |
|------|--------------|
| Kenyan Celebrities | 80 |
| Kenyan Foods | 60 |
| Kenyan Slang & Sheng | 70 |
| Counties & Places | 47 (all counties + majors) |
| Kenyan Music & Songs | 60 |
| Kenyan Football | 50 |
| Matatu Culture | 40 |
| Kenyan TV Shows | 50 |
| Movies & Series | 80 |
| Animals | 60 |
| Actions | 60 |
| **Total** | **~700+** |

---

### 4.5 Scoring & Steal Mechanic

#### Base Scoring
- **Correct tilt (Up):** +1 point for active team
- **Wrong tilt (Down):** Skip word; no points (configurable penalty: –1)
- **Skip/Pass tilt (Left):** Skip word; no points (configurable penalty: –1 or –5 seconds)
- **Near-hit (Right):** No point; tracked in round summary only

#### Steal Mechanic (Classic Charades)
When a round ends by timeout (not a correct guess), the **other team(s) get one steal attempt:**

1. Round timer hits 0 → round ends
2. **Steal Prompt** appears on screen: *"⚡ STEAL! [Team B] — can you name the last word?"*
3. Stealing team has **10 seconds** (shown with its own countdown)
4. Audience scorekeeper taps ✅ (correct) or ❌ (wrong)
5. Correct steal → +1 point for stealing team
6. Wrong steal → no penalty; play moves to next team

> Steal is optional — configurable ON/OFF in Settings.
> With 3+ teams, only the next team in rotation gets the steal opportunity.

#### Win Condition (Configurable)
- **Target score mode:** First team to reach N points wins (default: 25)
- **Fixed rounds mode:** Most points after N rounds wins (default: 3 rounds per team)
- **Timed match:** Play for X minutes total; most points wins

---

### 4.6 Round Summary & Match History

#### End-of-Round Summary Dialog
Shown after each round, before switching to next team:

```
━━━━━━━━━━━━━━━━━━━━━━━━━
  🔥  WAKANDA'S ROUND
━━━━━━━━━━━━━━━━━━━━━━━━━
  ✅  Correct      7
  ❌  Wrong        2
  ⏩  Skipped      1
  💛  Near-hits    1
  ⚡  Streak       4  (longest run)
  ⏱  Time Left    0s
━━━━━━━━━━━━━━━━━━━━━━━━━
  +7 points  →  Total: 19
━━━━━━━━━━━━━━━━━━━━━━━━━
  [NEXT TEAM]  [VIEW WORDS]
```

Tapping "VIEW WORDS" shows the full list of words attempted with their outcome (✅ / ❌ / ⏩ / 💛).

#### Match History (Room)
Stored persistently. Accessible from the home screen's History tab.

```
Match {
  matchId: String (PK, timestamp-based UUID)
  startTime: Long (epoch ms)
  endTime: Long
  winningTeam: String
  gameMode: String     // TARGET | ROUNDS | TIMED
  difficulty: String
  category: String
}

RoundRecord {
  roundId: String (PK)
  matchId: String (FK)
  teamName: String
  correct: Int
  wrong: Int
  skipped: Int
  nearHits: Int
  longestStreak: Int
  pointsEarned: Int
  wordsAttempted: String  // JSON array of {word, outcome}
  stealEarned: Boolean
  roundDurationSeconds: Int
}
```

---

### 4.7 Difficulty Modes

| Mode | Words Used | Timer | Steal | Wrong Penalty | Audience |
|------|-----------|-------|-------|---------------|----------|
| **Kids** | Easy only | 90s | Off | Off | Hints allowed |
| **Family** | Easy + Medium | 60s | Optional | Off | Signals encouraged |
| **Party** | All | 60s | On | On (–1) | Full rules |
| **Savage** | Hard only | 30s | On | On (–1) | No hints |

Difficulty can be changed between matches only.

---

### 4.8 Clue Signal Guide Integration

The clue signal system (described in 4.2) is surfaced throughout the app:

- **Tutorial screen** (shown once on first launch, revisitable from Help) — animated walkthrough of all 8 signals
- **"?" button** on the RoundGame screen (bottom corner, audience-side) — opens signal cheat-sheet overlay without pausing timer
- **Setup screen tip** — reminder before first round: *"The actor can use hand signals for syllables, word count, and 'sounds like'"*

---

### 4.9 Settings & Accessibility

| Setting | Options | Default |
|---------|---------|---------|
| Tilt sensitivity | 15° – 35° | 22° |
| Left/Right gesture | Skip or Near-hit swap | Skip = Left |
| Wrong tilt penalty | Off / –1 point | Off |
| Skip penalty | Off / –1 point / –5 seconds | –5 seconds |
| Steal mechanic | On / Off | On |
| Timer duration | 30s / 60s / 90s | 60s |
| Steal timer | 5s / 10s / 15s | 10s |
| Sound effects | On / Off / Mute | On |
| Sound volume | Slider | 80% |
| Vibration on tilt | On / Off | On |
| Screen keep-awake | Always on (during round) | On |
| Word font size | 32sp / 40sp / 48sp | 40sp |
| Show signal guide button | On / Off | On |
| Audience hint overlay | On / Off | On |
| Undo last tilt combo | Enable / Disable | Enable |

---

## 5. Game Loop

```
1. HOME SCREEN
   └─ New Game → Team Setup
   └─ History
   └─ Custom Words
   └─ Settings

2. TEAM SETUP SCREEN
   ├─ Enter 2–4 team names (or use defaults)
   ├─ Select number of players (optional)
   ├─ Choose difficulty mode (Kids / Family / Party / Savage)
   └─ Tap "Start Match" → Match Dashboard

3. MATCH DASHBOARD
   ├─ Shows all teams, scores, current turn
   ├─ "Start Round" button → Category Selection
   └─ Tapping a team allows ±1 manual score adjustment

4. CATEGORY SELECTION (acting team picks)
   ├─ Grid of category cards
   ├─ Tap one → Pre-Round Briefing

5. PRE-ROUND BRIEFING (3-second countdown)
   ├─ "🤫 NO SPEAKING – Act Only!"
   ├─ Team name banner
   └─ "Place phone on forehead → Tap READY"

6. ROUND GAME SCREEN (phone on forehead)
   ├─ Large word displayed (audience sees)
   ├─ Circular countdown timer
   ├─ Tilt Up → ✅ Correct → next word
   ├─ Tilt Down → ❌ Wrong → next word (skip)
   ├─ Tilt Left → ⏩ Pass → next word
   ├─ Tilt Right → 💛 Near-hit → next word
   ├─ PASS button (audience)
   ├─ END ROUND button (scorekeeper)
   └─ Timer hits 0 → Round Over

7. STEAL PROMPT (if steal enabled and timer ran out)
   ├─ Display last uncompleted word
   ├─ Next team has 10 seconds to steal
   └─ Scorekeeper taps ✅ or ❌

8. ROUND SUMMARY DIALOG
   ├─ Correct / Wrong / Skipped / Near-hit / Streak
   ├─ Points earned this round
   ├─ "View Words" toggle
   └─ "Next Team" or "Declare Winner" if win condition met

9. WIN CONDITION CHECK
   ├─ Not met → back to Match Dashboard (next team's turn)
   └─ Met → Winner Screen

10. WINNER SCREEN
    ├─ Confetti + winning team name
    ├─ Full scoreboard
    ├─ "Rematch" (same teams, reset scores)
    └─ "New Game" (back to Team Setup)
```

---

## 6. Technical Architecture

### 6.1 Layer Diagram

```
┌──────────────────────────────────────────────────────────────┐
│                     UI Layer (Jetpack Compose)               │
│  HomeScreen · TeamSetup · CategorySelect · MatchDashboard   │
│  RoundGame · StealPrompt · RoundSummary · WinnerScreen      │
│  History · CustomWords · Settings · Tutorial                │
└───────────────────────────┬──────────────────────────────────┘
                            │ StateFlow / Events
┌───────────────────────────▼──────────────────────────────────┐
│                   ViewModel Layer (Hilt)                     │
│  TeamViewModel · MatchViewModel · RoundViewModel            │
│  HistoryViewModel · SettingsViewModel · WordManagerVM       │
└──────┬────────────────────┬────────────────────┬────────────┘
       │                    │                    │
┌──────▼──────┐  ┌──────────▼──────────┐  ┌────▼────────────┐
│  Word       │  │  Match / Round      │  │ Settings        │
│  Repository │  │  Repository         │  │ Repository      │
└──────┬──────┘  └──────────┬──────────┘  └────┬────────────┘
       │                    │                    │
┌──────▼──────┐  ┌──────────▼──────────┐  ┌────▼────────────┐
│   Room DB   │  │  TiltDetector       │  │  DataStore      │
│  (words,    │  │  (SensorManager +   │  │  (Preferences)  │
│  matches,   │  │   GestureFlow)      │  │                 │
│  rounds)    │  └─────────────────────┘  └─────────────────┘
└─────────────┘
```

### 6.2 Technology Rationale

| Technology | Use |
|------------|-----|
| **Kotlin** | Primary language |
| **Jetpack Compose** | All UI screens — declarative, fast iteration, animation support |
| **Coroutines & Flow** | Sensor event streams, timer countdown, database ops |
| **Hilt** | Dependency injection — ViewModels, repositories, sensor service |
| **Room** | Word decks, match history, custom words |
| **DataStore (Proto)** | User preferences: sensitivity, sounds, timer, steal rules |
| **SensorManager** | Raw rotation vector → pitch + roll for 4-direction gesture |
| **Retrofit** | Placeholder — not used in v1; reserved for future cloud word packs |
| **Lottie (optional)** | Winner screen confetti animation |
| **MVVM + Clean** | Testability, separation of concerns |

### 6.3 Key Classes & Responsibilities

```kotlin
// 4-direction gesture detection
sealed class TiltGesture {
    object Up : TiltGesture()
    object Down : TiltGesture()
    object Left : TiltGesture()
    object Right : TiltGesture()
    object Neutral : TiltGesture()
    object NearHitCombo : TiltGesture()  // Up→Down within 300ms
}

class TiltDetector @Inject constructor(
    private val sensorManager: SensorManager,
    private val settingsRepo: SettingsRepository
) {
    val gestureEvents: SharedFlow<TiltGesture>
    fun startListening()
    fun stopListening()
    fun calibrateNeutral()       // 10-sample average
    private fun computePitchRoll(rotationVector: FloatArray): Pair<Float, Float>
}

// Round state machine
sealed class RoundState {
    object Idle : RoundState()
    object PreRound : RoundState()             // "No Speaking" banner
    data class Active(                         // Gesture detection live
        val currentWord: Word,
        val timeLeft: Int,
        val score: RoundScore
    ) : RoundState()
    data class StealOpportunity(               // Steal countdown
        val stealingTeam: Team,
        val lastWord: Word,
        val timeLeft: Int
    ) : RoundState()
    data class Ended(val summary: RoundSummary) : RoundState()
}

@HiltViewModel
class RoundViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val tiltDetector: TiltDetector,
    private val timerFactory: TimerFactory,
    private val settingsRepo: SettingsRepository
) : ViewModel() {
    val roundState: StateFlow<RoundState>
    fun startRound(team: Team, category: String)
    fun endRound()
    fun confirmSteal(correct: Boolean)
    fun undoLastGesture()
}

// Match orchestration
@HiltViewModel
class MatchViewModel @Inject constructor(
    private val matchRepository: MatchRepository
) : ViewModel() {
    val teams: StateFlow<List<Team>>
    val currentTeamIndex: StateFlow<Int>
    val matchStatus: StateFlow<MatchStatus>   // ONGOING | WON
    fun addPointsToCurrentTeam(delta: Int)
    fun nextTeam()
    fun endMatchAndSave()
    fun adjustScoreManually(teamId: Int, delta: Int)
}

// Word queue manager
@Singleton
class WordRepository @Inject constructor(
    private val wordDao: WordDao
) {
    fun buildRoundQueue(category: String, difficulty: Difficulty, batchSize: Int = 30): Flow<List<Word>>
    fun markPlayed(wordId: Int, outcome: WordOutcome)
    fun addCustomWord(word: Word)
    suspend fun seedFromAssets(context: Context)
}

// CountDown timer as Flow
class TimerFactory @Inject constructor() {
    fun countdown(seconds: Int): Flow<Int> = flow {
        for (i in seconds downTo 0) {
            emit(i)
            delay(1_000L)
        }
    }.flowOn(Dispatchers.Default)
}
```

### 6.4 Database Schema (Room)

**Table: `words`**

| Column | Type | Notes |
|--------|------|-------|
| id | INTEGER PK | Auto |
| text | TEXT | "Nyama Choma" |
| category | TEXT | "Kenyan Foods" |
| pack | TEXT | "KENYA_CORE" / "CLASSIC" / "CUSTOM" |
| difficulty | TEXT | "EASY" / "MEDIUM" / "HARD" |
| word_count | INTEGER | Number of words in phrase |
| is_custom | INTEGER | 0/1 boolean |
| times_played | INTEGER | |
| times_correct | INTEGER | |

**Table: `matches`**

| Column | Type | Notes |
|--------|------|-------|
| match_id | TEXT PK | Timestamp UUID |
| start_time | INTEGER | Epoch ms |
| end_time | INTEGER | |
| winning_team | TEXT | |
| game_mode | TEXT | TARGET / ROUNDS / TIMED |
| difficulty | TEXT | |

**Table: `round_records`**

| Column | Type | Notes |
|--------|------|-------|
| round_id | TEXT PK | |
| match_id | TEXT FK | → matches.match_id |
| team_name | TEXT | |
| correct | INTEGER | |
| wrong | INTEGER | |
| skipped | INTEGER | |
| near_hits | INTEGER | |
| longest_streak | INTEGER | |
| points_earned | INTEGER | |
| steal_earned | INTEGER | 0/1 |
| words_attempted | TEXT | JSON: [{word, outcome}] |
| round_duration_sec | INTEGER | |

**Table: `custom_words`** (view over `words` where `is_custom = 1` — no separate table needed)

### 6.5 Gesture Detection (4-Direction)

```kotlin
class TiltDetectorImpl @Inject constructor(
    private val sensorManager: SensorManager
) : TiltDetector {
    private val _gestureEvents = MutableSharedFlow<TiltGesture>()
    override val gestureEvents: SharedFlow<TiltGesture> = _gestureEvents.asSharedFlow()

    private var neutralPitch = 0f
    private var neutralRoll = 0f
    private var canTrigger = true
    private var threshold = 22f
    private var lastGestureTime = 0L
    private var lastGesture: TiltGesture = TiltGesture.Neutral

    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val (pitch, roll) = computePitchRoll(event.values)
            val dp = pitch - neutralPitch
            val dr = roll - neutralRoll
            val now = SystemClock.elapsedRealtime()

            if (canTrigger && (now - lastGestureTime) > 400L) {
                val gesture = when {
                    dp > threshold  -> TiltGesture.Up
                    dp < -threshold -> TiltGesture.Down
                    dr < -threshold -> TiltGesture.Left
                    dr > threshold  -> TiltGesture.Right
                    else            -> null
                }
                gesture?.let {
                    // Detect Near-Hit combo: Up→Down within 300ms
                    val combo = it == TiltGesture.Down &&
                        lastGesture == TiltGesture.Up &&
                        (now - lastGestureTime) < 300L
                    _gestureEvents.tryEmit(if (combo) TiltGesture.NearHitCombo else it)
                    canTrigger = false
                    lastGestureTime = now
                    lastGesture = it
                }
            } else if (abs(dp) < 10f && abs(dr) < 10f) {
                canTrigger = true
            }
        }

        private fun computePitchRoll(rotVector: FloatArray): Pair<Float, Float> {
            val rotMatrix = FloatArray(9)
            val orientation = FloatArray(3)
            SensorManager.getRotationMatrixFromVector(rotMatrix, rotVector)
            SensorManager.getOrientation(rotMatrix, orientation)
            val pitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
            val roll = Math.toDegrees(orientation[2].toDouble()).toFloat()
            return Pair(pitch, roll)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }
}
```

### 6.6 Hilt Modules

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideSensorManager(@ApplicationContext ctx: Context): SensorManager =
        ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "charades.db").build()

    @Provides
    fun provideWordDao(db: AppDatabase): WordDao = db.wordDao()

    @Provides
    fun provideMatchDao(db: AppDatabase): MatchDao = db.matchDao()

    @Provides @Singleton
    fun provideDataStore(@ApplicationContext ctx: Context): DataStore<Preferences> =
        PreferencesDataStore.create(ctx, "charades_prefs")
}
```

---

## 7. UI / UX Flows

### 7.1 Navigation Graph

```
SplashScreen (seed word decks on first launch)
    ↓
HomeScreen
    ├──→ TeamSetupScreen
    │       ↓
    │   DifficultySelectScreen
    │       ↓
    │   MatchDashboardScreen ←──────────────────────┐
    │       ↓                                        │
    │   CategorySelectScreen                         │
    │       ↓                                        │
    │   PreRoundBriefingScreen                       │
    │       ↓                                        │
    │   RoundGameScreen (motion input)               │
    │       ↓                                        │
    │   StealPromptOverlay (conditional)             │
    │       ↓                                        │
    │   RoundSummaryDialog ──────────────────────────┘
    │       ↓ (match over)
    │   WinnerScreen
    │       ↓
    │   Rematch / New Game
    │
    ├──→ HistoryScreen → MatchDetailScreen
    ├──→ CustomWordsScreen
    └──→ SettingsScreen
         └──→ TutorialScreen (also shown on first launch)
```

### 7.2 Screen-by-Screen Descriptions

#### HomeScreen
- App title + Kenyan flag colour treatment (red/green/black)
- Large "NEW GAME" CTA button
- Secondary: History · Custom Words · Settings
- Fun tagline: *"One phone. Zero shame. All Kenyan."*

#### TeamSetupScreen
- Dynamic list of OutlinedTextField cards (team names)
- "+ Add Team" (max 4) · remove icon per team
- Player count selector (2–8, optional)
- "Start Game" (≥2 teams) → goes to DifficultySelect

#### DifficultySelectScreen
- 4 mode cards: Kids · Family · Party · Savage
- Each card shows: timer length, steal on/off, penalty on/off, word types
- One-tap selection

#### MatchDashboardScreen
- Top banner: current team's colour + "🎯 [Team]'s turn to act"
- Score cards for all teams (large font, team colour)
- Buttons: **Start Round** · Edit Teams · Settings
- Manual ±1 per team (accessible via long-press on score card)

#### CategorySelectScreen (Acting team picks)
- Grid of category cards (icon + name)
- Selecting a category immediately navigates to PreRoundBriefing

#### PreRoundBriefingScreen
- Full-screen, team colour background
- "🤫 NO SPEAKING – Act Only!"
- 3-second animated countdown
- "Ready — Place Phone on Forehead" button (starts round)

#### RoundGameScreen (Phone on forehead — audience sees this)
- **Full-screen, dark background**
- Word in **40–48sp**, high contrast white
- Category label (subtle, top-left)
- Circular progress timer (prominent, centre-top)
- Streak indicator: "🔥 3 in a row!" appears after 3 correct tilts
- Small **PASS** button (bottom-left, audience accessible)
- Small **END ROUND** button (bottom-right, scorekeeper)
- **"?" button** (top-right) → Signal Cheat Sheet overlay (no timer pause)
- `WindowManager.FLAG_KEEP_SCREEN_ON` enforced

#### StealPromptOverlay (Conditional — shown in-place over dashboard)
- "⚡ STEAL OPPORTUNITY!" banner (amber/gold)
- Last uncompleted word displayed large
- 10-second steal countdown
- Team name: "[Team B] — can you guess it?"
- Scorekeeper buttons: ✅ Correct (steals point) · ❌ Wrong

#### RoundSummaryDialog
- Scoreboard-style card: Correct / Wrong / Skipped / Near-hits / Streak
- Points earned this round + new total
- "View Words" expandable section
- "Next Team →" button

#### WinnerScreen
- Confetti animation (Lottie / Compose Canvas)
- Kenyan flag colours dominant
- Winning team name (large, bold)
- Full match scoreboard
- "🔁 Rematch" · "🏠 New Game"

---

## 8. Non-Functional Requirements

| Requirement | Target |
|-------------|--------|
| **Gesture latency** | < 50ms from tilt to word change |
| **UI frame rate** | 60fps sustained on mid-range Android (Tecno, Infinix) |
| **Offline** | 100% functional — zero internet dependency |
| **Battery** | Sensor listener active only during round; stops on suspend |
| **Storage** | < 15MB for all word packs; < 2MB for match history |
| **Android support** | API 26 (Android 8.0) and above |
| **Word font size** | Minimum 36sp; configurable to 48sp |
| **Contrast ratio** | ≥ 7:1 (WCAG AAA) on round screen |
| **Screen keep-awake** | Enforced during active rounds |
| **Crash-free rate** | ≥ 99.5% (target for sideloaded APK) |
| **Cold start time** | < 2 seconds on Tecno Spark class device |

---

## 9. Testing Strategy

| Test Type | Tools | Scope |
|-----------|-------|-------|
| **Unit** | JUnit 5 · MockK · Turbine | ViewModels, Repositories, Timer Flow, Gesture logic |
| **Integration** | Room in-memory | Word queries, match save/load, round records |
| **UI** | Espresso + Compose Testing | Screen navigation, button interactions, dialogs |
| **Sensor simulation** | Robolectric + mock `SensorEvent` | Tilt triggers, debounce, combo detection |
| **Manual** | Real devices | Pixel 6 · Tecno Spark · Samsung A-series |
| **Manual — Gesture** | Phone on tester's forehead | Threshold tuning, false-trigger rate, Kids vs Savage mode |
| **Accessibility** | TalkBack + contrast check | Font size, touch targets, colour contrast |

---

## 10. Future Enhancements (Post v1.0)

| Enhancement | Notes |
|-------------|-------|
| **Downloadable Word Packs** | Retrofit + cloud endpoint; paid premium packs (e.g., "Nairobi Socialites", "Kikuyu Proverbs") |
| **Audience Voting Mode** | Each audience member has a phone; majority vote counts the answer |
| **Nearby Connections** | Google Nearby API for multi-device audience participation |
| **Voice Hint Mode** | TTS reads a one-word audio hint after a configurable delay |
| **Firebase Leaderboards** | Cross-device match history and national rankings |
| **Dark Mode** | System theme integration |
| **Animated Charades Tutorial** | Video-style walkthrough with a 3D character acting out signals |
| **Head-Band Accessory** | Bluetooth-connected band for more reliable phone mounting |
| **Web App** | PWA version for group play without Android device |
| **Word Contribution** | Community-submitted words with moderation queue |

---

## 11. Development Milestones (8 Weeks, 1 Developer)

| Week | Deliverable |
|------|-------------|
| **1** | Project setup: Compose + Hilt + Room + DataStore + navigation graph; seed 700+ words from JSON |
| **2** | Team setup screen, difficulty select, match dashboard with manual score adjustment |
| **3** | 4-direction TiltDetector (pitch + roll), calibration screen, gesture unit tests |
| **4** | RoundGameScreen: word display, timer Flow, gesture-to-score pipeline, near-hit combo |
| **5** | Category selection, pre-round briefing, steal prompt logic, round summary dialog |
| **6** | Winner screen (confetti), match history, custom word manager |
| **7** | Settings screen, signal cheat-sheet overlay, tutorial screen, all difficulty modes |
| **8** | Device testing (Tecno/Samsung/Pixel), threshold tuning, crash fixes, APK release |

---

## 12. Risks & Mitigations

| Risk | Likelihood | Mitigation |
|------|-----------|------------|
| False tilt triggers from laughing/walking | High | Require neutral return + 400ms cooldown; tunable threshold |
| Left/right gesture conflicts with head-on-forehead posture | Medium | Allow left/right gesture swap in settings; default skip = left |
| Phone falls off forehead | Medium | UI reminder: *"Hold gently or use a headband"*; vibration confirms each tilt |
| Small word decks exhaust quickly | Medium | 700+ words shipped; deprioritise (not exclude) played words |
| Steal mechanic confuses casual players | Low | Steal is ON by default but configurable; tutorial explains it |
| Sensor accuracy varies by device | High | User-adjustable threshold; debug tilt meter available in settings |
| Word inappropriate for kids mode | Low | Manual `difficulty` tagging; Kids mode filters EASY-only |
| Screen timeout kills round | Low | `FLAG_KEEP_SCREEN_ON` enforced on RoundGameScreen |
| Roll axis unreliable on budget phones | Medium | Fallback: disable left/right gesture if rotation vector unavailable; only up/down |

---

## Appendix A: Sample Word Packs (Kenyan)

### Kenyan Slang & Sheng (Sample)
Slay queen · Mathee wa mitaa · Kaa rada · Sijui boss · Thao · Nganya · Noma sana · Utado nini · Fiti · Oshago · Mshene · Kudos · Madem · Manyake · Ngamia · Chali · Umbwakni · Cheza chini

### Kenyan Foods (Sample)
Nyama Choma · Ugali na Sukuma Wiki · Githeri · Pilau · Mutura · Mandazi · Chapati · Mahindi Choma · Matumbo · Mukimo · Samosa · Kachumbari · Wali wa Nazi · Nyoyo · Omena · Mtura

### Kenyan Celebrities (Sample)
Sauti Sol · Lupita Nyong'o · Willy Paul · Bien · Khaligraph Jones · Akothee · Eric Omondi · Muthoni Drummer Queen · King Kaka · Nameless · Fena Gitu · Esther Musila · DJ Mo · DNG

### Kenyan Counties & Places (Sample)
Nairobi · Mombasa · Kisumu · Nakuru · Eldoret · Thika · Malindi · Lamu · Nanyuki · Nyeri · Kitui · Garissa · Voi · Bungoma · Kakamega

### Matatu Culture (Sample)
Nganya · Tout · Makanga · Stage · Mathree · Terminus · Kaa radar · Kaa chonjo · Fare strike · Njeri side · Huruma · CBD · Molo line · Namba nne

---

*End of Document — Kenyan Charades PRD v2.0*

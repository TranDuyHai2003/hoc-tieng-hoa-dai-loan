# Android app: architecture and contracts

This is a native Android port of the PWA in `../app/` (vanilla JS). It teaches Taiwan Mandarin with traditional characters along the TOCFL roadmap.

- UI language: Vietnamese.
- Package: `app.hoctienghoa.dailoan`.
- Stack: Kotlin, Jetpack Compose, Material 3, navigation-compose, kotlinx-serialization and WorkManager.
- No Room or KSP. All state lives in one JSON file (`state/Store.kt`).

## Source of truth

| Area | Web source | Android |
|---|---|---|
| Course data | `app/data_*.js`, `roadmap.js`, `tips.js`, `chardecomp.js`, `charmap.js` | exported by `../tools/export_android.js` to `assets/content/*.json`, loaded by `data/Content.kt` |
| Pinyin and score | `app/pinyin.js` | `core/pinyin/Pinyin.kt` |
| Tone (pitch) | `app/tone.js` | `core/audio/Audio.kt` |
| Plan, SRS, quiz | `app/app.js` (daySpec, srs*, make*Quiz, runOrderQ, ...) | `plan/*.kt`, `core/srs/Srs.kt` |
| Character analysis | `app/app.js` (charPanelHtml, CHARINFO, hvRule, families) | `chars/CharData.kt`, `ui/chars/` |
| Screens and blocks | `app/app.js` (render*, block*) | `ui/screens/`, `ui/blocks/` |

The way the web app teaches is the specification: day structure, pass conditions and thresholds (`settings.speakPass`, `settings.quizPass`). Port that behaviour, then improve it with native capabilities:

- AudioRecord live pitch;
- an exact model contour from TTS `synthesizeToFile`;
- an offline on-device recognizer;
- haptics;
- notifications;
- a bundled stroke order.

## File ownership (parallel agents)

| Owner | Files |
|---|---|
| A | `core/pinyin/`, `core/srs/`, `plan/`, tests in `src/test/.../core`, `src/test/.../plan` |
| B | `core/audio/`, `core/speech/`, tests in `src/test/.../audio` |
| C | `ui/speak/`, `ui/chart/`, `ui/pron/`, `assets/content/pronunciation.json` |
| D | `chars/`, `ui/chars/`, `assets/strokes/` |
| E1 | `ui/screens/`, `notify/`, `MainActivity.kt`, `App.kt`, `AndroidManifest.xml`, `res/`, `ui/common/Common.kt`, `ui/theme/` |
| E2 | `ui/blocks/` |

Rules for every owner:

- **Only edit files you own.** You may add new files inside your own packages.
- **Public signatures in the stubs are contracts.** Keep them. Adding overloads, parameters with defaults, or new public functions is fine. If a contract truly must change, change it in a backward-compatible way and record the change in the "Contract changes" section below.
- **Need something from another owner's file?** Write a private helper in your own file instead.
- **Shared files are frozen except for additions.** `data/Content.kt`, `state/*.kt` and `AppGraph.kt` may receive small additive changes only (new fields with defaults), and only with a note in the log below.

## Building (strict)

Builds must be serialized and kept within limits. The machine has 12 cores and 15 GB RAM, and several agents share it.

```
cd android && flock /tmp/claude-1000/s/627337463644/scratchpad/locks/gradle.lock ./gradlew :app:compileDebugKotlin --offline --console=plain -q 2>&1 | grep -E "^e: |warning:.*unused" | head -40
```

- Never run gradle without the `flock` prefix.
- Never run `--stop`, `clean`, or anything that kills the shared daemon.
- Unit tests: `flock ... ./gradlew :app:testDebugUnitTest --offline --tests 'app.hoctienghoa.dailoan.core.*'` (filter to your own tests).
- **The whole module compiles together.** Always write complete, compilable files. Never leave a file broken between edits.
- **An error in a file you do not own** means its owner is mid-edit. Ignore it, retry after a minute or two, and judge your own work by filtering the errors to your own paths.
- **Kotlin block comments nest.** Never write `/*` inside a comment (for example "content/*.json").

## Runtime services

- `Graph.tts`, `Graph.recognizer`, `Graph.recorder`, `Graph.modelContour`.
- `Store.s` holds the mutable AppState.
- Call `Store.changed()` after every mutation. This bumps `Store.rev` and debounces the save.
- To observe state in Compose: `val rev by Store.rev.collectAsState()`, then read `Store.s` (reading `rev` triggers recomposition).

## Contract changes log
(append: owner, file, change)
- E1, ui/screens (hosting contract for E2): `TaskBlock`, `Flashcards` and `PairDrill` are each hosted in a bounded `fillMaxSize` area (system insets already applied, no outer verticalScroll/LazyColumn). Blocks must scroll their own content. The `task` passed to `TaskBlock` is a stable snapshot taken when the route opens (its `prog` does not update): read live progress from `Store`/`Plan`. The task host adds no chrome of its own: TaskBlock draws its own frame inside the inset-padded area, and the bottom nav is hidden. On close it pops back and celebrates a newly finished day/week itself, so blocks don't need to.
- E1, ui/common/Common.kt (additions): `Toaster.show(msg)` (global snackbar), `Celebrate.fire(emoji, title, sub)` (full-screen confetti overlay), `ProgressRing(frac, ...)`, `ExpandableCard(title, ...)`. The "+N XP" toast and the "daily goal reached" celebration are automatic whenever `Store.xpToday()` increases, so blocks should just call `Store.logActivity(xp)`.
- E1, ui/screens (hosting contract for C/D): `PronunciationScreen()` and `CharReview(s, Modifier.fillMaxSize())` get a bounded full-size area, so they must scroll themselves. `CharLookup()` sits inside a LazyColumn item (tab Mẹo), and `MicCheck()` sits inside a verticalScroll Column (tab Thêm): neither may use verticalScroll or LazyColumn at its own root.
- A, `plan/QuizGen.kt`: `Question` gained optional fields `hint` (small muted instruction line), `note` (extra line after answering, e.g. "Từ: 媽媽 · …"), and `speakAfter` (text to speak after answering; empty means `ansH`). New members: `QuizGen.rnd`, `TIME_WORDS`, `tokenize(str)`, and `weekPairs(s)`, which returns this week's confusable pairs to pass as `pairDrill(pref)`.
- A, `core/srs/Srs.kt`: new members `DAY`, `FORGET_DELAY`, `next(card, g, now)` (pure SM-2 step), `nextInterval(card, g)`, and `weekReview(s, n = 15)`, which is the queue for CARDS mode "weak" (the week's cards plus the n weakest cards). `ivLabel(id, 0)` returns "10 phút".
- A, `core/pinyin/Pinyin.kt`: new `hanChars(str)`, matching the web version (BMP only).
- A, new file `plan/CourseIndex.kt`: `CourseIndex.get()` provides `newChars`/`newCharsOf(sid, part)` (web NEW_CHARS; `part` is 'A', 'B', or anything else for the whole week), `charFirst` (CHAR_FIRST), `charPy`, `charHv`, and `wordSet`.
- D, `chars/CharData.kt`: added (all additive) `newCharsAll(sid)` (also `newChars(sid, part)` with part other than 'A'/'B' = whole week), `courseChars()`, `compInfo(ch)`, `hasRadical(ch)`, `contextSyllables(word)`, `related(ch, exclude, limit)`, `twStrokeOrderDiffers(ch)`; `FirstUse.head` (word without "/…" or "(…)"); `CharInfo.hasPhonetic`.
- D, `ui/chars/`: `StrokeOrder` moved to `StrokeOrder.kt` (same package and signature) and gained `startInQuiz = false`, `autoPlay = true`, `boxSize = 220.dp`. `CharPanel` gained `strokesOpen = false`. `CharPanelToggle` gained `full = null`, `onWritten = null`. `CharReview` gained `part: Char = '*'` ('A'/'B' = half-week) and `onWritten: ((String) -> Unit)? = null` (called once per character written in the writing quiz; the caller records progress, e.g. `DayState.chars`). New: `CharFamiliesView(chars, uptoIndex)` (same-radical groups and phonetic families), `StrokeRepo` (`suspend get(ch)`, `peek(ch)`; loads `assets/strokes/strokes.json` lazily on Dispatchers.IO, cached).
- B, `core/audio/`: `VoiceRecorder` moved to new file `core/audio/Recorder.kt` (same package and signature; adds `VoiceRecorder.SR = 16000`). `PitchPoint.st` = `12·log2(f0/100)` (semitones re 100 Hz), `tMs` = start of the 35 ms analysis frame, hop 10 ms. `RecEvent.Pitch.points` are INCREMENTAL (only new points since the previous Pitch event; append them), timed from the start of the recording. `Started` is emitted after ~0.2 s noise calibration ("speak now"), as on the web. New: `PitchTracker.smooth(points, minRun = 3)`, `PitchTracker.modelCurve(samples, sr): ModelCurve?`, `ToneAnalyzer.templateHalfThird()`, `ToneAnalyzer.learnVoice(pitchRef, mean)` (web's S.pitch sliding mean; caller then calls `Store.changed()`), `Wav.write(f, samples, sr, normalize)`, `Wav.decode(bytes)`, `ContourCompare.MIN_VOICED`. `ModelCurve.points` start at t = 0 at the first voiced point and end at the last voiced point; `durationMs` = that voiced span. `ToneAnalyzer.analyze(..., ref)` takes `Store.s.pitch.mean` (null until 6 measurements).
- B, `core/speech/Speech.kt`: `Tts` adds `suspend awaitReady(timeoutMs = 5000)`, `currentVoiceName()`, `voiceLabel(name)`. `ready` = engine initialised (may be true without Chinese; check `hasChinese()`). `speak` `onDone` also fires (on main) when interrupted, on error, or when there is no TTS. `synthesizeToFile` uses a second TTS instance (not interrupted by `speak`); the caller deletes the file. `Recognizer` adds `hasOnDevice()` and `Recognizer.errorMessage(code)`; `start()` auto re-listens on silence for up to ~12 s, then sends `NoSpeech`; it falls back from the on-device recognizer to the default one if zh-TW is unsupported on-device. `ModelContourCache.get(text, slow: Boolean)` overload.
- E2, `ui/blocks/Blocks.kt`: `TaskBlock`, `Flashcards(queue, onDone)` and `PairDrill(pref, onDone)` keep their signatures (trailing-lambda calls work). Added the overload `Flashcards(queue, modifier, showEnd = true, onProgress = null, onDone)`. `Flashcards` remembers only its first queue, so recomputing the list at the call site does not reset it. It shows its own "🎉 Xong lượt" panel; `onDone` fires on "Tiếp tục". `PairDrill` shows the result with "Làm lại", calls `onDone(correct)` when the result appears, and calls `Store.logActivity()`. It fills the height it is given (max 680 dp when unbounded).
- E2, `TaskBlock`: draws its own full-screen chrome (✕ + progress bar + bottom check button + completion screen with XP). Hosts should not add a second top bar. It installs a `BackHandler` that calls `onClose`, and stops TTS when disposed. A LEARN task, once finished, switches in place to the first unfinished WORDS task of the day. The SPEAK task with id `shadow` opens a dedicated shadowing screen.
- E2, recordings: `SelfBlock` saves recordings to `filesDir/recordings/<id>.wav` and appends `RecordingMeta(id, file = absolute path, label, at = id)` to `Store.s.recordings`.
- E1, ui/screens navigation: routes are `home`, `session`, `review`, `pron`, `tips`, `more` (tabs), plus `session/{sid}`, `task/{sid}/{day}/{taskId}` (taskId is Uri-encoded) and `charreview/{sid}?day={day}`. From the char-review route, `CharReview.onWritten(ch)` sets `Store.day(sid, day).chars[ch] = true` and calls `Store.changed()`; `day` is the day selected in the session screen, or `Plan.currentDay`. `AppNav` (`openSession`, `openTask`, `openCharReview`, `goTab`, `back`) is public within ui/screens.
- E1, notify/Reminder.kt: `Reminder.sync(ctx)` keeps a unique periodic job (`daily_reminder`, every 24 h, initial delay to hh:mm) and re-enqueues it only when the hour or minute changes. MainScreen calls it whenever the reminder settings change. `ReminderWorker` posts to channel `nhac_hoc` ("Nhắc học") only if `Store.s.log[today]` is missing. Other helpers: `Reminder.showIfNeeded(ctx, ignoreStudied)`, `cancelShown`, `canNotify`, `ensureChannel` (called in App.onCreate).
- C, `ui/speak/SpeakPractice.kt`: signature unchanged. It runs the recognizer and the recorder one after the other, never at the same time. Only one widget holds the mic at a time: `internal object ActiveMic { take(owner, cancel); release(owner) }`, and taking the mic cancels the previous owner. `onScore` fires for tone grades, recognizer scores and self-grades (Đạt = speakPass, Gần = speakPass−15, Chưa = 30). The intonation % ("📈 So ngữ điệu") never calls `onScore`. "💾 Lưu bản ghi" saves to `filesDir/recordings/rec_<ts>.wav` and adds `RecordingMeta(ts, absolutePath, hanzi, ts)`, the same convention E2 uses. The pitch reference is updated through `ToneAnalyzer.learnVoice`.
- C, new file `ui/speak/MicSupport.kt` (public): `rememberMicGate()`/`MicGate` (`run(action)` requests RECORD_AUDIO in place, `granted`, `denied`, `openAppSettings()`), `MicDeniedNote(gate)`, `rememberVoicePlayer()`/`VoicePlayer` (MediaPlayer for WAV files), `playModelThenMine(text, player, wav)`, `MIC_HELP` (troubleshooting lines) and `MicHelp(open)`.
- C, `ui/chart/ToneCharts.kt`: the 3 contracts are kept and gained trailing defaults. `LiveToneChart(..., windowMs = 1500f, height = 160.dp, hint)`. `ToneShapeChart(..., height)`. `ContourCompareChart(..., similarity: Int? = null, labels: List<String> = emptyList(), ref = Store.s.pitch.mean, height)`. New: `ChartLegend(modelLabel, userLabel, extra)`, `ToneSequenceChart(tones, modifier, height, labels, crossed)` (tones 1..4, 5 = neutral, 6 = half-third; an illustration that needs no recording), `toneTemplate(t)`, `toneLevel(t)`, `chaoLevelSt(k)`, `normalizeContour(points, n)`, `syllableBoundaries(points)`. The Y axis is semitones relative to `Store.s.pitch.mean`, with 5 faint Chao guide lines; level 3 is the normal voice and each level is 2 st.
- C, `ui/pron/`: `PronunciationScreen(section: Int = 0)` (0 tones, 1 initials, 2 finals, 3 sandhi, 4 Vietnamese mistakes) scrolls itself. `MicCheck()` moved to `MicCheck.kt` (same package and signature); its root is a plain Column. New public composables: `MouthDiagram(keys, modifier, air, aspirated, voiced, labels, stepMs, step = -1, lipInset = true, contactLabel = null)` (sagittal section, animated between poses, with a pulsing contact dot and a Vietnamese label), `LipView(states, step)` (front view of the lips), `PaperStrip(aspirated)`, `rememberArticulationPlayer(n, key)` (a shared step so the section and lips move together), `MouthPoses` / `Pose` / `Airflow`, and `PronContent.load(ctx)` / `PronContent.sound(ctx, id)` with `PronData`, `PronSound` and `LipState` (schema for `assets/content/pronunciation.json`). Pronunciation practice awards 2 XP through `Store.logActivity(2)` the first time each example passes, once per app run.
- C, new package `core/feedback/` (`SpeechFeedback.kt`, pure logic with JVM tests in `src/test/.../core/feedback/`): `toneIssues(pts, rel, target, model?)` and `contourIssues(user, model, bounds, labels, tones)` both return `PitchIssue(syl, seg, st, text, mark: SegMark?)`. They split each syllable into start/middle/end, flag deviations of ≥1.5 st (single syllable) or ≥2 st (sentence), and check overall height against ref+LEVEL and pitch range. Other functions: `diagnose(targets, matched, heardAt, spoken?)` gives a per-syllable initial/final/tone diagnosis with a Vietnamese fix and a pronunciation.json sound id; `soundsLike(base, tone, vocab, charmap)`; `toneFix`, `initialFix`, `finalFix`; `similarWords`; `sandhiNotes`; `spokenTones` (the tone after sandhi, so ASR doesn't flag ní in 你好); `tags`; `markToNum`. `SegMark(from, to, dir)` gives fractions of the length-normalised time axis.
- C, `ui/speak/FeedbackPanel.kt` (new): `FeedbackPanel(report, modifier, compact)` is the 4-part Vietnamese feedback panel. In compact mode it starts as a summary line with "Xem nhận xét chi tiết". "Xem cách đặt lưỡi" expands an inline `ArticulationView`, and similar words get 🔊 buttons. `FeedbackBuilder.forTone/forSr/forContour` build a `FeedbackReport` and must run off the main thread. SpeakPractice shows the panel automatically after tone grading, ASR scoring and 📈 So ngữ điệu (and after self-grading of sentences when a TTS model exists).
- C, `ui/chart/ToneCharts.kt`: `ToneShapeChart(..., marks: List<SegMark> = emptyList())` and `ContourCompareChart(..., marks = emptyList())` shade problem segments (red = too low ↑, orange = too high ↓). New `contourBounds(user, model, n)` uses the same syllable boundaries the chart draws.
- C, `ui/pron/PronContent.kt`: `PronMistake` gains `id: String = ""` and `tags: List<String> = emptyList()` (tags `init:x`, `fin:x`, `tone:n`, `sandhi`; set in pronunciation.json). `ArticulationView(sound)` in PronunciationScreen.kt is now `internal`.

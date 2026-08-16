# Kotlin/Markdown Text Editor with Incremental Version Control

IS2205 Mini-Project — native Android (Kotlin), no Compose, XML layouts + ViewBinding-free
manual `findViewById` for simplicity/grading transparency.

## What's implemented against the spec

| Requirement | Where |
|---|---|
| Open/New/Save/Save As + encoding | `filemanager/FileManager.kt`, `ui/EditorActivity.kt` |
| Recent files sidebar (single-active-file) | `ui/MainActivity.kt` + `DrawerLayout` in `activity_main.xml` |
| Word wrap, undo/redo, find & replace | `ui/EditorActivity.kt`, `editor/UndoRedoManager.kt` |
| Kotlin keyword highlighting | `highlighting/KotlinHighlighter.kt` + `assets/keywords_kotlin.txt` |
| Markdown highlighting + preview | `highlighting/MarkdownHighlighter.kt`, Markwon in `EditorActivity.togglePreview` |
| Crash-recovery autosave (10s) | `crashrecovery/AutosaveManager.kt` |
| Read-only flag | `FileEntity.isReadOnly`, toggled from editor toolbar |
| Delta-based versioning, no duplication | `versioning/DiffEngine.kt` (java-diff-utils) + `versioning/VersionRepository.kt` |
| Diff view / rollback | `ui/DiffViewActivity.kt`, `ui/VersionHistoryActivity.kt` |
| Local DB (Room) | `data/AppDatabase.kt`, `FileEntity`, `VersionEntity`, DAOs |

## How the versioning system works (for your report)

1. **v1** is stored in full as `FileEntity.baseContent` — this is the *only* full copy kept
   long-term besides the live "currentContent" cache.
2. **Every save after that** calls `DiffEngine.createPatch(previous, new)`, which uses
   `java-diff-utils`'s `DiffUtils.diff()` + `UnifiedDiffUtils.generateUnifiedDiff()` to
   produce a unified-diff string. Only that string is written to `VersionEntity.patchText` —
   never a full duplicate of the file.
3. **Reconstruction**: to view/restore version N, `VersionRepository.reconstructVersion()`
   finds the nearest full-text **checkpoint** (stored automatically every 10th version, see
   `CHECKPOINT_INTERVAL`) and replays patches forward from there with `DiffEngine.applyPatch()`
   (`UnifiedDiffUtils.parseUnifiedDiff().applyTo()`). This bounds replay cost instead of
   always starting at v1.
4. **Rollback is non-destructive**: restoring to an old version doesn't delete newer
   versions — it creates a brand new version whose content matches the old one, so history
   is never lost.

## Project setup (Android Studio)

1. Install **Android Studio Ladybug (2024.x)** or newer, with Android SDK 34 + JDK 17.
2. `File > Open` and select the `TextEditorApp/` folder (the one containing `settings.gradle.kts`).
3. Let Gradle sync — it will pull `java-diff-utils` and `markwon` from **JitPack/Maven Central**
   (already configured in `settings.gradle.kts`), plus Room via KSP.
4. Run on an emulator or device with **API 24+**.

## Folder map

```
TextEditorApp/
apk
 -text editor.apk
├── build.gradle.kts, settings.gradle.kts, gradle.properties   # project-level config
└── app/
    ├── build.gradle.kts                # dependencies (Room, java-diff-utils, Markwon)
    └── src/main/
        ├── AndroidManifest.xml
        ├── assets/keywords_kotlin.txt  # Kotlin keyword list used by the highlighter
        ├── res/layout, res/menu, res/values
        └── java/com/is2205/texteditor/
            ├── data/            # Room: FileEntity, VersionEntity, DAOs, AppDatabase
            ├── versioning/      # DiffEngine (java-diff-utils wrapper), VersionRepository
            ├── highlighting/    # KotlinHighlighter, MarkdownHighlighter
            ├── editor/          # UndoRedoManager
            ├── crashrecovery/   # AutosaveManager
            ├── filemanager/     # FileManager (SAF open/save/save-as)
            └── ui/              # MainActivity, EditorActivity, VersionHistoryActivity, DiffViewActivity
```

## Known gaps / good "future work" talking points for the report & video

- Code formatting for Kotlin (optional requirement) is not wired up — `ktlint`'s
  `KtLintRuleEngine` could be added as a Gradle task or invoked at runtime.
- Undo/redo currently snapshots whole-buffer before/after strings per edit burst rather than
  per-keystroke char ops — simpler and robust, but not maximally granular; worth mentioning
  as a design trade-off.
- No automated tests included — add JUnit tests for `DiffEngine`/`VersionRepository` for
  extra credit (they're the easiest to unit test since they're plain Kotlin, no Android deps
  except `context.assets` in `KotlinHighlighter`).

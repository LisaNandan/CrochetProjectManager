# Crochet Project Manager

A desktop app that helps crocheters keep track of what row they're on and keep notes for each of their projects, all in one place.

## The Problem

Crocheters tend to lose count of which row and stitch they're on when they work on large projects. Paper and basic counters are inconvenient, especially when someone is working on more than one project at a time. This app keeps every project's current row and notes together, saves them to files on the computer, and loads them back the next time the app opens.

## How It Works

The app has a JavaFX screen on top of a small set of Java classes. The screen never touches files directly: it asks `CrochetProject` to change, and asks `ProjectStorage` to save and load.

![System diagram](Flowchart.png)

| Class | What it does |
|---|---|
| `CrochetApp` | The JavaFX screen: a sidebar of projects, the current row with **-** and **+** buttons, and the notes list. |
| `CrochetProject` | Holds a project's name, current row, and notes. The name can't be blank and the row never goes below 1. |
| `Note` | One note: its text, the row it was written on, and when it was created. |
| `ProjectStorage` | Saves a project to a JSON file and loads it back. It writes to a temporary file first so a crash can't ruin the old save, and it checks loaded data against the same rules. If a file is damaged, it renames it to `<name>.json.corrupt-<number>` so nothing is lost. |
| `InstantAdapter` | Teaches Gson to save dates as readable, exact text like `2026-11-29T15:20:11.123456700Z`. |
| `CorruptSaveException` | Raised when a save file exists but can't be trusted. |

**Data flow.** When the app starts, `CrochetApp` loads every `.json` file in the `saves` folder through `ProjectStorage`. When you press **Save Project**, `ProjectStorage` turns the project into JSON with Gson and writes it to `saves/<project name>.json`.

## Tech Stack

- **Language:** Java 25
- **Screen:** JavaFX 27.0.1.1 (included in the `lib` folder; the included files are the Windows build)
- **Libraries:** Gson 2.15.0 (JSON), JUnit 5 via the console launcher 1.14.4 (tests)
- **Data storage:** plain-text JSON files in the `saves` folder, one per project, read and written with Java file I/O
- **Tools:** VS Code with the Java extensions, Git and GitHub
  
## Setup

### Option 1: Download & Run (Windows, macOS & Linux)

No code editor required—each release includes a bundled Java + JavaFX runtime.

#### Windows

1. Go to the [**Releases**](https://github.com/LisaNandan/CrochetProjectManager/releases/tag/v1.0.0) page on the right sidebar of this repository and open **`v1.0.0`** (or the latest release).
2. Download the Windows `.zip` file and extract it.
3. Open the extracted folder and double-click **`Crochet Project Manager.exe`**.

#### macOS & Linux

1. Go to the [**Releases**](https://github.com/LisaNandan/CrochetProjectManager/releases/tag/v1.1.7) page on the right sidebar of this repository and open the latest release.
2. Download the `.zip` file for your operating system:
   * **macOS (Apple Silicon — M1/M2/M3/M4):** `Crochet-Project-Manager-macOS-AppleSilicon.zip`
   * **macOS (Intel):** `Crochet-Project-Manager-macOS-Intel.zip`
   * **Linux:** `Crochet-Project-Manager-Linux.zip`
3. Extract the `.zip` file and launch the app:
   * **macOS:** Drag **`Crochet Project Manager.app`** into your **Applications** folder, open **Terminal**, and run these three commands to clear macOS's download quarantine flag and sign the app locally:
     ```bash
     sudo xattr -rd com.apple.quarantine /Applications/"Crochet Project Manager.app"
     sudo chmod -R 755 /Applications/"Crochet Project Manager.app"
     codesign --force --deep --sign - /Applications/"Crochet Project Manager.app"
     ```
     Then double-click **`Crochet Project Manager.app`** in your Applications folder to launch.
   * **Linux:** Open the extracted folder and run `./bin/Crochet\ Project\ Manager` in your terminal.

> **Where projects are saved:** Your projects are saved automatically as `.json` files in a `CrochetProjectManager/saves` folder inside your user home directory (`C:\Users\<you>\CrochetProjectManager\saves` on Windows, or `~/CrochetProjectManager/saves` on macOS and Linux).


---

### Option 2: Run from Source (Developers)

1. **Get the code.** Run `git clone https://github.com/LisaNandan/CrochetProjectManager`, or click **Code → Download ZIP** on GitHub and unzip it. The source files are in `src`, the tests are in `tests`, and Gson, JUnit, and JavaFX are in `lib`.
2. **Install Java 25** from [://oracle.com](https://www.://oracle.com/#java25). Verify your installation with `java -version`.
3. **Configure JavaFX (if needed).** JavaFX, Gson, and JUnit are already included in the `lib` folder for **Windows**.
   * On **macOS or Linux**, download the JavaFX SDK (version **27.0.1.1**) for your OS from [://gluonhq.com](https://://gluonhq.com/) and replace the JavaFX files in `lib` with the files from your downloaded SDK's `lib` folder.
   * Update the `--module-path` in `.vscode/launch.json` to match your local JavaFX SDK `lib` folder path:
     ```json
     "vmArgs": "--module-path \"C:/path/to/your/javafx-sdk-27.0.1.1/lib\" --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics"
     ```
4. **Run the app in VS Code.**
   1. Install the *Extension Pack for Java* in VS Code, then open the project folder.
   2. Open `src/Launcher.java` (or `src/CrochetApp.java`) and click **Run** above `main`.


   
### Running the Tests

In VS Code, click the **Testing** icon (the flask) in the left sidebar and click **Run All Tests**. A green check beside every test means all 31 tests covering `Note`, `CrochetProject`, and `ProjectStorage` passed.

> *Note: Move `NoteTest.java`, `CrochetProjectTest.java`, and `ProjectStorageTest.java` from `tests/` into `src/` before running.*


## Example Run

<img width="1920" height="1200" alt="image" src="https://github.com/user-attachments/assets/4bc4ac51-c380-4947-b443-05b56bf39960" />

| You do | You see |
|---|---|
| Click **+ Add Project** and type `Blue Blanket` | `Blue Blanket (Row 1)` appears in the sidebar, and the file `saves/Blue_Blanket.json` is created |
| Click **+** three times | The header reads `Row: 4`, and the sidebar reads `Blue Blanket (Row 4)` |
| Click **-** while on row 1 | Nothing changes: the row never goes below 1 |
| Click **+ Add Note** and type `Switched to the 5mm hook` | A note card appears: `Row 4 • <date> at <time>` |
| Click **Save Project** | The status reads `Saved!` |
| Close the app and open it again | `Blue Blanket` is back in the sidebar at row 4, with its note |

<img width="1920" height="1200" alt="image" src="https://github.com/user-attachments/assets/e5ceac46-35ad-436b-9a8f-4233822bf697" />

The saved file `saves/Blue_Blanket.json` looks like this:

```json
{
  "rowNum": 4,
  "projName": "Blue Blanket",
  "notes": [
    {
      "rowNum": 4,
      "content": "Switched to the 5mm hook",
      "createdAt": "2026-11-29T15:20:11.123456700Z"
    }
  ]
}
```

**If a save file is damaged** (for example, someone edits `"rowNum": 4` to `-3`), the app shows an error pop-up like this and keeps a copy of the file:

```
Corrupt Save File
The save file has missing or invalid data. A copy was kept at saves\Blue_Blanket.json.corrupt-1795754832659.
```

## Roadmap

- [x] Scoped the project with an Eisenhower matrix and a system diagram
- [x] `Note` class (row, text, time created) with validation
- [x] `CrochetProject` class (name rule, row never below 1, list of notes)
- [x] JUnit tests for `Note` and `CrochetProject`
- [x] Gson adapter so dates are saved as readable, exact text
- [x] `ProjectStorage`: safe saving, loading, checking loaded data, keeping damaged files
- [x] JUnit tests for `ProjectStorage` using temporary folders
- [x] Set up JavaFX
- [x] JavaFX screen: project sidebar, row buttons, add and delete notes, add and delete projects with confirmation, manual save
- [x] Multiple projects (one JSON file per project)
- [ ] Edit a note's text from the screen
- [ ] Stop two projects from sharing one save file (duplicate or similar names)
- [ ] Warn about or automatically save unsaved changes
- [ ] Upload crochet patterns
- [ ] Count stitches and record stitch type
- [ ] Progress percentage tracker
- [ ] Search and sort projects
- [ ] Note edit history

## Demo

[Watch the video walkthrough](https://youtu.be/P6dC3VtRKDE?is=N5c4G5CtM5yT3ZLZ)

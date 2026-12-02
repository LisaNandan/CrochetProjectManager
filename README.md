# Crochet Project Manager

Crochet Project Manager is a desktop app that helps crocheters keep track of the row and store notes for each crochet project.

## The Problem

Crocheters tend to lose count of which row and stitch they're on when they work on large projects. Paper and basic counters are inconvenient, especially when someone is working on more than one project at a time. This app keeps every project's current row and notes together, saves them to files on the computer, and loads them back the next time the app opens.

## The MVP Scope

- Create a crochet project.
- Track and update row number.
- Save project progress in a file.
- Create and view project notes.

## My Future Plans

- Store multiple crochet projects.
- Upload crochet patterns.
- Count stitches and stitch types.
- Progress percentage tracker.
- Searching and sorting projects.

## Setup

### Option 1: Download & Run (Windows, macOS & Linux)

#### Windows

1. Click on [**Releases**](https://github.com/LisaNandan/CrochetProjectManager/releases/tag/v1.0.0) to download version v1.0.0.
2. Download the Windows `.zip` file and unzip it.
3. Open the extracted folder and double-click Crochet Project Manager.exe.

### macOS and Linux
1. Click on [**Releases**](https://github.com/LisaNandan/CrochetProjectManager/releases/tag/v1.0.0) to download version v1.1.7.
2. Download the `.zip` file for your operating system:
* **macOS (Apple Silicon):** `Crochet-Project-Manager-macOS-AppleSilicon.zip`
* **macOS (Intel):** `Crochet-Project-Manager-macOS-Intel.zip`
* **Linux:** `Crochet-Project-Manager-Linux.zip`

3. Extract the `.zip` file. Launch the app:
* **macOS:** Drag Crochet Project Manager.app into your **Applications** folder, open. Run these three commands in **Terminal** to clear macOSs download quarantine flag and sign the app locally:
```bash
sudo xattr -rd com.apple.quarantine /Applications/"Crochet Project Manager.app"

sudo chmod -R 755 /Applications/"Crochet Project Manager.app"

codesign --force --deep --sign. /Applications/"Crochet Project Manager.app"
```
Then double-click Crochet Project Manager.app in your **Applications** folder to launch.

* **Linux:** Open the extracted folder. Run `./bin/Crochet\ Project\ Manager` in your terminal.


> **Where Crochet Project Manager saves projects:** Crochet Project Manager stores projects as .json files in a CrochetProjectManager/saves folder inside your user home directory (C:\Users\<you>\CrochetProjectManager\saves on Windows or ~/CrochetProjectManager/saves on macOS and Linux).

### Option 2: Run from Source

1. Install **[VS Code](https://code.visualstudio.com/download)** if necessary.
2. **Get the code.** Run `git clone https://github.com/LisaNandan/CrochetProjectManager`. Click **Code → Download ZIP** on GitHub and unzip it. The source files are in `src`, the tests are in `tests`, and Gson, JUnit and JavaFX are in `lib`.
3. **Install Java 25** from [Oracle](https://www.oracle.com/java/technologies/downloads/#java25). Verify the installation by running `java -version`.
4. **Configure JavaFX** (if needed). JavaFX, Gson and JUnit are already included in the `lib` folder for Windows.
* On macOS or Linux, download the JavaFX SDK (version 27.0.1.1) for your OS from [Gluon](https://://gluonhq.com/). Replace the JavaFX files in `lib` with the files from your downloaded SDK's `lib` folder.
* Update the `--module-path` in `.vscode/launch.json` to match your JavaFX SDK `lib` folder path:
```json
"vmArgs": "--module-path \"C:/path/to/your/javafx-sdk-27.0.1.1/lib\" --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics"
```
4. **Run the app in VS Code.**
   1. Install the *Extension Pack for Java* in VS Code, then open the project folder.
   2. Open `src/Launcher.java` (or `src/CrochetApp.java`) and click **Run**.

## How It Works

The app shows a JavaFX screen that sits above a few Java classes.
The screen never talks to files by itself. It asks `CrochetProject` to change. It asks `ProjectStorage` to save and load.

![System diagram](Flowchart.png)

| Class | What it does |
|---|---|
| `CrochetApp` | The JavaFX screen: a sidebar of projects, the current row with **-** and **+** buttons and the notes list. |
| `CrochetProject` | Holds a projects name, current row and notes. The name cannot be blank. The row never goes below 1. |
| `Note` | One note: Holds its text, the row it was written on and when it was created. |
| `ProjectStorage` | Saves a project to a JSON file and loads it back. It writes to a file first so a crash cannot ruin the old save and it checks loaded data against the same rules. If a file is damaged, it renames it to `<name>.json.corrupt-<number>` nothing is lost. |
| `InstantAdapter` | Teaches Gson to save dates as readable, exact text like `2026-11-29T15:20:11.123456700Z`. |
| `CorruptSaveException` | Raised when a save file exists but cannot be trusted. |

**Data flow.** When the app starts, `CrochetApp` loads every `.json` file in the `saves` folder through `ProjectStorage`. When you press **Save Project**, `ProjectStorage` turns the project into JSON with Gson. Writes it to `saves/<project name>.json`.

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

**If a save file is damaged** (for example, someone edits `"rowNum": 4` to `-3`), the app shows an error pop‑up like this. Keeps a copy of the file:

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
- [x] `ProjectStorage`: saving, loading, checking loaded data, keeping damaged files
- [x] Added JUnit tests for `ProjectStorage` that use folders.
- [x] Set up JavaFX.
- [x] Built a JavaFX screen with a project sidebar, row buttons, add and delete notes, add and delete projects with confirmation and manual save.
- [x] Support multiple projects, each project stored in its own JSON file.
- [x] Cross‑platform desktop releases for Windows, macOS and Linux.
- [ ] Ability to edit a notes text from the screen.
- [ ] Prevent two projects from sharing one save file, even if projects have similar names.
- [ ] Warn about changes or automatically save changes that are not saved.
- [ ] Upload crochet patterns.
- [ ] Count stitches. Record each stitch type.
- [ ] Progress percentage tracker.
- [ ] Allow searching and sorting of projects.
- [ ] Keep a note edit history.

## Demo

[Watch the video walkthrough](https://youtu.be/P6dC3VtRKDE?is=N5c4G5CtM5yT3ZLZ)

## Tech Stack

- **Language:** Java 25

- **Screen:** JavaFX 27.0.1.1 (included in the lib folder; the included files are the Windows build)

- **Libraries:** Gson 2.15.0 (JSON), JUnit 5 via the console launcher 1.14.4 (tests)

- **Data storage:** plain‑text JSON files in the saves folder, one per project, read and written with Java file I/O

- **Tools:** VS Code with the Java extensions, Git and GitHub

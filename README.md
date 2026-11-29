## My Goal:
Crocheters typically tend to lose count of what row and stitch they are on when they work on large projects. Using paper or basic counters to keep track can also be very inconvenient, especially when they are working on more than one project at a time. This program is meant to help crocheters keep track of rows and manage projects all in one place. 

## The MVP Scope
- Create a crochet project.
- Track and update row number.
- Save project progress in a file.
- View and edit project notes/progress.

## My Future Plans

- Upload crochet patterns.
- Counting stitches + stitch type.
- Progress percentage tracker.
- Searching and sorting projects.
- Note edit history.

## My Tech Stack
- Java
- JavaFX
- Gson
- Java File I/O

## Status

- Done: project and note logic with tests, saving and loading with damaged-file protection, and a JavaFX screen with multiple projects
- Not done: editing a note's text, stitch counting, patterns, progress percentage, search and sort, note edit history

## Setup

1. **Get the code:** Click **Code → Download ZIP** and unzip it. The source files are in `src`, the tests are in `tests`, and the libraries are in `lib`.
2. **Install Java 25.** This project was built and run with [Java 25](https://www.oracle.com/java/technologies/downloads/#java25).
4. There is a folder containing JavaFX libraries.  Please make sure the launch.json file points to somewhere on your machine and add a reference to JavaFX libraries in the project. Change the following line.
   --> "vmArgs": "--module-path \"C:/Users/lisan/Downloads/javafx-sdk-27.0.1.1/lib\" --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics"

5. **Run the app by opening the folder in VS Code with the Java extensions installed and run `CrochetApp`**

Your projects are saved in a `saves` folder, which is created the first time you run the app.

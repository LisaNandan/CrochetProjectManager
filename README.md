## My Goal:
Crocheters typically tend to lose count of what row and stitch they are on when they work on large projects. Using paper or basic counters to keep track can also be very inconvenient, especially when they are working on more than one project at a time. This program is meant to help crocheters keep track of rows and manage projects all in one place. 

## The MVP Scope
- Create a crochet project.
- Track and update row number.
- Save project progress in a file.
- View and edit project notes/progress.

## My Future Plans

- To store multiple projects.
- Upload crochet patterns.
- Counting stitches + stitch type.
- Progress percentage tracker.
- Searching and sorting projects.
- Note edit history.
- Create JavaFX screen.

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
2. **Install Java 25.** This project was built and run with Java 25.
3. **Add JavaFX.** It isn't included in the repo. Download the JavaFX SDK for your operating system from [https://gluonhq.com/products/javafx/](https://gluonhq.com/products/javafx/) (this project used **27.0.1.1**), and copy the files from its `lib` folder into this project's `lib` folder. Gson and JUnit are already there.
4. **Run the app by opening the folder in VS Code with the Java extensions installed and run `CrochetApp`**

Your projects are saved in a `saves` folder, which is created the first time you run the app.

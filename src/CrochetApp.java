import java.io.File;
import java.io.IOException;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.control.ButtonType;

// Idea for the app visuals: The app will be a crochet project manager. 
// Visuals : SideBar of all projects, main area for project details, and buttons for adding/editing projects.
// Add button over sidebar to add new project, and a button to delete project next to each project created.
// Click on a project in the sidebar to view its details in the main area --> this will be, for now, just the project name, row number, and a list of notes.
// Separate button to add a note to the project, and a button to delete a note next to each note created.
// Increment and decrement buttons to change the row number of the project, with a label showing the current row number.
// Name will be centered at the top of the main area, with the row number below it, and the list of notes below that.

public class CrochetApp extends Application {

    private static final String SAVES_DIR = System.getProperty("user.home") + File.separator + "CrochetProjectManager" + File.separator + "saves";
    private ListView<CrochetProject> projectListView;
    private Label projectNameLabel;
    private Label rowNumberLabel;
    private Label statusLabel;
    private ListView<Note> notesListView;
    private VBox mainArea;

    @Override
    public void start(Stage stage) {
        new File(SAVES_DIR).mkdirs();

        BorderPane root = new BorderPane(); // Main layout container
        root.setStyle("-fx-base: #1e1e2e; -fx-background: #2e415b; -fx-control-inner-background: #252536; -fx-accent: #8aa4ce;"); // Set a dark theme for the app

        Button addProjectBtn = new Button("+ Add Project"); 
        addProjectBtn.setMaxWidth(Double.MAX_VALUE); 
        addProjectBtn.setOnAction(e -> handleAddProject()); 

        // Project list sidebar
        projectListView = new ListView<>(); 
        setupProjectSidebarCells(); 
        VBox.setVgrow(projectListView, Priority.ALWAYS); // Make the ListView grow to fill available vertical space in the VBox

        projectListView.getSelectionModel().selectedItemProperty().addListener((obs, oldProj, selectedProj) -> {
            displayProject(selectedProj); // When a project is selected in the sidebar, display its details in the main area.
        });

        VBox sidebar = new VBox(10, addProjectBtn, projectListView); // Create a vertical box layout for the sidebar, with 10 pixels of spacing between the add project button and the project list view
        sidebar.setPadding(new Insets(12)); 
        sidebar.setPrefWidth(240);
        sidebar.setStyle("-fx-border-color: #313244; -fx-border-width: 0 1px 0 0;");
        root.setLeft(sidebar); // Set the sidebar to the left side of the main layout container

        projectNameLabel = new Label("Select or Create a Project"); // Label to display the name of the selected project in the main area
        projectNameLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;"); 

        Button decRowBtn = new Button("-"); 
        decRowBtn.setOnAction(e -> {
            CrochetProject current = getSelectedProject();
            if (current != null) {
                current.decrementRow();
                refreshHeaderAndSidebar(current);
            }
        }); // Calls the decrementRow method of the selected project and refreshes the header and sidebar to reflect the new row number.

        rowNumberLabel = new Label("Row: 1"); // Label to display the current row number of the selected project
        rowNumberLabel.setStyle("-fx-font-size: 16px;");

        Button incRowBtn = new Button("+"); 
        incRowBtn.setOnAction(e -> {
            CrochetProject current = getSelectedProject();
            if (current != null) {
                current.incrementRow();
                refreshHeaderAndSidebar(current);
            }
        }); // Calls the incrementRow method of the selected project and refreshes the header and sidebar to reflect the new row number.

        HBox rowCounterBox = new HBox(12, decRowBtn, rowNumberLabel, incRowBtn); 
        rowCounterBox.setAlignment(Pos.CENTER); 

        Button addNoteBtn = new Button("+ Add Note"); 
        addNoteBtn.setOnAction(e -> handleAddNote()); // Call the handleAddNote method when button is clicked 

        Button saveBtn = new Button("Save Project"); 
        saveBtn.setStyle("-fx-background-color: #89b4fa; -fx-text-fill: #11111b; -fx-font-weight: bold;");
        saveBtn.setOnAction(e -> handleSaveProject()); // Call the handleSaveProject method when button is clicked

        statusLabel = new Label("Unsaved changes");
        statusLabel.setStyle("-fx-text-fill: #a6e3a1; -fx-font-size: 12px;");
        statusLabel.setVisible(false);

        HBox buttonBox = new HBox(10, addNoteBtn, saveBtn); 
        buttonBox.setAlignment(Pos.CENTER);

        VBox actionBar = new VBox(2, buttonBox, statusLabel); 
        actionBar.setAlignment(Pos.CENTER);
       
        HBox.setMargin(saveBtn, new Insets(0, 0, 0, 75)); // Push save button to the right

        // Notes list view
        notesListView = new ListView<>(); // List view to display the notes for the selected project
        setupNoteCards(); // Set up custom cells for the notes list view to display note content, creation date, and delete buttons.
        VBox.setVgrow(notesListView, Priority.ALWAYS); // Make the ListView grow to fill available vertical space in the VBox

        mainArea = new VBox(15, projectNameLabel, rowCounterBox, actionBar, notesListView); 
        mainArea.setPadding(new Insets(20));
        mainArea.setAlignment(Pos.TOP_CENTER);
        mainArea.setDisable(true); // Disable the main area until a project is selected, to prevent user interaction with an empty state.
        root.setCenter(mainArea);

        loadAllSavedProjects(); // Load all saved projects from the saves directory and populate the project list view in the sidebar.
        if (!projectListView.getItems().isEmpty()) {
            projectListView.getSelectionModel().selectFirst();
        }

        Scene scene = new Scene(root, 850, 540); 
        stage.setTitle("Crochet Project Manager"); 
        stage.setScene(scene);
        stage.show(); // Display the stage, which contains the scene and all its components, making the application visible to the user.
    }

    // HELPER METHODS 

    private CrochetProject getSelectedProject() {
        return projectListView.getSelectionModel().getSelectedItem(); // Return the currently selected project from the project list view in the sidebar.
    }

    private void displayProject(CrochetProject project) { // Update the main area to show the details of the selected project, including its name, row number, and notes.
        statusLabel.setText("");
        if (project == null) {
            mainArea.setDisable(true); // Disable the main area if no project is selected, preventing user interaction with emptiness.
            projectNameLabel.setText("Select or Create a Project");
            rowNumberLabel.setText("Row: 1");
            notesListView.getItems().clear(); // Clear the notes list view to remove any previously displayed notes when no project is selected.
        } else {
            mainArea.setDisable(false); // Enable the main area when a project is selected, allowing user interaction with the project details.
            projectNameLabel.setText(project.getName());
            rowNumberLabel.setText("Row: " + project.getRowNum());
            notesListView.getItems().setAll(project.getNotes());
        }
    }

    private void refreshHeaderAndSidebar(CrochetProject project) { // Refresh the header labels and the sidebar to reflect any changes made to the selected project, such as row number updates.
        rowNumberLabel.setText("Row: " + project.getRowNum()); // Update the row number label in the main area to show the current row number of the selected project.
        statusLabel.setText("Unsaved changes");
        statusLabel.setStyle("-fx-text-fill: #f9e2af; -fx-font-size: 12px;");
        projectListView.refresh(); // Updates row number shown in sidebar
    }

    private void handleAddProject() {
        TextInputDialog dialog = new TextInputDialog(); // Create a dialog to prompt the user for the name of the new project
        dialog.setTitle("New Crochet Project");
        dialog.setHeaderText("Create a new project");
        dialog.setContentText("Project name:");

        dialog.showAndWait().ifPresent(name -> { // If the user provides a name and clicks OK, create a new CrochetProject with that name and add it to the project list view in the sidebar. If the name is invalid, show an error message.
            try { // Attempt to create a new project with the provided name 
                CrochetProject newProj = new CrochetProject(name);
                projectListView.getItems().add(newProj);
                projectListView.getSelectionModel().select(newProj); 
                handleSaveProject(); // Immediately create its save file
            } catch (IllegalArgumentException ex) { // If the project name is invalid (null or empty), catch the exception and show an error message to the user.
                showError("Invalid Name", ex.getMessage());
            }
        });
    }

    private void handleAddNote() { // Adds a note to the currently selected project.
        CrochetProject current = getSelectedProject(); 
        if (current == null) {
            return;
        }

        TextInputDialog dialog = new TextInputDialog(); // New dialog created for user to input note
        dialog.setTitle("Add Project Note");
        dialog.setHeaderText("Note for " + current.getName() + " (Row " + current.getRowNum() + ")");
        dialog.setContentText("Note:");

        dialog.showAndWait().ifPresent(content -> { // Adds the note if the note isn't an empty string when trimmed
            if (!content.trim().isEmpty()) {
                current.addNote(content.trim());
                notesListView.getItems().setAll(current.getNotes());
                statusLabel.setText("Unsaved changes");
                statusLabel.setStyle("-fx-text-fill: #f9e2af; -fx-font-size: 12px;");
            }
        });
    }

    private void handleSaveProject() { // Saves the project using the ProjectStorage save method and shows that it's been saved
        CrochetProject current = getSelectedProject();
        if (current == null) {
            return;
        }

        try {
            ProjectStorage storage = new ProjectStorage(getFilePathFor(current));

            storage.saveProject(current);
            statusLabel.setText("Saved!");
            statusLabel.setStyle("-fx-text-fill: #a6e3a1; -fx-font-size: 12px;");
            statusLabel.setVisible(true);

        } catch (IOException e) { // Sends an exception if the save fails

            showError("Save Failed", "Could not save project: " + e.getMessage());
        }
    }

    private void loadAllSavedProjects() { // Loads all the saved projects using the ProjectStorage load method
        File folder = new File(SAVES_DIR);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".json")); // Makes an array of files that end in json (All the json files saved prior)
        if (files == null) {
            return;
        }

        for (File f : files) {
            try {
                ProjectStorage storage = new ProjectStorage(f.getPath());
                CrochetProject loaded = storage.loadProject();
                if (loaded != null) {
                    projectListView.getItems().add(loaded);
                }
            } catch (CorruptSaveException ex) {
                showError("Corrupt Save File", ex.getMessage());
            } catch (IOException ex) {
                showError("Load Error", "Failed to read " + f.getName() + ": " + ex.getMessage());
            }
        }
    }

    private String getFilePathFor(CrochetProject project) {
        String safeName = project.getName().replaceAll("[^a-zA-Z0-9_-]", "_"); // Turn project name into a safe filename inside saves
        return SAVES_DIR + File.separator + safeName + ".json";
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // --- CUSTOM LIST CELLS ---

    private void setupProjectSidebarCells() { // Creates custom sidebar cells that display a project's name, row number, and delete button.

    projectListView.setCellFactory(lv -> new ListCell<>() {

        @Override
        protected void updateItem(CrochetProject project, boolean empty) {

            super.updateItem(project, empty);

            if (empty || project == null) {
                setGraphic(null);
                setText(null);
                return;
            }

            Label projectLabel = new Label(project.getName() + " (Row " + project.getRowNum() + ")");
            projectLabel.setStyle("-fx-font-weight: bold;" + "-fx-font-size: 13px;");

            HBox.setHgrow(projectLabel, Priority.ALWAYS);

            Button deleteButton = new Button("✕");

            deleteButton.setStyle("-fx-background-color: transparent;" + "-fx-text-fill: #f38ba8;" + "-fx-font-weight: bold;");
            deleteButton.setOnAction(e -> {
                boolean confirmed = confirmDelete("Delete Project", "Delete \"" + project.getName() + "\"?","This project will be permanently deleted.");

                if (confirmed) { // Remove the project's save file and sidebar entry.
                    new File(getFilePathFor(project)).delete();
                    getListView().getItems().remove(project);
                }
            });

            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getChildren().addAll(projectLabel, deleteButton);
            
            setGraphic(row);
            setText(null);
        }
    });
}
    private boolean confirmDelete(String title, String header, String message) { // This is the Alert that's set up for when the user tries to delete something
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle(title);
        confirm.setHeaderText(header);
        confirm.setContentText(message);
        return confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK; // Only deletes if the okay button is hit
    }

    private void setupNoteCards() { // Creates custom note cards showing note details and a delete option.

        notesListView.setStyle("-fx-background-color: transparent;" + "-fx-control-inner-background: transparent;");

        notesListView.setCellFactory(lv -> new ListCell<>() {

            @Override
            protected void updateItem(Note note, boolean empty) {

                super.updateItem(note, empty);

                if (empty || note == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                Label infoLabel = new Label("Row " + note.getRowNum()+ " • " + note.formatCreatedDate() + " at " + note.formatCreatedTime());

                infoLabel.setStyle("-fx-font-size: 11px;" + "-fx-text-fill: #89b4fa;");

                Label noteLabel = new Label(note.getContent());
                noteLabel.setWrapText(true);

                VBox textBox = new VBox(4);
                textBox.getChildren().addAll(infoLabel, noteLabel);

                HBox.setHgrow(textBox, Priority.ALWAYS);

                Button deleteButton = new Button("✕");

                deleteButton.setStyle("-fx-background-color: transparent;" + "-fx-text-fill: #f38ba8;");

                deleteButton.setOnAction(e -> {

                    CrochetProject current = getSelectedProject();

                    if (current == null) {
                        return;
                    }

                    boolean confirmed = confirmDelete("Delete Note","Delete this note?","This note will be removed.");

                    if (confirmed) {     // Remove note from the project and UI
                        current.removeNote(note);
                        getListView().getItems().remove(note);

                        statusLabel.setText("Unsaved changes");
                        statusLabel.setStyle("-fx-text-fill: #f9e2af; -fx-font-size: 12px;");
                    }
                });

                HBox card = new HBox(10);
                card.setAlignment(Pos.CENTER_LEFT);
                card.setPadding(new Insets(10));

                card.getChildren().addAll(textBox, deleteButton);

                String defaultStyle = "-fx-background-color: #252536;" + "-fx-border-color: #313244;" + "-fx-background-radius: 8;" +
                                        "-fx-border-radius: 8;" + "-fx-padding: 10;";

                String selectedStyle = "-fx-background-color: #313244;" + "-fx-border-color: #89b4fa;" + "-fx-border-width: 1;"  
                                           + "-fx-background-radius: 8;" + "-fx-border-radius: 8;" + "-fx-padding: 10;";

                if (isSelected()) { // Highlight the selected note card
                    card.setStyle(selectedStyle);
                    card.setEffect(new DropShadow());
                } else {
                    card.setStyle(defaultStyle);
                    card.setEffect(null);
                }

                setGraphic(card);
                setText(null);
            }
        });
    }
        public static void main(String[] args) {
        launch(args);
    }
}
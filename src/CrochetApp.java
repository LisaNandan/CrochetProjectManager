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

    private static final String SAVES_DIR = "saves";

    private ListView<CrochetProject> projectListView;
    private Label projectNameLabel;
    private Label rowNumberLabel;
    private Label statusLabel;
    private ListView<Note> notesListView;
    private VBox mainArea;

    @Override
    public void start(Stage stage) {
        new File(SAVES_DIR).mkdirs();

        BorderPane root = new BorderPane();
        root.setStyle("-fx-base: #1e1e2e; -fx-background: #2e415b; -fx-control-inner-background: #252536; -fx-accent: #8aa4ce;");

        Button addProjectBtn = new Button("+ Add Project");
        addProjectBtn.setMaxWidth(Double.MAX_VALUE);
        addProjectBtn.setOnAction(e -> handleAddProject());

        projectListView = new ListView<>();
        setupProjectSidebarCells();
        VBox.setVgrow(projectListView, Priority.ALWAYS);

        projectListView.getSelectionModel().selectedItemProperty().addListener((obs, oldProj, selectedProj) -> {
            displayProject(selectedProj);
        });

        VBox sidebar = new VBox(10, addProjectBtn, projectListView);
        sidebar.setPadding(new Insets(12));
        sidebar.setPrefWidth(240);
        sidebar.setStyle("-fx-border-color: #313244; -fx-border-width: 0 1px 0 0;");
        root.setLeft(sidebar);

        projectNameLabel = new Label("Select or Create a Project");
        projectNameLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Button decRowBtn = new Button("-");
        decRowBtn.setOnAction(e -> {
            CrochetProject current = getSelectedProject();
            if (current != null) {
                current.decrementRow();
                refreshHeaderAndSidebar(current);
            }
        });

        rowNumberLabel = new Label("Row: 1");
        rowNumberLabel.setStyle("-fx-font-size: 16px;");

        Button incRowBtn = new Button("+");
        incRowBtn.setOnAction(e -> {
            CrochetProject current = getSelectedProject();
            if (current != null) {
                current.incrementRow();
                refreshHeaderAndSidebar(current);
            }
        });

        HBox rowCounterBox = new HBox(12, decRowBtn, rowNumberLabel, incRowBtn);
        rowCounterBox.setAlignment(Pos.CENTER);

        Button addNoteBtn = new Button("+ Add Note");
        addNoteBtn.setOnAction(e -> handleAddNote());

        Button saveBtn = new Button("Save Project");
        saveBtn.setStyle("-fx-background-color: #89b4fa; -fx-text-fill: #11111b; -fx-font-weight: bold;");
        saveBtn.setOnAction(e -> handleSaveProject());

        statusLabel = new Label("Unsaved changes");
        statusLabel.setStyle("-fx-text-fill: #a6e3a1; -fx-font-size: 12px;");
        statusLabel.setVisible(false);

        HBox buttonBox = new HBox(10, addNoteBtn, saveBtn);
        buttonBox.setAlignment(Pos.CENTER);

        VBox actionBar = new VBox(2, buttonBox, statusLabel);
        actionBar.setAlignment(Pos.CENTER);
       
        HBox.setMargin(saveBtn, new Insets(0, 0, 0, 75)); // Push save button to the right

        notesListView = new ListView<>();
        setupNoteCards();
        VBox.setVgrow(notesListView, Priority.ALWAYS);

        mainArea = new VBox(15, projectNameLabel, rowCounterBox, actionBar, notesListView);
        mainArea.setPadding(new Insets(20));
        mainArea.setAlignment(Pos.TOP_CENTER);
        mainArea.setDisable(true); 
        root.setCenter(mainArea);

        loadAllSavedProjects();
        if (!projectListView.getItems().isEmpty()) {
            projectListView.getSelectionModel().selectFirst();
        }

        // 5. SHOW WINDOW
        Scene scene = new Scene(root, 850, 540);
        stage.setTitle("Crochet Project Manager");
        stage.setScene(scene);
        stage.show();
    }

    // --- HELPER METHODS ---

    private CrochetProject getSelectedProject() {
        return projectListView.getSelectionModel().getSelectedItem();
    }

    private void displayProject(CrochetProject project) {
        statusLabel.setText("");
        if (project == null) {
            mainArea.setDisable(true);
            projectNameLabel.setText("Select or Create a Project");
            rowNumberLabel.setText("Row: 1");
            notesListView.getItems().clear();
        } else {
            mainArea.setDisable(false);
            projectNameLabel.setText(project.getName());
            rowNumberLabel.setText("Row: " + project.getRowNum());
            notesListView.getItems().setAll(project.getNotes());
        }
    }

    private void refreshHeaderAndSidebar(CrochetProject project) {
        rowNumberLabel.setText("Row: " + project.getRowNum());
        statusLabel.setText("Unsaved changes");
        statusLabel.setStyle("-fx-text-fill: #f9e2af; -fx-font-size: 12px;");
        projectListView.refresh(); // Updates row number shown in sidebar
    }

    private void handleAddProject() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Crochet Project");
        dialog.setHeaderText("Create a new project");
        dialog.setContentText("Project name:");

        dialog.showAndWait().ifPresent(name -> {
            try {
                CrochetProject newProj = new CrochetProject(name);
                projectListView.getItems().add(newProj);
                projectListView.getSelectionModel().select(newProj);
                handleSaveProject(); // Immediately create its save file
            } catch (IllegalArgumentException ex) {
                showError("Invalid Name", ex.getMessage());
            }
        });
    }

    private void handleAddNote() {
        CrochetProject current = getSelectedProject();
        if (current == null) return;

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Project Note");
        dialog.setHeaderText("Note for " + current.getName() + " (Row " + current.getRowNum() + ")");
        dialog.setContentText("Note:");

        dialog.showAndWait().ifPresent(content -> {
            if (!content.trim().isEmpty()) {
                current.addNote(content.trim());
                notesListView.getItems().setAll(current.getNotes());
                statusLabel.setText("Unsaved changes");
                statusLabel.setStyle("-fx-text-fill: #f9e2af; -fx-font-size: 12px;");
            }
        });
    }

    private void handleSaveProject() {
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

        } catch (IOException e) {

            showError("Save Failed", "Could not save project: " + e.getMessage());
        }
    }

    private void loadAllSavedProjects() {
        File folder = new File(SAVES_DIR);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return;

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
        // Turn project name into a safe filename inside saves/
        String safeName = project.getName().replaceAll("[^a-zA-Z0-9_-]", "_");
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

    private void setupProjectSidebarCells() {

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

            deleteButton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #f38ba8;"
            );

            deleteButton.setOnAction(e -> {

                boolean confirmed = confirmDelete(
                    "Delete Project",
                    "Delete \"" + project.getName() + "\"?",
                    "This project will be permanently deleted."
                );

                if (confirmed) {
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
    private boolean confirmDelete(String title, String header, String message) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle(title);
        confirm.setHeaderText(header);
        confirm.setContentText(message);
        return confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void setupNoteCards() {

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

                Label infoLabel = new Label(
                    "Row " + note.getRowNum()
                    + " • "
                    + note.formatCreatedDate()
                    + " at "
                    + note.formatCreatedTime()
                );

                infoLabel.setStyle(
                    "-fx-font-size: 11px;" +
                    "-fx-text-fill: #89b4fa;"
                );

                Label noteLabel = new Label(note.getContent());
                noteLabel.setWrapText(true);

                VBox textBox = new VBox(4);
                textBox.getChildren().addAll(infoLabel, noteLabel);

                HBox.setHgrow(textBox, Priority.ALWAYS);

                Button deleteButton = new Button("✕");

                deleteButton.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #f38ba8;"
                );

                deleteButton.setOnAction(e -> {

                    CrochetProject current = getSelectedProject();

                    if (current == null) {
                        return;
                    }

                    boolean confirmed = confirmDelete("Delete Note","Delete this note?","This note will be removed.");

                    if (confirmed) {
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

                if (isSelected()) {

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
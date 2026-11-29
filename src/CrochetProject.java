import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CrochetProject {
    private int rowNum;
    private String projName;
    private List<Note> notes;

    public CrochetProject(String name) {
        rowNum = 1;
        if (!checkName(name)) {
            throw new IllegalArgumentException("Project name cannot be null or empty.");
        }
        this.projName = name.trim();
        notes = new ArrayList<>();
    }

    public List<Note> getNotes() {
        return Collections.unmodifiableList(notes);
    }

    public int getRowNum() {
        return rowNum;
    }

    public String getName() {
        return projName;
    }

    /**
     * Add a new note to the list
     * @param content the content of the note to add
     */
    public void addNote(String content) {
        Note note = new Note(rowNum, content);
        notes.add(note);
    }

    /**
     * Remove a note from the list
     * @param note the note to remove
     * @return true if the note is successfully removed, false otherwise
     */
    public boolean removeNote(Note note) {
        return notes.remove(note);
    }

    /**
     * Increment the row number
     */
    public void incrementRow() {
        rowNum++;
    }

    /**
     * Decrement the row number, ensuring it doesn't go below 1
     */
    public void decrementRow() {
        if (rowNum > 1) {
            rowNum--;
        }
    }

    // HELPER METHODS

    public boolean isValid() { // Check if the project is valid by going through each thing that could make it fail
        if (rowNum < 1) {
            return false; 
        }
        if (!checkName(projName)) {
            return false;
        }
        if (notes == null) {
            return false;
        }
        for (Note note : notes) {
            if (note == null || !note.isValid()) {
                return false;
            }
        }
        return true;
    }

    private static boolean checkName(String name) {
        return name != null && !name.trim().isEmpty(); // Project name should not be null or empty, as a project without a name would be meaningless.
    }
    @Override 
    public String toString() {
        return "CrochetProject{" + "rowNum=" + rowNum + ", projName='" + projName + '\'' + ", notes count=" + notes.size() +'}';
    }


}
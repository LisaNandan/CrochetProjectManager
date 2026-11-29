import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

public class Note {
    private int rowNum;
    private String content;
    private Instant createdAt;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault())
                                                            .withZone(ZoneId.systemDefault()); // This formatter is used to format the date part of the createdAt timestamp, respecting the user's locale dating format.

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(Locale.getDefault()) // This formatter is used to format the time part of the createdAt timestamp, respecting the user's locale time format.
                                                            .withZone(ZoneId.systemDefault());

    public Note(int rowNum, String content) {
        if (checkRowNum(rowNum)) {
            this.rowNum = rowNum;
        } else {
            throw new IllegalArgumentException("Row number must be greater than or equal to 1."); 
        }

        if (checkContent(content)) {
            this.content = content; 
        } else {
            throw new IllegalArgumentException("Content cannot be null.");
        }

        createdAt = Instant.now(); // Set the createdAt timestamp to the current instant when the note is created.
    }

    public int getRowNum() {
        return rowNum;
    }

    public String getContent() {
        return content;
    }

     public Instant getCreatedAt() {
        return createdAt;
    }

    public void setContent(String content) {
        if (checkContent(content)) {
            this.content = content;
        }
    }

     public String formatCreatedDate() {
        return DATE_FORMATTER.format(createdAt); // Format the date using the DATE_FORMATTER
    }

    public String formatCreatedTime() {
        return TIME_FORMATTER.format(createdAt); // Format the time using the TIME_FORMATTER
    }

    public boolean isValid() {
        return checkRowNum(rowNum) && checkContent(content) && createdAt != null;
    }

    @Override 
    public String toString() {
        return "\nNote: " + content + "\nCreated On: " + formatCreatedDate() + " at " + formatCreatedTime() + "\nRow Number: " + rowNum;
    }


    // HELPER METHODS

    private boolean checkRowNum(int rowNum) {
        return rowNum >= 1; // Row numbers should be greater than or equal to 1, as you can't have a row number of 0 or negative in a project.
    }

    private boolean checkContent(String content) {
        return content != null; // Content should not be null. It can be an empty string, but it shouldn't be null.
    }
}
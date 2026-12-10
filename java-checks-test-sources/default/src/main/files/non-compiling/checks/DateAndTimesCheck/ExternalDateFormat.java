import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JSpinner.DateEditor;

class ExternalDateFormat {
  String format(DateEditor editor, long millis) {
    DateFormat formatter = editor.getFormat();
    SimpleDateFormat simpleFormatter = editor.getFormat();
    return formatter.format(millis) + simpleFormatter.format(millis);
  }

  LocalDate parse(String date) {
    return LocalDate.parse(date, DateTimeFormatter.ofPattern("uuuu-MM-dd"));
  }
}

import java.time.ZonedDateTime;
import java.util.GregorianCalendar;
import javax.swing.JSpinner.DateEditor;

class WrongArityLegacyCall {
  void setCalendar(DateEditor editor, ZonedDateTime time) {
    editor.getFormat().setCalendar(GregorianCalendar.from(time), null);
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}

import java.time.Instant;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.SpinnerDateModel;

class ExpressionQualifiedConversion {
  void schedule(Timer timer, TimerTask task, Instant time, SpinnerDateModel model) {
    timer.schedule(task, Date.from(time));
    timer.schedule(task, model.getDate().from(time));
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}

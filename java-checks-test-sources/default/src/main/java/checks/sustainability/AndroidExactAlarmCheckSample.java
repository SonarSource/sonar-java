package checks.sustainability;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.os.Handler;
import java.util.concurrent.Executor;

public class AndroidExactAlarmCheckSample {

  public void setExact(AlarmManager alarmManager, PendingIntent operation) {
    alarmManager.setExact(0, 1000, operation);

    alarmManager.set(0, 1000, operation);

    var noAlarmManager = new NoAlarmManager();
    noAlarmManager.setExact(0, 1000, operation);
  }

  public void setExact(AlarmManager alarmManager, AlarmManager.OnAlarmListener listener, Handler targetHandler) {
    alarmManager.setExact(0, 1000, "", listener, targetHandler);
    alarmManager.set(0, 1000, "", listener, targetHandler);

    var noAlarmManager = new NoAlarmManager();
    noAlarmManager.setExact(0, 1000, "", listener, targetHandler);
  }

  public void setExactAndAllowWhileIdle(AlarmManager alarmManager, PendingIntent operation) {
    alarmManager.setExactAndAllowWhileIdle(0, 1000, operation);

    alarmManager.setAndAllowWhileIdle(0, 1000, operation);

    var noAlarmManager = new NoAlarmManager();
    noAlarmManager.setExactAndAllowWhileIdle(0, 1000, operation);
  }

  public void setWindow(AlarmManager alarmManager, long triggerTime, PendingIntent pendingIntent) {
    alarmManager.setWindow(0, triggerTime, 300000, pendingIntent);

    alarmManager.setWindow(0, triggerTime, 600000, pendingIntent);
    alarmManager.setWindow(0, triggerTime, 900000, pendingIntent);
    alarmManager.setWindow(0, triggerTime, 300000L, pendingIntent);
    alarmManager.setWindow(0, triggerTime, 600000L, pendingIntent);
    alarmManager.setWindow(0, triggerTime, 900000L, pendingIntent);
    alarmManager.setWindow(0, triggerTime, windowLengthMillisTooShort, pendingIntent);
    alarmManager.setWindow(0, triggerTime, windowLengthMillisLongEnough, pendingIntent);
    alarmManager.setWindow(0, triggerTime, triggerTime, pendingIntent);

    var noAlarmManager = new NoAlarmManager();
    noAlarmManager.setWindow(0, triggerTime, 300000, pendingIntent);
    noAlarmManager.setWindow(0, triggerTime, 300000L, pendingIntent);
    noAlarmManager.setWindow(0, triggerTime, windowLengthMillisTooShort, pendingIntent);
  }

  public void setWindow(AlarmManager alarmManager, long triggerTime, AlarmManager.OnAlarmListener listener, Handler targetHandler) {
    alarmManager.setWindow(0, triggerTime, windowLengthMillisTooShort, "", listener, targetHandler);
    alarmManager.setWindow(0, triggerTime, windowLengthMillisLongEnough, "", listener, targetHandler);

    var noAlarmManager = new NoAlarmManager();
    noAlarmManager.setWindow(0, triggerTime, windowLengthMillisTooShort, "", listener, targetHandler);
  }

  public void setWindow(AlarmManager alarmManager, long triggerTime, Executor executor, AlarmManager.OnAlarmListener listener) {
    alarmManager.setWindow(0, triggerTime, windowLengthMillisTooShort, "", executor, listener);
    alarmManager.setWindow(0, triggerTime, windowLengthMillisLongEnough, "", executor, listener);

    var noAlarmManager = new NoAlarmManager();
    noAlarmManager.setWindow(0, triggerTime, windowLengthMillisTooShort, "", executor, listener);
  }

  public void setWindow(AlarmManager alarmManager, long triggerTime) {
    // this function does not exist in android API, but we do it for the test coverage
    alarmManager.setWindow(0, triggerTime);
  }

  public static final long windowLengthMillisTooShort = 5 * 60 * 1000; // 5 minutes in milliseconds

  public static final long windowLengthMillisLongEnough = 10 * 60 * 1000; // 10 minutes in milliseconds

  private static class NoAlarmManager {
    public void setExact(int type, long triggerAtMillis, PendingIntent operation) {
    }

    public void setExact(int type, long triggerAtMillis, String tag, AlarmManager.OnAlarmListener listener, Handler targetHandler) {
    }

    public void setExactAndAllowWhileIdle(int type, long triggerAtMillis, PendingIntent operation) {
    }

    public void setWindow(int type, long windowStartMillis, long windowLengthMillis, PendingIntent operation) {
    }

    public void setWindow(int type, long windowStartMillis, long windowLengthMillis, String tag, AlarmManager.OnAlarmListener listener,
      Handler targetHandler) {
    }

    public void setWindow(int type, long windowStartMillis, long windowLengthMillis, String tag, Executor executor,
      AlarmManager.OnAlarmListener listener) {
    }
  }
}

package checks.security;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.UserHandle;

public class AndroidBroadcastingCheckSample {
  public void broadcast(Intent intent, Context context, UserHandle user,
                        BroadcastReceiver resultReceiver, Handler scheduler, int initialCode,
                        String initialData, Bundle initialExtras,
                        String broadcastPermission) {
    context.sendBroadcast(intent);
    context.sendBroadcastAsUser(intent, user);

    // Broadcasting intent with "null" for receiverPermission
    context.sendBroadcast(intent, null);
    context.sendBroadcastAsUser(intent, user, null);
    context.sendOrderedBroadcast(intent, null);
    context.sendOrderedBroadcastAsUser(intent, user, null, resultReceiver, scheduler, initialCode, initialData, initialExtras);

    context.sendStickyBroadcast(intent);
    context.sendStickyBroadcastAsUser(intent, user);
    context.sendStickyOrderedBroadcast(intent, resultReceiver, scheduler, initialCode, initialData, initialExtras);
    context.sendStickyOrderedBroadcastAsUser(intent, user, resultReceiver, scheduler, initialCode, initialData, initialExtras);

    context.sendBroadcast(intent, broadcastPermission); // Ok
    context.sendBroadcastAsUser(intent, user, broadcastPermission); // Ok
    context.sendOrderedBroadcast(intent, broadcastPermission); // Ok
    context.sendOrderedBroadcastAsUser(intent, user,broadcastPermission, resultReceiver,
      scheduler, initialCode, initialData, initialExtras); // Ok
  }

  void callThroughActivity(MyActivity myActivity, Intent intent) {
    myActivity.sendBroadcast(intent);
    getActivity().sendBroadcast(intent);
  }

  Activity getActivity() {
    return new MyActivity();
  }

  class MyActivity extends Activity {
    public void doSomething(Intent intent) {
      this.sendStickyBroadcast(intent);
    }
  }
}

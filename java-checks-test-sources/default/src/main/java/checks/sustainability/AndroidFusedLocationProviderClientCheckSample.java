package checks.sustainability;

import android.app.PendingIntent;
import android.content.Context;
import java.util.Optional;

public class AndroidFusedLocationProviderClientCheckSample {

  public void getLocationService(Context context, NoContext noContext, Optional<Context> opt, PendingIntent operation) {
    var service1 = context.getSystemService("location");

    context.getSystemService("location");

    var service2 = context.getSystemService("locale");
    var service3 = context.getSystemService(Context.LOCALE_SERVICE);
    var service4 = context.getSystemService(Context.LOCATION_SERVICE);

    var location = "location";
    var service5 = context.getSystemService(location);
    var service6 = noContext.getSystemService("location");

    opt.ifPresent(it -> context.getSystemService("location"));
  }

  private abstract static class NoContext {
    public abstract Object getSystemService(String name);
  }
}


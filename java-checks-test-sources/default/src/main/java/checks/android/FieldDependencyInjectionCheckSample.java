package checks.android;

import android.app.Service;
import android.view.View;
import javax.inject.Inject;
import android.app.Activity;
import android.app.Fragment;

public class FieldDependencyInjectionCheckSample {

  class NormalClass {
    @Inject
    private String injected;
  }

  class SomeActivity extends Activity {
    @Inject
    private String injected;
  }

  class SomeFragment extends Fragment {
    @Inject
    private String injected;
  }

  class SomeView extends View {
    @Inject
    private String injected;
  }

  class SomeService extends Service {
    @Inject
    private String injected;
  }
}

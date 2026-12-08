package checks;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PrivateFieldUsedLocallyCheckSample {

  class UseLocallyWithThis {

    // fix@qf1 {{Move this field to the only method where it is used}}




    private int privateField = 1;

    public int useLocally(int value) {
      this.privateField = 42;
      return this.privateField * value;
    }
  }

  class InitializedInMethod {

    // fix@qf2 {{Move this field to the only method where it is used}}


    private List<Integer> privateList;

    int onlyUsedHere() {
      privateList = new ArrayList<>(42);
      return privateList.size() + 1;
    }

  }

  class MultiLineDeclaration {
    // fix@qf3 {{Move this field to the only method where it is used}};



    private String lowerCasedInput = "Hello" +
      "World!";

    String useLocally(String input) {
      lowerCasedInput = input.toLowerCase(Locale.ROOT);
      return input + " -> " + lowerCasedInput;
    }
  }

  class ParameterAmbiguity {
    private int parameter;
    int useLocally(int parameter) {
      this.parameter = parameter;
      return this.parameter * 2;
    }
  }

  class LocalVariableAmbiguity {
    private int localVariable;

    int useLocally(int parameter) {
      int localVariable = 12;
      this.localVariable = localVariable;
      return this.localVariable * parameter;
    }
  }
}

package checks;

import static com.example.UnknownClass.NaN;

class NanEqualityCheckSample {

  void unknownNaN() {
    double x = 1.0;
    if (x == NaN) { }
    if (NaN == x) { }
  }

  void unknownMemberSelect() {
    double x = 1.0;
    if (x == UnknownType.NaN) { }
  }

}

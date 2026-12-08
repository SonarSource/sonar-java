package checks;

class DuplicateConditionIfElseIfCheckSample {
  void example(boolean condition1, boolean condition2, boolean condition3, int i1, int i2) {
    if (condition1) {

    } else if (condition1) {

    }

    if (condition2) {
    } else if (condition1) {

    } else if (condition1) {

    }

    if (condition1) {

    } else if (condition2) {
    } else if (condition1) {

    }

    if (condition1) {
    } else if ((condition1)) {
    }

    if (i1 == i2) {
    } else if (i1 == i2) {
    }

    if ((i1 == (i2))) {
    } else if ((i1) == i2) {
    }

    if (i2 == i1) {
    } else if (i1 == i2) {
    }

    if (i1 == i1) {
    } else if (i1 == i2) {
    }

    if (i1 == i2) {
    } else if (i2 == i2) {
    }

    if ((i1 == i2) == condition1) {
    } else if (condition1 == (i2 == i1)) {
    }

    if (i1 == i2 == condition1) {
    } else if (condition1 == (i2 == i1)) {
    }

    if (condition1 == condition2 == condition3) {
    } else if (condition2 == condition1 == condition3) {
    }

    if (condition1 == condition2 == condition3) {
    } else if (condition3 == condition1 == condition2) {
    }

    if (condition1 == condition2 == condition3) {
    } else if (condition3 == (condition1 == condition2)) {
    }
  }
}

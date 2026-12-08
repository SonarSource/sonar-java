package checks;

class SwitchDefaultLastCaseCheckSample {

  void foo() {
    switch (0) {
      case 0:
      default:

        break;
      case 1:
        break;
    }

    switch (0) {
      case 0:
        break;
    }

    switch (0) {
      default:
        break;
    }

    switch (0) {
      case 0:
        break;
      default:
        break;
      case 1:
        break;
    }

    switch (0) {
      default:
      case 0:
        break;
      case 1:
        break;
    }

    switch (0) {
      default:
        break;
      case 0:
        break;
      case 1:
        break;
    }
    
    switch (0) {
      case 0:
        break;
      case 1:
        break;
      case 2:
      default:
      case 3:
        break;
    }
  }
}

package checks;

class DanglingElseStatementsCheckSample {
  void f() {
    boolean a = true, b = false;
    int d = 0, e = 0;

    if (a)
      d++;

    if (a)
      d++;
    else
      e++;

    if (a)
      d++;
    else if (b)
      e++;
    else
      d = e;

    if (a)
      d++;
    else if (b)
      e++;
    else if (d > e)
      e = d;
    else
      d = e;

    if (a) {
      if (b)
        d++;
      else
        e++;
    }

    if (a) {
      if (b) {
        d++;
      } else {
        e++;
      }
    }

    if (a)
      if (b)
        d++;
    else
      e++;

    if (a || b)
      if (a)
        d++;
      else if (b)
        e++;
      else if (d > e)
        e = d;
      else
        d = e;

    if (a || b) {
      if (a)
        d++;
      else if (b)
        e++;
      else if (d > e)
        e = d;
      else
        d = e;
    }
  }
}

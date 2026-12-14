package checks.UselessImportCheck;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.BitSet; // Noncompliant
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.function.Supplier;
import static java.lang.Math.*;
import static java.util.Collections.*; // Noncompliant
import static java.time.DayOfWeek.MONDAY; // Noncompliant
import static java.time.DayOfWeek.TUESDAY;
import static java.util.Map.Entry;
import static java.util.Map.of; // Noncompliant
import java.time.DayOfWeek;

class EdgeCases {
  void run(DayOfWeek day, Object obj, Entry<String, String> entry) throws Exception {
    Callable<String> callable = new Callable<String>() {
      @Override
      public String call() {
        return "";
      }
    };
    Supplier<String> supplier = new Supplier<String>() {
      @Override
      public String get() {
        return "";
      }
    };
    double v = abs(-1.0);
    Object cast = (Serializable & Comparable<String>) obj;
    switch (day) {
      case MONDAY:
        break;
      default:
        break;
    }
    DayOfWeek t = TUESDAY;
    Function<String, Integer> fn = String::length;
    ArrayList<String> anon = new ArrayList<String>() {};
    BitSet();
    callable.call();
    supplier.get();
    entry.getKey();
    System.out.println(v + "" + cast + t + fn.apply("a") + anon.size());
  }

  void BitSet() {
  }
}

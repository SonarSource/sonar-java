package checks;

import java.sql.ResultSet;

class ResultSetIsLastCheckSample {
  void foo(ResultSet rs) throws Exception {
    rs.isLast();

    rs.afterLast();
    this.isLast();
  }

  void isLast() { }
}

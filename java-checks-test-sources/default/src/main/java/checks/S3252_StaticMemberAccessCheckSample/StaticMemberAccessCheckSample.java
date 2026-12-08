package checks.S3252_StaticMemberAccessCheckSample;

import com.google.common.collect.ImmutableSet;
import java.util.Set;

class StaticMemberAccessParent {
  public static int counter;

  static void foo() {
    StaticMemberAccessParent.counter++;
    counter++;
  }
}

class StaticMemberAccessChild extends StaticMemberAccessParent {
  public StaticMemberAccessChild() {
    StaticMemberAccessChild.counter++;
    StaticMemberAccessParent.counter++;

    StaticMemberAccessChild.foo();
    StaticMemberAccessParent.foo();
  }
}

class Generic<X> {
  interface E<Y> { }

  static <T> T m() {
    return null;
  }

  void test() {
    Object b = Generic.m();
  }
}

// Quarkus Panache: static methods are bytecode-generated in subclasses, so accessing them via the subclass is intended
class MeetingType extends io.quarkus.hibernate.orm.panache.PanacheEntityBase {
  void doSomething() {
    MeetingType.listAll();
    MeetingType.count();
  }
}

class MongoMeetingType extends io.quarkus.mongodb.panache.PanacheMongoEntityBase {
  void doSomething() {
    MongoMeetingType.listAll();
    MongoMeetingType.count();
  }
}

class GuavaFP {
  // method is incorrectly resolved as Set.of, specifically excluded in implementation to avoid
  // see SONARJAVA-3095
  protected static final Set<String> STRING_SET = ImmutableSet.of(
    "javax.management.remote.timeout",
    "javax.management.remote.misc",
    "javax.management.remote.rmi",
    "javax.management.mbeanserver",
    "sun.rmi.loader",
    "sun.rmi.transport.tcp",
    "sun.rmi.transport.misc",
    "sun.rmi.server.call",
    "sun.rmi.dgc");
}

package checks;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.stream.Stream;

class StaticMemberAccessParent {
  public static int counter;
}

class StaticMemberAccessChild extends StaticMemberAccessParent {
  public StaticMemberAccessChild() {
    StaticMemberAccessChild.counter++;
    StaticMemberAccessParent.counter++;

    StaticMemberAccessChild.unknown++;
    StaticMemberAccessParent.unknown++;

    StaticMemberAccessChild.unknown();
    StaticMemberAccessParent.unknown();
  }
}

class StaticMemberAccessCheckWithUnknown {
  public void unknownGenericType() {
    Stream.Builder<Unknown> metrics = Stream.builder();
  }
}

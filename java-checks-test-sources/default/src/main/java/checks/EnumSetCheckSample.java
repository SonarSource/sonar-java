package checks;

import java.util.Set;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

class EnumSetCheckSample {

  public enum COLOR {
    RED, GREEN, BLUE, ORANGE;
  }

  public enum E {
    E1, E2, E3, E4, E5, E6
  }

  abstract class SetString implements Set<String> {
  }
  abstract class ExtendedSet<E> implements Set<E> {
  }

  public void doSomething(Set<COLOR> param) {
    Set<COLOR> warm = new HashSet<COLOR>();

    warm.add(COLOR.RED);
    warm.add(COLOR.ORANGE);
    Set foo = new HashSet();
    SetString ss;
    ExtendedSet<COLOR> es;
    Set warm2 = new HashSet<COLOR>();

    EnumSet<COLOR> warm3 = EnumSet.of(COLOR.RED, COLOR.ORANGE);
    Set<COLOR> warm4 = EnumSet.of(COLOR.RED, COLOR.ORANGE);
    Set<Integer> ports2 = new HashSet<>();
    Set<COLOR> ports = new HashSet<>();

    Set<COLOR> ports4 = Sets.immutableEnumSet(COLOR.RED);
    Set<COLOR> ports5 = Sets.immutableEnumSet(Lists.newArrayList(COLOR.RED));
    Set<COLOR> ports6 = Sets.newHashSet(COLOR.RED);
    Collection<COLOR> col = new ArrayList<>();
    Set<COLOR> col2 = Collections.unmodifiableSet(EnumSet.of(COLOR.RED, COLOR.ORANGE));
    Set<COLOR> col3 = Collections.unmodifiableSet(new HashSet<COLOR>());
    Set<COLOR> col4 = rgb();

    Set<COLOR> col5 = ImmutableSet.<COLOR>of();
    Set<COLOR> col6 = ImmutableSet.of(COLOR.RED, COLOR.ORANGE);
    Set<COLOR> col7 = ImmutableSet.of(COLOR.RED, COLOR.BLUE, COLOR.RED, COLOR.ORANGE, COLOR.GREEN, COLOR.ORANGE, COLOR.BLUE);

    Set<COLOR> col8 = Set.of(COLOR.RED);
    Set set= EnumSet.of(E.E1,E.E2,E.E3,E.E4,E.E5,E.E6);

    // We are not computing the exact runtime type when the initializer is not a method invocation/new class.
    Set<COLOR> col3_1 = Collections.unmodifiableSet(warm3);
    Set<COLOR> col3_2 = Collections.unmodifiableSet(warm4);
    Set<COLOR> col3_3 = Collections.unmodifiableSet(ports); // FN, we are not computing the runtime type of the argument

    Set<COLOR> ternaryInit = param.isEmpty() ? EnumSet.allOf(COLOR.class) : EnumSet.of(COLOR.GREEN);
    Set<COLOR> ternaryInit2 = param.isEmpty() ? new HashSet<>() : new HashSet<>(); // FN: acceptable corner case

    int i = 42;
    Set<COLOR> switchExpressionInit = switch (i) {
      case 1 -> EnumSet.of(COLOR.GREEN);
      default -> EnumSet.allOf(COLOR.class);
    };
  }

  private Set<COLOR> rgb() {
    return EnumSet.of(COLOR.RED, COLOR.GREEN, COLOR.BLUE);
  }
}

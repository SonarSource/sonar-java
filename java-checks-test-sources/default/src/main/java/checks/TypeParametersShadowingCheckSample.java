package checks;

import java.util.List;
import java.util.function.Function;

public class TypeParametersShadowingCheckSample<T0> {
  class TypeParameterHidesAnotherType<T> {

    public class Inner<T> {

      //...
    }
    public class Inner2<T0> {


      //...
    }
    private <T> T method() {

      return null;
    }
  }

  class NoTypeParameterHiding<T> {
    public class InnerS1<S> {
      List<S> listOfS;
    }
    public class InnerS2<S> {
      List<S> listOfS;
    }
    private <V> V method() {
      return null;
    }
  }

  class MultipleHiding<T, Q> {
    public class Inner<T> {

      private <T> T method2() {
        return null;
      }
      private <Q> T method() {


        return null;
      }
    }
    private <T> T method2() {
      return null;
    }
  }

  class TypeExtend<E extends Comparable<E>, Q> {

    public class Inner<E extends Q> {

    }
    public class Inner2<P extends E> {
    }
  }

  class DeeplyNestedIntoAnonymousClass<T> {
    public class Inner<S> {
      private <Q> T method() {
        new Function<Integer, Integer>() {
          class InnerAnonymousHidingT<T> {


            //...
          }
          class InnerAnonymousHidingS<S> {


            //...
          }
          class InnerAnonymousHidingQ<Q> {


            //...
          }
          @Override
          public Integer apply(Integer o) {
            return null;
          }
        };
        return null;
      }
    }
  }

  // Static members are not subject to scoping problem, since they anyway don't have access to the outer scope
  private static <T0> T0 methodBefore() {
    return null;
  }
  public static class Inner<T0, P, Q> {
    private <Q> Q method2() {
      return null;
    }
    // Actually hiding the one from the static class
    private <T0> Q method3() {
      return null;
    }
    private static <P> P method1() {
      new Function<Integer, Integer>() {
        class InnerAnonymousHidingT<P> {


          //...
        }
        @Override
        public Integer apply(Integer o) {
          return null;
        }
      };
      return null;
    }
  }
  private static <T0> T0 methodAfter() {
    return null;
  }

  public static class Inner2 {

    private <T0> T0 method() {
      return null;
    }
  }

}

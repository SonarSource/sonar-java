package checks;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import javax.annotation.Resource;
import javax.inject.Inject;
import org.springframework.beans.factory.annotation.Autowired;

class LeastSpecificTypeCheckSample {

  public void test1(ArrayList<Object> list) {
    System.out.println(list.size());
  }

  void testNotPublic(ArrayList<Object> list) {
    System.out.println(list.size());
  }

  public void test2(ArrayList<Object> list) {
    list.sort(Comparator.comparingInt(Object::hashCode));
  }

  public void test3(ArrayList<Object> list) {
    list.trimToSize();
  }

  public void dontSuggestObject(List list) {
    list.equals("Test");
  }

  public void ignoreStringParams(String s) {
    s.charAt(0);
  }

  @Resource
  public void resourceAnnotatedMethod3(List<Object> list) {
    for (Object o : list) {
      o.toString();
    }
  }

  @Inject
  public void injectAnnotatedMethod1(List<Object> list) {
    for (Object o : list) {
      o.toString();
    }
  }

  @Autowired
  public void autowiredMethod1(List<Object> list) {
    for (Object o : list) {
      o.toString();
    }
  }

  @Resource
  public void resourceAnnotatedMethod4(Collection<Object> list) {
    for (Object o : list) {
      o.toString();
    }
  }

  @Inject
  public void injectAnnotatedMethod2(Collection<Object> list) {
    for (Object o : list) {
      o.toString();
    }
  }

  @Autowired
  public void autowiredMethod2(Collection<Object> list) {
    for (Object o : list) {
      o.toString();
    }
  }

  @Autowired
  public void autowiredMethod3(List<Object> list) {
    list.sort(Comparator.comparingInt(Object::hashCode));
  }

  @Autowired
  public void autowiredMethod4(List<Object> list) {
    list.size();
  }

  @jakarta.annotation.Resource
  public void jakartaResourceAnnotatedMethod3(List<Object> list) {
    for (Object o : list) {
      o.toString();
    }
  }

  @jakarta.inject.Inject
  public void jakartaInjectAnnotatedMethod1(List<Object> list) {
    for (Object o : list) {
      o.toString();
    }
  }

  @jakarta.annotation.Resource
  public void jakartaRAnnotatedMethod4(Collection<Object> list) {
    for (Object o : list) {
      o.toString();
    }
  }

  @jakarta.inject.Inject
  public void jakartaInjectAnnotatedMethod2(Collection<Object> list) {
    for (Object o : list) {
      o.toString();
    }
  }

  public static void staticMethod(List<Object> list) {
    list.size();
  }

  public static List returnArg(List list) {
    if (list.size() > 0) {
      return list;
    }
    return null;
  }

  public interface IA {
    default void a() {
    }
  }

  public interface IB {
    default void b() {
    }
  }

  public class S implements IA, IB {

  }

  public class C extends S {
  }

  public void test4(C arg) {
    arg.a();
    arg.b();
  }

  interface ITest {
    int doIt(List<Object> list);
  }

  class Test implements ITest {

    @Override
    public int doIt(List<Object> list) {
      return list.size();
    }
  }

  public static void passedAsArgument(List<Integer> list) {
    Integer min = Collections.min(list);
  }

  public interface IBase {
    void b2();
  }

  abstract static class Base implements IBase {
    public abstract void b();
  }

  protected static class ProtectedBase extends Base {
    @Override
    public void b2() {
    }

    @Override
    public void b() {
    }
  }

  public static class Visibility extends ProtectedBase {

  }

  public static void visibility(Visibility vis) {
    vis.b2();
    vis.b();
  }

  protected static class Visibility2 extends ProtectedBase {
  }

  public static void visibility(Visibility2 vis) { // False-Negative
    vis.b();
  }

  enum MyEnum {
    A
  }

  public static void testEnum(MyEnum myEnum) {
    myEnum.name();
  }

  public static void enhancedForLoop(List<Object> list) {
    for (Object o : list) {
      o.toString();
    }
  }

  class BaseField {
    public Object field;
  }

  class E extends BaseField {

  }

  public static void fieldsAreIgnored(E e) {
    e.field.toString();
  }

  private static class PrivateClass implements IBase {
    void m2() {
    }

    @Override
    public void b2() {
    }
  }

  protected static class ProtectedClass extends PrivateClass {

  }

  static class PackageClass extends ProtectedClass {

  }

  public static void coverage(PrivateClass c) {
    c.b2();
  }

  public static void coverage2(PackageClass c) {
    c.m2();
  }

  public static void primitiveTypesAreIgnored(int i, long l, double d, float f, byte b, short s, char c, boolean boo) {
  }

  public BigDecimal getUnaryOperator(UnaryOperator<BigDecimal> func) {
    // issue exception because UnaryOperator<BigDecimal> is a better functional interface usage than Function<BigDecimal, BigDecimal>
    return func.apply(BigDecimal.ONE);
  }

  public BigDecimal getFunction(Function<BigDecimal, BigDecimal> func) { // S4276 issue to promote UnaryOperator<BigDecimal>
    return func.apply(BigDecimal.ONE);
  }
}

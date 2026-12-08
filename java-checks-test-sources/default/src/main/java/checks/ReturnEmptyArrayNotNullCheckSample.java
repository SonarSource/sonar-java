package checks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.CheckForNull;
import javax.annotation.Nullable;
import org.springframework.batch.item.ItemProcessor;

class ReturnEmptyArrayNotNullCheckSampleA {

  public ReturnEmptyArrayNotNullCheckSampleA() {
    return;
  }

  public void f1() {     
    return;
  }

  public int[] f2() {
    return null;

  }

  public Object f3() {
    return null;        
  }

  public Object f4()[] {
    return null;
  }

  public int[] f5(boolean cond) {
    new ReturnEmptyArrayNotNullCheckSampleB() {
      public Object g1() {
        return null;    
      }

      public int[] g2() {
        return null;
      }
    };
    if (cond) {
      return new int[0];
    }
    return null;
  }

  public List f6() {
    return null;
  }

  public ArrayList f7() {
    return null;
  }

  public Set<Integer> f8(boolean cond) {
    if (cond) {
      return Collections.EMPTY_SET;
    }
    return null;
  }

  public <T> List<Integer>[] f9() {
    return null;
  }

  public java.util.Collection f10() {
    return null;
  }
}

interface ReturnEmptyArrayNotNullCheckSampleB{
  default int[] a(){
    return null;
  }

  default int[] b(){
    return new int[4];
  }

  default List<String> c(){
    return null;
  }

  default List<String> d(){
    return new ArrayList<String>();
  }

  default <T> int[] e(){
    return null;
  }

  default <T> int[] f(){
    return new int[4];
  }
}

class ReturnEmptyArrayNotNullCheckSampleC {
  @SuppressWarnings("Something")
  public int[] gul() {
    return null;
  }

  @Nullable
  public Object foo() {
    return null; 
  }
  
  @javax.annotation.CheckForNull
  public Object bar() {
    return null; 
  }
  
  @javax.annotation.Nullable
  public int[] fool() {
    return null; 
  }

  public int @org.jspecify.annotations.Nullable [] fool_jspecify() {
    return null;
  }

  @CheckForNull
  public int[] bark() {
    return null; 
  }

  @jakarta.annotation.Nullable
  public int[] jakartaArr() { return null; }

  int[] qix(){
    takeLambda(a -> {
      return null;
    });
    return new int[1];
  }

  static final Object CONSTANT = takeLambda(a->{return null;});

  private static Object takeLambda(Function<String, Object> o) {
    return o.apply("");
  }
}

class ReturnEmptyArrayNotNullCheckSampleD implements ItemProcessor<Integer, List<String>> {
  @Override
  public List<String> process(Integer i) {
    return null;
  }

  public List<String> process2(Integer i) {
    return null;
  }
}

interface ReturnEmptyArrayNotNullCheckSampleE {
  List<String> bar();
}

class ReturnEmptyArrayNotNullCheckSampleF implements ReturnEmptyArrayNotNullCheckSampleE {
  @Override
  public List<String> bar() {
    return null;
  }
}

class ReturnEmptyArrayNotNullCheckSampleG implements ItemProcessor<Integer, List<String>>, ReturnEmptyArrayNotNullCheckSampleE {
  @Override
  public List<String> bar() {
    return null;
  }

  @Override
  public List<String> process(Integer integer) throws Exception {
    return Collections.emptyList();
  }
}

class ReturnEmptyArrayNotNullCheckSampleH implements ItemProcessor<Integer, Integer[]> {
  @Override
  public Integer[] process(Integer a) {
    return null;
  }

  public int[] process(String a) {
    return null;
  }
}

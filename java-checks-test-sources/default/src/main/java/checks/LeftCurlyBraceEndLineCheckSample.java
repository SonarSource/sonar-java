package checks;

import java.io.Closeable;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.annotation.Documented;
import java.util.List;
import org.sonar.api.Properties;

class LeftCurlyBraceEndLineCheckSample {
  
  private static final int MY_CONST;
  static
  {

    MY_CONST = 0;
  }
  
  public enum MyEnum {
    A(1)
    // Duplicated issue...
    {
    },
    B(2),
    C(42) {
    };
    
    int value;
    
    MyEnum(int value) {
      this.value = value;
    }
  }
  
  public LeftCurlyBraceEndLineCheckSample() {
  }
  
  public void bar() throws Exception
  {
    class InnerClass
    {
    }
  }
  
  void doStuff(boolean test, MyEnum myEnum, List myList) throws IOException
  {
    if (test)
      System.out.println();
    
    if (test) {
    } else
    {
    }
    
    switch (myEnum)
    {
      case A:
        break;
      default:
        break;
    }
    
    do {
    } while(test);
    
    while (test)
    {
    }
    
    for (int i = 0; i < 10; i++)
    {
    }
    
    for (Object object : myList) {
    }
    
    synchronized (myList)
    {
    }
    
    try
    {
    } catch(Exception e)
    {
    }
    
    try (FileInputStream fis = new FileInputStream(""))
    {
    } finally
    {
    }
    
    Closeable c = new Closeable()
    {
      @Override
      public void close() throws IOException {
      }
    };
    
    Closeable c2 = new Closeable() {
      @Override
      public void close() throws IOException {
        
      }
    };
    
    LABEL:
    {
      doSomethingElse();
    }
  }
  
  public void myMethod(boolean something, boolean something3, boolean something4, boolean param1, boolean param2, boolean param3) {
    if(something)
    {
      doSomethingElse();
    } else {
      doSomethingElse();
    }
    if( param1 && param2 && param3
      && something3 && something4)
    {
      doSomethingElse();
    }
  }

  private void doSomethingElse() {
  }

  {
    System.out.println("static intializer");
  }

  public void foo() {
    {
    }
  }
}

class LeftCurlyBraceEndLineCheckSampleBar extends LeftCurlyBraceEndLineCheckSample {
}

class LeftCurlyBraceEndLineCheckSampleReBar extends checks.LeftCurlyBraceEndLineCheckSample {
}

abstract class Dul implements Closeable
{
}

class Goo<T>
{
}

abstract class MyList<E> implements List<E>
{
}

@Properties(
{
})
class Exceptions {
  int[] numbers = new int[]
{ 0, 1 };
}

/**
<p>An annotation on a constructor that shows how the parameters of
that constructor correspond to the constructed object's getter
methods.  For example:

<blockquote>
<pre>
public class Point {
    &#64;ConstructorProperties({"x", "y"})
    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    private final int x, y;
}
</pre>
</blockquote>

The annotation shows that the first parameter of the constructor
can be retrieved with the {@code getX()} method and the second with
the {@code getY()} method.  Since parameter names are not in
general available at runtime, without the annotation there would be
no way to know whether the parameters correspond to {@code getX()}
and {@code getY()} or the other way around.</p>

@since 1.6
*/
@Documented
@interface ConstructorProperties {
 /**
    <p>The getter names.</p>
    @return the getter names corresponding to the parameters in the
    annotated constructor.
 */
 String[] value();
}

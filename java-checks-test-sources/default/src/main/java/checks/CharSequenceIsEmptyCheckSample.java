package checks;

import java.nio.CharBuffer;

public class CharSequenceIsEmptyCheckSample {

  public boolean testStringBuilder(StringBuilder sb1, StringBuilder sb2) {
    boolean b;

    b = sb1.length() == 0;

    b = sb2.length() <= 0;
    // fix@qf2 {{Replace with "isEmpty()"}}

    

    b = 0 >= sb1.length();
    b = 1 > sb2.length();
    
    return b;
  }
  

  public boolean testStringBuffer(StringBuffer buf1, StringBuffer buf2) {
    boolean b;

    b = buf1.length() == 0;

    b = buf2.length() < 1;
    // fix@qf3 {{Replace with "isEmpty()"}}



    b = 0 != buf1.length();
    b = 1 <= buf2.length();
    
    return b;
  }

  public boolean testCharBuffer(CharBuffer cb1, CharBuffer cb2) {
    boolean b;

    b = cb1.length() == 0;

    b = cb2.length() > 0;
    // fix@qf4 {{Replace with "isEmpty()"}}


    

    b = 0 == cb1.length();
    b = 0 < cb2.length();
    
    return b;
  }

  

  public boolean testCharSequence(CharSequence cs1, CharSequence cs2) {
    boolean b;

    b = cs1.length() == 0;

    b = cs2.length() >= 1;
    // fix@qf5 {{Replace with "isEmpty()"}}


    

    b = 0 == cs1.length();
    b = 1 <= cs2.length();
    
    // Proper way using isEmpty
    b = cs1.isEmpty();
    b = !cs2.isEmpty();
    
    return b;
  }

  public void nonRelated(Foo f){
    boolean b = f.length() == 0;
  }

  static class Foo {
    int length(){
      return 0;
    }
  }
}

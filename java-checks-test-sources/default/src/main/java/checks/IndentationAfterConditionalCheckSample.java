package checks;

import java.io.EOFException;
import java.io.IOException;
import java.util.List;

class IndentationAfterConditionalCheckSample {
  public int foo() throws IOException {
    int i = 0;
    if (i <= 1)

    i = 1;

    i++;

    if(i > 0)

    // ......
    doTheOtherThing();

    //.....
    doTheThing();

    if (i <= 1) {
      i = 1;
      i = 2;
      i++;
    }

    if (i <= 1)
      i = 1;

    if (i == 0)
          return 1;

    if(i <= 11)

    doTheThing();

    doTheOtherThing();
    somethingElseEntirely();

    if (i != 0)
        i++;

    if(i <= 1)

    i=1;
    i++;

    if(i==10)


    i=10;

    if (i == 5)
    doTheThing();
    else if(i == 6)
    somethingElseEntirely();
    else
    doTheThing();
    doTheOtherThing();

      if(i == 0)
    doTheThing();
      else
    doTheOtherThing();

    if(i > 10)
      i =100;
    i++;

    for (; i <= 1;)

    i = 1;

    i++;

    for (; i <= 1;) {
     i = 1;
     i++;
    }

    for (; i <= 1;)
      i = 1;

    while (i <= 10)
      i++;

    while (i <= 10) {
      i++;
      i += 10;
    }

    while(i<=11)

    i++;

    i+=10;

    List<Integer> l=null;
    for(Integer ii : l)
      return i;

    for(Integer ii : l)

    i=1;

    i=2;

    for(Integer ii : l)

   if(ii == 1)
// [^[el=+2;ec=7]<
   i++;
   i=2;

    if(i ==1)
  i++;
    else
      i++;

    for(i =0;i<10;i++)

  if(i==1)

    i++;
    if(i == 1)
      if(i == 2)

      i++;

      i+=2;
      
    if(i == 0)
      i++;
    else if(i == 1)
      i = 1;
    else    if(i ==3)
      return i;
    else

    i=1;

    
    while(i<=0)
      for(;i<10;)

     if(i<1)

    return 2;   

    
    if(i == 1)
      return i;
    else
    {
      i++;
    }
    
    while(i>1)
      if(i==1)
    return i;
   
    if (i < 2) {
      if ((i > 0) && (i > 3))

    return i;

      return 1;
    }

    int n = 0;
    int len = 123;
    int off = 1;
    byte[] b = new byte[1];
    
    while (n < len) {
      int count = System.in.read(b, off + n, len - n);
      if (count < 0)
    throw new EOFException();
      n += count;
  }
    
    if(true) {
      if(i ==1)
  return 1;
    }
    if(i==0)
      i++;
    else if(i==1)
      if(i==2)
        i++;
      else 
        i++;
    else if(i ==2)

    i+=2;  

    else 
      if(i==1)
        return 1;
    if (i > 0)
      if (i >1)
      doTheThing();
      else
        doTheOtherThing();
    else
      somethingElseEntirely();

    if (i > 0) {
      doTheThing();
    } else
      return i;

    if (i > 0) {
      doTheOtherThing();
    } else
    return i;

    if (i > 0) {
      doTheOtherThing();
    } else if (i < 0)
      return i;

    if (i > 0) {
      doTheOtherThing();
    } else if (i < 0)
    return i;

    if (i > 0) {
      doTheOtherThing();
    }
      else if (i < 0)
      return i;

    return i;
  }

  public void doTheThing() {};
  public void doTheOtherThing() {};
  public void somethingElseEntirely() {};
}

package checks;

class RightCurlyBraceSameLineAsNextBlockCheckSample {
  public void myMethod(boolean something, boolean somethingElse) {
    if(something) {
      executeTask();
    } else if (somethingElse) {
      doSomethingElse();
    }
    else {

                                         // fix@qf1 {{Move to the same line as the closing curly brace}}

       generateError();
    }
    
    if (something) {
      executeTask();
    }
    
    if (something)
      executeTask();
    else {
      generateError();
    }
    {
      try {
        generateOrder();
      }
      catch (RuntimeException e) {

                                           // fix@qf2 {{Move to the same line as the closing curly brace}}

        log(e);
      } catch (Exception e) {
        log(e);
      }


    finally {

                                         // fix@qf3 {{Move to the same line as the closing curly brace}}

      closeConnection();
    }

    }
    
    try {
      generateOrder();
    }
    catch (Exception e) {
      log(e);
    }
  }

  private void closeConnection() {
  }

  private void generateError() {
  }

  private void doSomethingElse() {
  }

  private void generateOrder() {
  }

  private void executeTask() {
  }
  void log(Exception e) {
  }
}

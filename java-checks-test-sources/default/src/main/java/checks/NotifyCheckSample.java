package checks;

class MyThread extends Thread{

  @Override
  public void run(){
    synchronized(this){
      // ...
      notify();

      // fix@qf1 {{Replace with "notifyAll()"}}

      notifyAll();
    }
  }
}

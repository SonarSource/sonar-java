/*
 * SonarQube Java
 * Copyright (C) 2012-2025 SonarSource Sàrl
 * mailto:info AT sonarsource DOT com
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the Sonar Source-Available License Version 1, as published by SonarSource SA.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the Sonar Source-Available License for more details.
 *
 * You should have received a copy of the Sonar Source-Available License
 * along with this program; if not, see https://sonarsource.com/license/ssal/
 */
package checks;

public class VirtualThreadUnsupportedMethodsSample extends VirtualThreadUnsupportedMethodsParentSample{

  void noncompliant(Thread.Builder.OfVirtual builder) {
    var vt = builder.unstarted(() -> {

    });
    vt.setDaemon(true);

    vt.setPriority(1);

    vt.getThreadGroup();

    Thread.startVirtualThread(() -> {

    }).setDaemon(true);


    var newBuilder = Thread.ofVirtual();
    var vt1 = newBuilder.unstarted(() -> {
    });
    vt1.setDaemon(true);
    vt1.setPriority(1);
    vt1.getThreadGroup();

    var vt2 = Thread.ofVirtual().unstarted(() -> {
    });
    vt2.setDaemon(true);
    vt2.setPriority(1);
    vt2.getThreadGroup();

    var vt3 = Thread.ofVirtual().start(() -> {
    });
    vt3.setDaemon(true);
    vt3.setPriority(1);
    vt3.getThreadGroup();

    var vt4 = Thread.startVirtualThread(() -> {
    });
    vt4.setDaemon(true);
    vt4.setPriority(1);
    vt4.getThreadGroup();
  }

  void compliant(){
    Thread.startVirtualThread(() -> {
    });
    Thread.ofVirtual().unstarted(() -> {
    });
    Thread.ofVirtual().start(() -> {
    });
    var t = new Thread();
    t.setDaemon(true);
    t.setPriority(1);
    t.getThreadGroup();

    var t2 = Thread.ofPlatform().unstarted(() -> {
    });
    t2.setDaemon(true);
    t2.setPriority(1);
    t2.getThreadGroup();

    Thread.ofPlatform().start(() -> {
    }).setDaemon(true);

    new Thread().setDaemon(true);

    falseNegatives(Thread.startVirtualThread(()-> { }));
  }

  void falseNegatives(Thread virtualAtRuntime){
    virtualAtRuntime.setDaemon(true); // False negative
    outerVirtualThread.setDaemon(true); // False negative
  }

  class IdentifierTreeImplTest {

    SampleThread thread = new SampleThread();

    public void test() {
      thread.start();
    }

    private class SampleThread extends Thread {
      @Override
      public void run() {
        setDaemon(true); // generates => mit.methodSelect() instanceof IdentifierTreeImpl
      }
    }

  }

}

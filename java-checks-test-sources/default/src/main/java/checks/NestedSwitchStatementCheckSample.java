package checks;

import java.util.List;

class NestedSwitchStatementCheckSample {
  void foo() {
    int myVar = 0;
    switch (myVar) {
      case 0:
        switch (0) {
          case 0:
          case 1:
            System.out.println();
            switch (1){

              case 0:
              case 1:
                break;
            }
          case 2:
            break;
        }
      case 1:
        switch (2) {
          case 0:
          case 1: 
            switch (3) {
              case 0: 
                System.out.println();
              case 1:
                break;
            }
            break;
          case 2: 
            break;
        }
        break;
      case 2: 
        break;
      default:{
        switch(4) {
          case 0:
            switch(5) {
              default:
                break;
            } 
            break;
          case 1: {
            switch (6) {
              case 0:
                break;
            }
          }
        }
      }
    }
  }
}

class NestedSwitchStatementCheckSampleB {
  List<Integer> list;
  void foo2() {
    int i = 0;
    switch(i) {
      case 1:
        break;
      case 2: {
        for(;i<3;i++) {
          switch(i) {
            case 0:
              break;
            case 2:{
              new Thread() {
                public void run() {
                  System.out.println();
                  int i = 0;
                  switch(i) {
                    case 0: 
                      break;
                    case 1:
                      break;
                  }
                }
              }.start();
              break;
            }
            case 3:
              list.stream().filter(x -> {
                switch(x) {
                  case 0:
                    return true;
                  case 1:
                    return false;
                }
                return true;
              });
              break;
            default:
              break;
          }
        }
      }
    }
  }
  void foo3(int i) {
    switch (i) {
      case 0:
      case 42:
        class NestedSwitchStatementCheckSampleC { // nested class
          void bar(int j) {
            switch (j) {
              case 42:
                System.out.println("");
                break;
              case 0:
                break;
              default:
                break;
            }
          }
        }
        new NestedSwitchStatementCheckSampleC().bar(i);
        break;
      default:
        break;
    }
  }
}

package checks;

class AnonymousClassOnFunctionalInterfaceCheckGwtSample {

  interface ClickHandler {
    void onClick(String event);
  }

  void addClickHandler(ClickHandler handler) {
  }

  void register() {
    addClickHandler(new ClickHandler() {
      @Override
      public void onClick(String event) {
      }
    });
  }
}

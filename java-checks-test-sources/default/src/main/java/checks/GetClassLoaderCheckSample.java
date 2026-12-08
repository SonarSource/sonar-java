package checks;

class GetClassLoaderCheckSample {
  void foo(){
    ClassLoader cl = this.getClass()
      .getClassLoader();

  }
}

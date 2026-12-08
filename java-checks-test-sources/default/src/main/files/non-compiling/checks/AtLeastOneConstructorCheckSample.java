class AtLeastOneConstructorCheckSample {
  @EJB
  private MyObject foo;
  @Resource
  private MyObject foo2;
}

@Unknown
class AtLeastOneConstructorCheckAnnotatedUnknown  {
  private MyObject foo;
}

class WithValueAnnotation {
  @Value("${app.field}")
  private int field;
}

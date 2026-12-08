class NestedSwitchStatementCheck
{
  void switchExpressions(MyEnum myEnum)
  {
    int i = switch (myEnum)
      {
        case A:
          yield 1;
        default:
          yield 2;
      };

    int j = switch (myEnum) {
      case A:
        yield 1;
      default:
        yield 2;
    };
  }

  enum MyEnum
  {A, B}
}

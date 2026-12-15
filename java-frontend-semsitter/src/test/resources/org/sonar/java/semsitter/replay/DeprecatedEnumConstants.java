enum DeprecatedEnumConstants {
  @Deprecated
  OLD,
  CURRENT;

  static final DeprecatedEnumConstants DEFAULT = OLD;

  boolean isOld(DeprecatedEnumConstants other) {
    return other == DeprecatedEnumConstants.OLD;
  }
}

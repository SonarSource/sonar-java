package checks.OmitPermittedTypesCheck;

sealed class InSameFileA permits

  InSameFileB,

  InSameFileC,

  InSameFileD,

  InSameFileE {}

// fix@qf0 {{Remove permitted list}}

final class InSameFileB extends InSameFileA {}
final class InSameFileC extends InSameFileA {}
final class InSameFileD extends InSameFileA {}
final class InSameFileE extends InSameFileA {}

sealed class InSameClassA {
  final class InSameClassB extends InSameClassA {}
  final class InSameClassC extends InSameClassA {}
}

sealed class InSameFile2A permits InSameFile2B, InSameFile2C {}

// fix@qf1 {{Remove permitted list}}

final class InSameFile2B extends InSameFile2A {}
sealed class InSameFile2C extends InSameFile2A permits InSameFile2D {}

// fix@qf2 {{Remove permitted list}}

non-sealed class InSameFile2D extends InSameFile2C {}

sealed class InOtherFile2A permits InOtherFile2B, InOtherFile2C {}

sealed class PartiallyInOtherFile2A permits PartiallyInOtherFile2B, PartiallyInOtherFile2C {}
final class PartiallyInOtherFile2B extends PartiallyInOtherFile2A {}

sealed class InSameFile3A {}
final class InSameFile3B extends InSameFile3A {}

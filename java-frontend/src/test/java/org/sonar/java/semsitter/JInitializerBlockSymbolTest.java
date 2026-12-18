/*
 * SonarQube Java
 * Copyright (C) SonarSource Sàrl
 * mailto:info AT sonarsource DOT com
 *
 * You can redistribute and/or modify this program under the terms of
 * the Sonar Source-Available License Version 1, as published by SonarSource Sàrl.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the Sonar Source-Available License for more details.
 *
 * You should have received a copy of the Sonar Source-Available License
 * along with this program; if not, see https://sonarsource.com/license/ssal/
 */
package org.sonar.java.semsitter;

import org.junit.jupiter.api.Test;
import org.sonar.java.model.Symbols;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;

import static org.assertj.core.api.Assertions.assertThat;

class JInitializerBlockSymbolTest {

  @Test
  void exposes_static_and_instance_initializer_properties() {
    JSema sema = new JSema();
    Symbol.TypeSymbol owner = sema.typeSymbol("p.Owner");

    JInitializerBlockSymbol staticInit = new JInitializerBlockSymbol(owner, true);
    JInitializerBlockSymbol instanceInit = new JInitializerBlockSymbol(owner, false);

    assertThat(staticInit.isStatic()).isTrue();
    assertThat(staticInit.name()).isEqualTo("<clinit> (initializer block)");
    assertThat(staticInit.signature()).isEqualTo("Owner.<clinit> (initializer block)");

    assertThat(instanceInit.isStatic()).isFalse();
    assertThat(instanceInit.name()).isEqualTo("<init> (initializer block)");
    assertThat(instanceInit.signature()).isEqualTo("Owner.<init> (initializer block)");

    assertThat(staticInit.declaration()).isNull();
    assertThat(staticInit.parameterTypes()).isEmpty();
    assertThat(staticInit.declarationParameters()).isEmpty();
    assertThat(staticInit.returnType()).isSameAs(Symbol.TypeSymbol.UNKNOWN_TYPE);
    assertThat(staticInit.thrownTypes()).isEmpty();
    assertThat(staticInit.overriddenSymbols()).isEmpty();
    assertThat(staticInit.owner()).isSameAs(owner);
    assertThat(staticInit.enclosingClass()).isSameAs(owner);
    assertThat(staticInit.type()).isSameAs(Type.UNKNOWN);
    assertThat(staticInit.metadata()).isSameAs(Symbols.EMPTY_METADATA);
    assertThat(staticInit.usages()).isEmpty();
    assertThat(staticInit.isMethodSymbol()).isTrue();
    assertThat(staticInit.isVariableSymbol()).isFalse();
    assertThat(staticInit.isTypeSymbol()).isFalse();
    assertThat(staticInit.isPackageSymbol()).isFalse();
  }

  @Test
  void exposes_default_flags_as_false() {
    JSema sema = new JSema();
    JInitializerBlockSymbol staticInit = new JInitializerBlockSymbol(sema.typeSymbol("p.Owner"), true);

    assertThat(staticInit.isFinal()).isFalse();
    assertThat(staticInit.isEnum()).isFalse();
    assertThat(staticInit.isInterface()).isFalse();
    assertThat(staticInit.isAbstract()).isFalse();
    assertThat(staticInit.isPublic()).isFalse();
    assertThat(staticInit.isPrivate()).isFalse();
    assertThat(staticInit.isProtected()).isFalse();
    assertThat(staticInit.isPackageVisibility()).isFalse();
    assertThat(staticInit.isDeprecated()).isFalse();
    assertThat(staticInit.isVolatile()).isFalse();
    assertThat(staticInit.isUnknown()).isFalse();
    assertThat(staticInit.isOverridable()).isFalse();
    assertThat(staticInit.isParametrizedMethod()).isFalse();
    assertThat(staticInit.isDefaultMethod()).isFalse();
    assertThat(staticInit.isSynchronizedMethod()).isFalse();
    assertThat(staticInit.isVarArgsMethod()).isFalse();
    assertThat(staticInit.isNativeMethod()).isFalse();
  }
}

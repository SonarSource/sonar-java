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
package org.sonar.java.semsitter.converter;


/** The parts that translate one document, each created once and sharing one {@link ConversionState}. */
final class ConverterParts {
  final DeclarationConverter declarations;
  final MemberConverter members;
  final StatementConverter statements;
  final SwitchConverter switches;
  final NameConverter names;
  final ExpressionConverter expressions;
  final InvocationConverter invocations;
  final LambdaConverter lambdas;
  final TypeConverter typeTrees;

  ConverterParts(ConversionState state) {
    declarations = new DeclarationConverter(state);
    members = new MemberConverter(state);
    statements = new StatementConverter(state);
    switches = new SwitchConverter(state);
    names = new NameConverter(state);
    expressions = new ExpressionConverter(state);
    invocations = new InvocationConverter(state);
    lambdas = new LambdaConverter(state);
    typeTrees = new TypeConverter(state);
  }
}

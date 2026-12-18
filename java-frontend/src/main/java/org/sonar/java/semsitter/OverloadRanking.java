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

import java.util.List;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;

/** Ranks applicable overloads to pick the most specific one. */
public final class OverloadRanking {

  private OverloadRanking() {
  }

  public static boolean applicable(Symbol.MethodSymbol method, List<Type> arguments, int phase) {
    List<Type> parameters = method.parameterTypes();
    int count = parameters.size();
    boolean varargs = phase == 2 && method.isVarArgsMethod();
    if (varargs ? (arguments.size() < count - 1) : (arguments.size() != count)) {
      return false;
    }
    for (int i = 0; i < arguments.size(); i++) {
      Type parameter = varargs && i >= count - 1 ? ((Type.ArrayType) parameters.get(count - 1)).elementType() : parameters.get(i);
      if (!convertible(arguments.get(i), parameter, phase > 0)) {
        return false;
      }
    }
    return true;
  }

  public static boolean moreSpecific(Symbol.MethodSymbol method, Symbol.MethodSymbol other) {
    List<Type> mine = method.parameterTypes();
    List<Type> theirs = other.parameterTypes();
    if (mine.size() == theirs.size()) {
      for (int i = 0; i < mine.size(); i++) {
        if (!mine.get(i).erasure().isSubtypeOf(theirs.get(i).erasure())) {
          return false;
        }
      }
      return true;
    }
    if (!other.isVarArgsMethod() || (!method.isVarArgsMethod() && mine.size() < theirs.size())) {
      return false;
    }
    int count = Math.max(mine.size(), theirs.size());
    for (int i = 0; i < count; i++) {
      Type myParam = varargsParameter(method, mine, i);
      Type theirParam = varargsParameter(other, theirs, i);
      if (!myParam.erasure().isSubtypeOf(theirParam.erasure())) {
        return false;
      }
    }
    return true;
  }

  private static Type varargsParameter(Symbol.MethodSymbol method, List<Type> parameters, int index) {
    if (method.isVarArgsMethod() && index >= parameters.size() - 1) {
      Type last = parameters.get(parameters.size() - 1);
      return last instanceof Type.ArrayType array ? array.elementType() : last;
    }
    return parameters.get(index);
  }

  private static boolean convertible(Type argument, Type parameter, boolean boxing) {
    Type target = parameter.erasure();
    if (argument.isUnknown() || target.isUnknown() || argument.erasure().isSubtypeOf(target)) {
      return true;
    }
    if (!boxing || argument.isPrimitive() == target.isPrimitive()) {
      return false;
    }
    Type converted = argument.isPrimitive() ? argument.primitiveWrapperType() : argument.primitiveType();
    return converted != null && converted.isSubtypeOf(target);
  }
}

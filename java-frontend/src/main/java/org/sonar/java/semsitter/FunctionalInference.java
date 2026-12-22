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

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import org.sonar.plugins.java.api.semantic.Type;

import static org.sonar.java.semsitter.SemaFacts.erase;
import static org.sonar.java.semsitter.SemaFacts.text;

/** Parameter and result types of lambdas and method references, inferred from their functional target. */
public final class FunctionalInference {

  private final JSema sema;

  public FunctionalInference(JSema sema) {
    this.sema = sema;
  }

  /**
   * The functional interface {@code parameter} with only the type argument its method returns known, as the type a
   * function that produces {@code produced} has there, or null when {@code parameter} is not such an interface.
   */
  @Nullable
  public Type functionProducing(Type parameter, Type produced) {
    if (!(parameter instanceof JType declared) || !declared.isParameterized() || produced.isUnknown() || produced.isTypeVar() || Substitution.mentionsTypeVariable(produced)) {
      return null;
    }
    JMethodSymbol functional = sema.lookup().functionalMethod(declared);
    Integer position = functional == null ? null : sema.substitution().returnedClassVariable(functional, declared);
    if (position == null || position >= declared.args.size()) {
      return null;
    }
    JType boxed = sema.asJType(produced.isPrimitive() ? produced.primitiveWrapperType() : produced);
    List<JType> arguments = new ArrayList<>();
    for (int i = 0; i < declared.args.size(); i++) {
      arguments.add(i == position ? boxed : JType.unknown(sema));
    }
    return JType.inferred(sema, declared.erasure().fullyQualifiedName(), arguments);
  }

  /** Whether {@code method} returns a type variable, as the descriptor erases it or as its source declares it. */
  public boolean returnsClassVariable(JMethodSymbol method) {
    JsonObject returned = sema.substitution().declaredReturn(method);
    Type declared = method.returnType().type();
    if (returned == null) {
      return declared != null && declared.isTypeVar();
    }
    return "typevar".equals(text(returned, "kind"));
  }

  /**
   * What {@code Type::method} yields when the method returns a class type variable, read from the first
   * parameter of {@code function}, the receiver it is applied to; null when that is not known.
   */
  @Nullable
  public Type unboundReferenceResult(JMethodSymbol method, Type function) {
    JMethodSymbol functional = sema.lookup().functionalMethod(function);
    if (method.isStatic() || functional == null || sema.inference().declaresTypeVariables(method, false)) {
      return null;
    }
    List<Type> parameters = sema.substitution().invocationParameters(functional, sema.inference().groundType(function), List.of());
    if (parameters.isEmpty() || method.owner().type() == null) {
      return null;
    }
    return resultOn(method, sema.inference().groundType(parameters.get(0)));
  }

  /**
   * What {@code expression::method} yields when the method returns a class type variable, read from the type of the
   * expression ({@code names::get}, {@code String.class::cast}); null when that type leaves the variable open.
   */
  @Nullable
  public Type boundReferenceResult(JMethodSymbol method, Type receiver) {
    if (method.isStatic() || method.owner().type() == null || sema.inference().declaresTypeVariables(method, false)
      || receiver.typeArguments().stream().anyMatch(argument -> argument instanceof JType type && type.isWildcard())) {
      return null;
    }
    return resultOn(method, receiver);
  }

  /** The result of {@code method} invoked on {@code receiver}, seen as the type declaring the method. */
  @Nullable
  private Type resultOn(JMethodSymbol method, Type receiver) {
    Type declaring = receiver.isUnknown() ? null : sema.substitution().asSuperType(receiver, method.owner().type().erasure().fullyQualifiedName(), new HashSet<>());
    if (declaring == null || !declaring.isParameterized()) {
      return null;
    }
    Type result = sema.inference().invocationReturn(method, declaring, List.of());
    return result.isUnknown() || result.isTypeVar() ? null : result;
  }

  /**
   * The parameter types of {@code method} when the type its call is passed as fixes the type variables of the
   * method, or null when they stay open.
   */
  @Nullable
  public List<Type> targetedParameters(JMethodSymbol method, Type target) {
    JsonObject member = sema.substitution().lookupGenericMember(method);
    JsonObject declared = sema.substitution().declaredReturn(method);
    if (member == null || declared == null || !(member.get("typeVars") instanceof JsonArray names) || names.isEmpty()) {
      return null;
    }
    Set<String> own = new HashSet<>();
    names.forEach(name -> own.add(name.getAsString()));
    Map<String, Type> bound = new HashMap<>();
    bindReturnToTarget(declared, target, own, bound);
    List<JsonObject> parameters = sema.substitution().declaredParameters(method);
    if (bound.isEmpty() || parameters.isEmpty()) {
      return null;
    }
    List<Type> result = new ArrayList<>();
    for (JsonObject parameter : parameters) {
      JType type = sema.factTypes().typeFromFact(parameter, bound);
      result.add(type.isUnknown() || Substitution.mentionsTypeVariable(type) ? Type.UNKNOWN : type);
    }
    return result;
  }

  /**
   * Binds the type variables a declared return type names from the type the call is passed as. The target may be a
   * supertype of the declared type: its arguments are read through the supertype of the declared type it names.
   */
  public void bindReturnToTarget(JsonObject declared, Type target, Set<String> variables, Map<String, Type> bound) {
    bindFromType(declared, target, variables, bound);
    if (!bound.isEmpty() || !(target instanceof JType expected) || !expected.isParameterized() || declared.get("args") == null) {
      return;
    }
    JType written = sema.factTypes().typeFromFact(declared);
    Type aligned = written.isParameterized() ? sema.substitution().asSuperType(written, expected.erasure().fullyQualifiedName(), new HashSet<>()) : null;
    if (aligned == null || !aligned.isParameterized() || aligned.typeArguments().size() != expected.args.size()) {
      return;
    }
    for (int i = 0; i < expected.args.size(); i++) {
      Type argument = aligned.typeArguments().get(i);
      JType given = expected.args.get(i);
      if (argument.isTypeVar() && variables.contains(argument.name()) && !given.isWildcard() && !given.isUnknown()) {
        bound.putIfAbsent(argument.name(), given);
      }
    }
  }

  /**
   * Binds the type variables of {@code variables} that the declared type {@code declared} names to the types
   * {@code actual} gives them at the same position. Open type variables and unbounded wildcards bind nothing.
   */
  public void bindFromType(JsonObject declared, Type actual, Set<String> variables, Map<String, Type> bound) {
    Type known = groundOf(actual);
    if (known.isUnknown() || known.isNullType() || known.isTypeVar() || (actual != known && known.is("java.lang.Object"))) {
      return;
    }
    String kind = text(declared, "kind");
    if ("typevar".equals(kind)) {
      bindVariable(text(declared, "id"), known, variables, bound);
    } else if (JSema.WILDCARD.equals(kind)) {
      JsonObject limit = wildcardLimit(declared);
      if (limit != null) {
        bindFromType(limit, known, variables, bound);
      }
    } else if (JSema.ARRAY.equals(kind) && declared.get("elem") instanceof JsonObject element && known instanceof Type.ArrayType array) {
      bindFromType(element, array.elementType(), variables, bound);
    } else if (declared.get("args") instanceof JsonArray arguments && !arguments.isEmpty() && text(declared, "id") != null) {
      bindArguments(text(declared, "id"), arguments, known, variables, bound);
    }
  }

  private static void bindVariable(@Nullable String id, Type known, Set<String> variables, Map<String, Type> bound) {
    if (variables.contains(id)) {
      bound.putIfAbsent(id, known.isPrimitive() ? known.primitiveWrapperType() : known);
    }
  }

  private Type groundOf(Type actual) {
    Type known = actual;
    while (known instanceof JType wildcard && wildcard.isWildcard()) {
      JType ground = wildcard.groundType();
      known = ground == wildcard.element && !ground.is("java.lang.Object") ? JType.capture(sema, ground) : ground;
    }
    return known;
  }

  @Nullable
  private static JsonObject wildcardLimit(JsonObject declared) {
    if (declared.get("super") instanceof JsonObject lower) {
      return lower;
    }
    return declared.get("extends") instanceof JsonObject upper ? upper : null;
  }

  private void bindArguments(String id, JsonArray arguments, Type known, Set<String> variables, Map<String, Type> bound) {
    Type aligned = sema.substitution().asSuperType(known, erase(id), new HashSet<>());
    if (aligned == null || !aligned.isParameterized() || aligned.typeArguments().size() != arguments.size()) {
      return;
    }
    for (int i = 0; i < arguments.size(); i++) {
      if (arguments.get(i) instanceof JsonObject argument) {
        bindFromType(argument, aligned.typeArguments().get(i), variables, bound);
      }
    }
  }
}

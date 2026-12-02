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
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import org.sonar.plugins.java.api.semantic.Type;

import static org.sonar.java.semsitter.SemaFacts.strings;
import static org.sonar.java.semsitter.SemaFacts.text;

/** Type variable substitution: members seen from a parameterized type and supertypes. */
final class Substitution {

  private static final String TYPE_VARS = "typeVars";
  private static final String PARAM_VARS = "paramVars";

  private final JSema sema;

  Substitution(JSema sema) {
    this.sema = sema;
  }

  /** {@code declared}, written in terms of the type variables of {@code declaring}'s class, as it reads for that parameterization. */
  Type asMemberOf(Type declared, Type declaring) {
    if (!(declared instanceof JType type) || !(declaring instanceof JType owner) || !owner.isParameterized()) {
      return declared;
    }
    return type.substitute(typeArgumentsOf(owner));
  }

  /** Applies {@code from}'s type arguments to a supertype written with those type variables. */
  Type instantiateSupertype(Type from, Type supertype) {
    if (!from.isParameterized() || !(from instanceof JType fromType) || !(supertype instanceof JType superType)) {
      return supertype;
    }
    return superType.substitute(typeArgumentsOf(fromType));
  }

  private Map<String, Type> typeArgumentsOf(JType type) {
    JsonObject info = sema.typeInfos.get(sema.sourceName(type.erasure().fullyQualifiedName()));
    List<String> names = info == null ? List.of() : strings(info, TYPE_VARS);
    List<Type> arguments = type.typeArguments();
    Map<String, Type> substitution = new HashMap<>();
    for (int i = 0; i < names.size() && i < arguments.size(); i++) {
      substitution.put(names.get(i), arguments.get(i));
    }
    return substitution;
  }

  List<JsonObject> declaredParameters(JMethodSymbol method) {
    List<JsonObject> cached = method.declaredParameters();
    if (cached == null) {
      JsonObject member = lookupGenericMember(method);
      cached = member == null ? List.of() : FactTypes.objects(member, "paramTypes");
      method.declaredParameters(cached);
    }
    return cached;
  }

  /** The type {@code declaring} gives the class type variable that the parameter {@code index} of the library {@code method} is declared as. */
  @Nullable
  Type classVariableArgument(JMethodSymbol method, int index, Type declaring) {
    List<JsonObject> parameters = declaredParameters(method);
    if (index >= parameters.size() || !"typevar".equals(text(parameters.get(index), "kind")) || !declaring.isParameterized()) {
      return null;
    }
    JsonObject info = sema.typeInfos.get(sema.sourceName(declaring.erasure().fullyQualifiedName()));
    int position = info == null ? -1 : strings(info, TYPE_VARS).indexOf(text(parameters.get(index), "id"));
    return position < 0 || position >= declaring.typeArguments().size() ? null : declaring.typeArguments().get(position);
  }

  /** The loaded declaration of {@code method}, when its declaring type is known and carries a generic signature. */
  @Nullable
  JsonObject lookupGenericMember(JMethodSymbol method) {
    String ownerFqn = method.owner().type().erasure().fullyQualifiedName();
    if (!sema.declaresType(ownerFqn)) {
      return null;
    }
    JsonArray members = sema.typeInfos.get(sema.sourceName(ownerFqn)).getAsJsonArray(JSema.MEMBERS);
    if (members == null) {
      return null;
    }
    List<Type> parameters = method.parameterTypes();
    for (JsonElement element : members) {
      JsonObject member = element.getAsJsonObject();
      String descriptor = text(member, "desc");
      if (method.name().equals(text(member, "name")) && descriptor != null && member.has(PARAM_VARS) && member.get(PARAM_VARS).isJsonArray()
        && sameParameters(parameters, sema.factTypes().parameterTypesOf(descriptor))) {
        return member;
      }
    }
    return null;
  }

  /** Whether the parameters match the descriptor's erasures; a type variable, which the symbol cannot name, stands for what the descriptor erases it to. */
  private static boolean sameParameters(List<Type> parameters, List<Type> descriptor) {
    if (parameters.size() != descriptor.size()) {
      return false;
    }
    for (int i = 0; i < parameters.size(); i++) {
      Type parameter = parameters.get(i);
      String name = parameter.erasure().fullyQualifiedName();
      boolean variable = parameter.isUnknown() || parameter.isTypeVar() || name.contains(SemaFacts.SCOPE_SEPARATOR);
      if (!variable && !name.equals(descriptor.get(i).erasure().fullyQualifiedName())) {
        return false;
      }
    }
    return true;
  }
}

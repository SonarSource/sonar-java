import static java.lang.ScopedValue.where;


static final ScopedValue<String> SCOPED = ScopedValue.newInstance();
static final ScopedValue<String> SCOPED2 = ScopedValue.newInstance();

// Field storage - shouldn't be flagged as we can't track field usage reliably
ScopedValue.Carrier carrierField;
static ScopedValue.Carrier staticCarrierField;

// ===== CONTROL FLOW =====

void conditionalUsage(boolean condition) {
  var carrier = ScopedValue.where(SCOPED, "Conditional usage");
  if (condition) {
    carrier.run(() -> {
    });
  }
}

// ===== VARIABLE SCENARIOS =====

void variableReassignedBeforeUse() {
  var carrier = ScopedValue.where(SCOPED, "Initial instance");
  carrier = ScopedValue.where(SCOPED, "Second instance");
  carrier.run(() -> {
  });
}

void multipleVariablesSameCarrierUsed() {
  var carrier1 = ScopedValue.where(SCOPED, "Single instance");
  var carrier2 = carrier1; // Carrier2 points to same object
  carrier2.run(() -> {
  });
}

void multipleVariablesSameCarrierUsed2() {
  var carrier1 = ScopedValue.where(SCOPED, "Single instance");
  var carrier2 = carrier1; // Carrier2 points to same object
  carrier1.run(() -> {
  });
}

void multipleVariablesSameCarrierUnused() {
  var carrier1 = ScopedValue.where(SCOPED, "Single instance unused");
  var carrier2 = carrier1; // Carrier2 points to same object but is never used
}

void carrierStoredInField() {
  carrierField = ScopedValue.where(SCOPED, "Stored in instance field");
}

void carrierStoredInStaticField() {
  staticCarrierField = ScopedValue.where(SCOPED, "Stored in static field");
}

void escapingInFieldTwice() {
  carrierField = ScopedValue.where(SCOPED, "Instance 1");
  carrierField = ScopedValue.where(SCOPED, "Instance 2");
}

// ===== RETURN VARIATIONS =====

ScopedValue.Carrier ternaryReturn(boolean condition) {
  var carrier1 = ScopedValue.where(SCOPED, "Ternary return - true");
  var carrier2 = ScopedValue.where(SCOPED, "Ternary return - false");
  return condition ? carrier1 : carrier2;
}

// ===== NON-CONSUMING METHOD CALLS =====

void standardFunctinsOnCarrier() {
  var carrier = ScopedValue.where(SCOPED, "Standard functions");
  carrier.toString();
  carrier.hashCode();
  carrier.equals(null);
}

void getOnCarrier() {
  var carrier = ScopedValue.where(SCOPED, "Get function");
  carrier.get(SCOPED);
}

// ===== LAMBDA/CLOSURE =====

void carrierUsedInsideLambda() {
  var carrier = ScopedValue.where(SCOPED, "hello");
  Runnable r = () -> {
    carrier.run(() -> {
    });
  };
  r.run();
}

// ===== STATIC IMPORT =====

void staticImportWhere() {
  where(SCOPED, "Static import unused");
}

void staticImportWhereUsed() {
  where(SCOPED, "Static import used").run(() -> {
  });
}

void staticImportWhereVariable() {
  var carrier = where(SCOPED, "Static import unused variable");
}

void staticImportWhereVariableUsed() {
  var carrier = where(SCOPED, "Static import used variable ");
  carrier.run(() -> {
  });
}

// ===== CONSTRUCTOR ARGUMENT =====

void carrierAsConstructorArgument() {
  var carrier = ScopedValue.where(SCOPED, "Carrier in constructor argument");
  new CarrierHolder(carrier);
}

// ===== HELPER METHODS AND CLASSES =====


static class CarrierHolder {
  CarrierHolder(ScopedValue.Carrier carrier)
  {
  }

  CarrierHolder(ScopedValue.Carrier carrier, int i)
  {
    carrier.run(() -> {
    });
  }
}

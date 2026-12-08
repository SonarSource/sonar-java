static final ScopedValue myScopedValue = ScopedValue.newInstance();
static final ScopedValue myScopedValue2 = ScopedValue.newInstance();

void main() {
  ScopedValue.where(myScopedValue, "Simple chained with get").get(myScopedValue);
  ScopedValue.where(myScopedValue, "Simple chained with run").run(() -> {
  });
  ScopedValue.where(myScopedValue, "Chained two").where(myScopedValue2, "times with run").run(() -> {
  });
  ScopedValue.where(myScopedValue, "Simple carrier creation");
  var myUnusedCarrier = ScopedValue.where(myScopedValue, "Unused carrier in variable");
  var myUnused2LevelCarrier = ScopedValue.where(myScopedValue, "Unused carrrier in variable").where(myScopedValue2, "2 levels of where");
  var myUsedCarrier = ScopedValue.where(myScopedValue, "Used carrier in variable");
  var myUsed2LevelCarrier = ScopedValue.where(myScopedValue, "Used carrier in variable").where(myScopedValue2, "2 levels of where");
  myUsedCarrier.run(() -> {
  });
  myUsed2LevelCarrier.run(() -> {
  });
}

void escapedCarrierFunctionCall() {
  var carrier = ScopedValue.where(myScopedValue, "Escape a carrier with a function call");
  usedCarrierArgument(carrier);
}

void escapedCarrierFunctionCall2() {
  usedCarrierArgument(ScopedValue.where(myScopedValue, "Escape a carrier with a function call"));
}

void usedCarrierArgument(ScopedValue.Carrier carrier) {
  carrier.run(() -> {
  });
}

void unusedCarrierArgument(ScopedValue.Carrier carrier) {
}

ScopedValue.Carrier escapedCarrierReturn() {
  var carrier = ScopedValue.where(myScopedValue, "Escape a carrier with a return");
  return carrier;
}

ScopedValue.Carrier escapedCarrierReturn2() {
  return ScopedValue.where(myScopedValue, "Escape a carrier with a return");
}

void escapedCarrierArgument(ScopedValue.Carrier carrier) {
  usedCarrierArgument(carrier);
}

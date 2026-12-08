package checks;

import java.util.List;

public class NegatedTernaryConditionCheckSample {

  private boolean verbose;
  private boolean flag;
  private int count;
  private String state;
  private Object value;
  private List<String> items;

  String negatedBooleanVariable() {
    return !verbose ? "short" : "long";

    // fix@qf1 {{Invert the condition and swap the branches}}



  }

  String notEqualComparison() {
    return count != 0 ? "some" : "none";

    // fix@qf2 {{Invert the condition and swap the branches}}



  }

  String negatedMethodCall() {
    return !items.isEmpty() ? items.get(0) : "none";

    // fix@qf3 {{Invert the condition and swap the branches}}



  }

  String negatedEqualsCall() {
    return !"SHIPPED".equals(state) ? "Pending" : "Shipped";

  }

  String parenthesizedCondition() {
    return (!verbose) ? "short" : "long";

    // fix@qf4 {{Invert the condition and swap the branches}}



  }

  String negatedConjunction() {
    return !(verbose && flag) ? "short" : "long";

    // fix@qf5 {{Invert the condition and swap the branches}}



  }

  String inLocalVariable() {
    String label = !flag ? "off" : "on";

    return label;
  }

  String asArgument() {
    return String.valueOf(!flag ? "off" : "on");

  }

  String nestedTernaryInBranch() {
    return verbose ? (!flag ? "off" : "on") : "none";

  }

  String bothTernariesNegated() {
    return !verbose

      ? "short"
      : (count != 0 ? "some" : "none");

  }

  int assignmentMovedToFalseBranch(int x, int y) {
    return !flag ? x = 1 : y;

    // fix@qf6 {{Invert the condition and swap the branches}}



  }

  int compoundAssignmentMovedToFalseBranch(int x, int y) {
    return !flag ? x += 1 : y;

    // fix@qf7 {{Invert the condition and swap the branches}}



  }

  int parenthesizedAssignmentStaysAsIs(int x, int y) {
    return !flag ? (x = 1) : y;

    // fix@qf8 {{Invert the condition and swap the branches}}



  }

  int negationGluedToReturn() {
    return!flag ? 1 : 2;

    // fix@qf9 {{Invert the condition and swap the branches}}



  }

  int parenthesizedNegationGluedToReturn() {
    return!(verbose && flag) ? 1 : 2;

    // fix@qf10 {{Invert the condition and swap the branches}}



  }



  String positiveCondition() {
    return verbose ? "long" : "short";
  }

  String equalComparison() {
    return count == 0 ? "none" : "some";
  }

  String positiveMethodCall() {
    return items.isEmpty() ? "none" : items.get(0);
  }

  String nullCheckIsExempt() {
    return value != null ? value.toString() : "unknown";
  }

  String reversedNullCheckIsExempt() {
    return null != value ? value.toString() : "unknown";
  }

  String negatedNullEqualityIsExempt() {
    return !(value == null) ? value.toString() : "unknown";
  }

  // S1940 already reports a negation wrapped around a comparison, so this rule stays silent.
  String negatedRelationalIsCoveredByS1940() {
    return !(count > 0) ? "nonpositive" : "positive";
  }

  String negatedEqualityIsCoveredByS1940() {
    return !(count == 0) ? "some" : "none";
  }

  String negatedInequalityIsCoveredByS1940() {
    return !(count != 0) ? "none" : "some";
  }

  String parenthesizedNegatedComparisonIsCoveredByS1940() {
    return (!(count <= 0)) ? "positive" : "nonpositive";
  }

  String relationalComparison() {
    return count > 0 ? "some" : "none";
  }

  String conjunctionIsNotNegatedAtTopLevel() {
    return verbose && flag ? "both" : "other";
  }

  String nestedNotEqualIsNotNegatedAtTopLevel() {
    return value != null && count != 0 ? "both" : "other";
  }

  String negatedConditionInIfStatementIsOutOfScope() {
    if (!verbose) {
      return "short";
    } else {
      return "long";
    }
  }

  boolean negationOutsideTernary() {
    return !verbose;
  }

  boolean notEqualOutsideTernary() {
    return count != 0;
  }
}

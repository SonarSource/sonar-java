/** Declares a module that records work. */
module trailing.comment.sample { // Runs with the standard JDK
  requires java.logging; // Noncompliant {{Move this trailing comment on the previous empty line.}}
}

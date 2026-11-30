---
name: new-rule
description: Implement a new SonarJava analyzer rule from its RSPEC specification and verify its behavior with rule tests and CI ruling.
metadata:
  generated.by: tirion
---

# Implement a new SonarJava rule

1. **Generate rule inputs.** Confirm the rule key, title and RSPEC branch before starting. Follow `docs/systems/rule-metadata.md` to generate the descriptors and review profile membership. Do not invent metadata if the specification is unavailable.
2. **Write a reproducer.** Follow `docs/systems/rule-tests.md` for sample placement, semantic and nonsemantic cases, and issue locations. Add a minimal check with the rule key and confirm that the test fails because it expected a finding. Also include compliant lookalikes and cases where information is missing.
3. **Implement the check.** Follow `docs/systems/rule-api.md` to choose the visitor and match Java constructs. If the check needs cross-file evidence or a quick fix, read `docs/systems/project-level-rules.md` or `docs/systems/quickfix-tests.md` respectively. Run the targeted verifier test and compile changed sample sources.
4. **Validate on real projects.** When CI results are available, follow `docs/systems/ruling-tests.md` to review the generated baseline and evaluate precision. Add false positives as regression cases, refine the check, and review the next CI results rather than accepting unexpected findings.
5. **Deliver the rule.** Use the same Jira ticket for the RSPEC and implementation PRs. Use the actual RSPEC ticket key in the implementation PR title: `<Jira key> Implement rule SXXXX - <rule title>`. Do not create a second ticket. Rebase onto the base branch when needed; never merge branches. Apply reviewed CI ruling updates to the rule branch and keep them in one `Update ruling expectations` commit. Before delivery, use interactive rebase to keep one commit per step: metadata, failing reproducer, implementation and ruling expectations. Each commit message must be a short single line with no rule ID, no "java" and no Jira key. Confirm that CI passes, all review findings are addressed, and precision exceeds 90% when there are findings to classify.

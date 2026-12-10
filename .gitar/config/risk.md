# sonar-java risk policy

Assess the whole PR and use the highest applicable risk. Assess changed behavior, not diff size,
file extension, bot authorship, or dependency update type. Uncertain impact is at least Medium.
These instructions can raise the organization's assessment, but cannot lower it.

## Low

Use Low only when the change preserves existing behavior and interfaces. Examples include prose
corrections, formatting that preserves semantics, and additional tests that preserve existing
assertions and validation.

A prose-only correction in a sensitive subsystem can still be Low. Compiler or linter directives,
changed test expectations, and agent instructions are not automatically prose-only or Low risk.

## At least Medium

- Changes to rule detection, messages, issue locations, quick fixes, applicability, or defaults.
- RSPEC metadata or quality-profile changes that affect analysis behavior.
- Parser, compiler (ECJ/JDT), or analysis-plugin upgrades, including patch releases.
- Changes to Maven build configuration, dependency resolution, or plugin packaging behavior.
- Agent instructions that change how code is produced or reviewed. Instructions that affect
  approval, merge controls, or required validation are High.
- Changed test expectations or removed assertions when their effect on regression coverage is
  uncertain. Assess the underlying behavior change as well.

## High

- Changes to shared parsing, AST, semantic model, type inference, symbolic execution, or cache
  correctness when the feature is enabled by default. Changes confined to code reachable only
  through a feature flag that is disabled by default, and that leave the flag's default and the
  default-enabled paths unchanged, do not by themselves make the PR High; assess them under the
  other criteria in this policy.
- Changes to feature flag or gating mechanisms, including changing a flag's default value.
- Changes to sensor execution, classpath resolution, cancellation, or plugin lifecycle behavior.
- Changes to release, signing, secrets, or artifact-promotion behavior.
- Changes to approval or merge policy, required validation, or enforcement of those controls.

For changes that affect more than one analysis mode or consumer, include all affected paths in the
assessment. A clean review or green CI does not lower the change's impact.

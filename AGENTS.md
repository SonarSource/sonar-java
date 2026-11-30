# SonarJava agent guide

## Scope

SonarJava provides Java parsing, semantic analysis and rules for SonarQube Server, SonarQube Cloud and SonarQube for IDE. Use `pom.xml` for the Maven reactor.
The ECJ fork, symbolic execution engine, DBD and security rules live outside this repository. Public API changes can break those consumers and customer custom-rule plugins.
All agent instructions start here; there are no component-level `AGENTS.md` files. Read the topic guides below for component-specific constraints.

## Baseline reference

[Repository Baseline](docs/systems/external-context.md#repository-baseline), checked 2026-11-26; shared `awesome-ai` template unavailable, so this file follows the guideline's required sections directly.

## Commands

Read [Setup, build and test commands](docs/systems/build.md) before selecting a JDK or running Maven. From the root, run `mise install` and `mise run doctor` to check which tasks can run. Use mise to run Maven, not the system installation.

## Constraints

- This repository is public. All agent files and docs are public. Do not publish internal URLs, customer data, credentials or private repository content.
- Preserve public API compatibility and SonarQube for IDE support; read `docs/systems/public-api.md` before changing the API or plugin registration.
- Use the supported build and runtime JDKs in `docs/systems/build.md`; CI exercises them for different purposes.
- The project uses SSALv1 (`LICENSE.txt`); read `docs/systems/licenses.md` before changing dependencies. Regenerate the bundled dependency licenses in `sonar-java-plugin/src/main/resources/licenses` instead of editing them by hand.
- Do not edit generated rule metadata or the generated check list by hand. Read `docs/systems/rule-metadata.md` before registering rules or changing profiles.
- New rules are stateless and must not introduce shared abstract check bases; read the decisions in `docs/adrs/index.md` before adding rule logic or unit tests.
- Use the [new-rule skill](.agents/skills/new-rule/SKILL.md#rule-test-assertions) for verifier assertions and issue markers. Read [rule tests and sample placement](docs/systems/rule-tests.md) before adding or moving a fixture. For an existing legacy example, see `java-checks/src/test/files/checks/AbsOnNegative.java`.
- Do not hand-edit ruling sources or change the pinned `its/sources` submodule revision as part of a rule change. Let CI run ruling and generate baseline updates; read `docs/systems/ruling-tests.md` before reviewing SARIF changes.

## Escalation

`@SonarSource/code-quality-jvm-squad` owns the repository, as defined in [CODEOWNERS](.github/CODEOWNERS). Use the [SONARJAVA Jira project](https://jira.sonarsource.com/browse/SONARJAVA/) for issue context. If RSPEC, Repox, Orchestrator or the ruling submodule is required and unavailable, ask the owners and report which check is blocked. Do not guess metadata, change baselines to hide failures or substitute credentials.

## Verification before merge

Read [verification before merge](docs/systems/verification.md) before requesting review; it covers local checks, CI jobs and changes requiring extra review.

## Feature-flag applicability

Read [feature activation](docs/systems/feature-activation.md) before changing behavior that may need independent rollout or rollback.

## Release checks

Read [release checks](docs/systems/release-checks.md) before preparing a release or changing release automation.

## Documentation

- Start with [the documentation index](docs/index.md); read `docs/documentation-conventions.md` before editing docs.
- Read `docs/systems/rule-api.md` before choosing a visitor or changing a rule's lifecycle.
- Read `docs/systems/project-level-rules.md` before changing cross-file analysis or cache behavior.
- Read `docs/systems/quickfix-tests.md` before adding or changing a quick fix.
- Use `.agents/skills/new-rule/SKILL.md` when implementing a rule from its specification.
- Use `.agents/skills/migrate-test-samples/SKILL.md` when moving legacy fixtures into the Maven test-source modules.

## External context

Read [external context](docs/systems/external-context.md) before looking up rule specifications, upstream release procedures, shared operations or design proposals.

---

# Before you reply: Vortex analysis

Install the [SonarQube CLI](https://docs.sonarsource.com/sonarqube-cli/), run `sonar auth login --server https://next.sonarqube.com/sonarqube/`, and optionally configure user-level integration with `sonar integrate claude` or `sonar integrate codex`.

On a detached HEAD, add `--branch master` to the analysis command.

<!-- sonar:begin:sonarqube-agentic-analysis-protocol -->
# Vortex analysis protocol

These instructions were installed by `sonar integrate` at the user's request. Vortex analysis checks the final change set for issues before you reply.

At the end of a turn that changed file contents in the workspace (create, edit, patch, or format), run Vortex analysis before your final reply or handoff. Analyze all files changed in the turn in one command.

Pass each modified path with `--file`, relative to the directory you run the command from (for example, `src/foo.ts`). Use `--depth DEEP` even for one file so the analysis includes cross-file findings.

```bash
sonar analyze agentic --depth DEEP --file <path/to/file1> --file <path/to/file2>
```

If you cannot reliably list every modified path, analyze the git change set with DEEP depth:

```bash
sonar analyze agentic --depth DEEP
```

Per-edit hooks use faster STANDARD analysis. The end-of-turn check uses DEEP depth, including when only one file changed.

In a repository with several Sonar projects (a monorepo), the directory you run the command from decides what is analyzed. From the monorepo root, one command analyzes every changed file against the project that owns it. From inside one project, only that project is analyzed: a `--file` path outside the current directory is rejected, and changes in other projects are listed as not analyzed. Run the command from a directory that contains every file changed this turn, usually the monorepo root. Files owned by no project are skipped in the change-set report and rejected as `--file` paths; leave them out rather than retrying.

After the analysis:

1. If no project is configured, stop analysis attempts for this session. A routine skip needs no mention in the final reply unless the user asks about Vortex analysis. If the user asks for Vortex analysis or configures a project, run the analysis again and report any error.
2. If analysis finds issues on lines you changed this turn, fix them and re-run the same scope. Continue until no touched-line findings remain. Leave findings on untouched lines to their existing owners unless the user asks you to address them.
3. If analysis is skipped for another reason (for example, no SonarQube Cloud connection), state the reason once in your reply and continue without retrying this session.
4. Include any remaining Vortex findings verbatim in your reply.
<!-- sonar:end:sonarqube-agentic-analysis-protocol -->

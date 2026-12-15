# SonarJava agent guide

## Scope

SonarJava analyzes Java code for SonarQube Server, SonarQube Cloud and SonarQube for IDE. The rules are Java classes that use the SonarJava API. Their test samples are Java files with comment markers.

- `java-frontend/`: the parser, the syntax tree, the semantic model and the type inference.
- `java-checks/`, `java-checks-aws/`, `java-checks-common/`: the rules and their shared helpers.
- `java-checks-test-sources/`: the test samples of the rules.
- `java-checks-testkit/`: the `CheckVerifier` test API.
- `sonar-java-plugin/`: the SonarQube plugin.
- `its/`: the plugin integration tests and the ruling tests. The ruling sources are in the `its/sources` submodule.
- `docs/`: the custom rules guide and the custom rules example.

## Commands

Run `mise install` to install the JDKs, Maven and the Maven dependencies. Use `mise run doctor` to check the tools for all task groups. Use `mise run doctor:test:analyzer` to check just one group.

Run the smallest `mise` check that covers the files you changed. CI runs the same tasks. List them with `mise tasks`.

- Rules and analyzer modules: `mise run test:analyzer`. For one test class, run `mise exec -- mvn test -pl java-checks -Dtest=AbsOnNegativeCheckTest`.
- Rule test samples: `mise run test:analyzer:sanity` checks that no rule crashes on them.
- Licenses of the Maven dependencies: `mise run verify:licenses`.
- `docs/java-custom-rules-example/`: `mise run test:custom-rules`.
- `its/plugin/`: `mise run test:its:plugin`, after `mise run build:analyzer`.
- `its/ruling/`: do not run the ruling tests locally. CI runs `mise run test:ruling:without-sonarqube-project` and `mise run test:ruling:only-sonarqube-project`, and opens a PR with the new expected results when they fail.

Copy the [CI Maven settings](https://github.com/SonarSource/ci-github-actions/blob/master/config-maven/resources/settings.xml) to `~/.m2/settings.xml` and export your Repox token in `ARTIFACTORY_ACCESS_TOKEN` before `mise install`. The full Maven build needs a test dependency that is only in Repox, and the integration tests download SonarQube from Repox. The integration tests also need GitHub access to get the commercial SonarQube licenses: `mise install` signs in with `gh`, or you can export `GITHUB_TOKEN`.

## Constraints

- The repository is public, also the agent instructions and the documentation. Do not write internal URLs, credentials, customer names or roadmaps.
- Do not write comments in the code. Write documentation for complex functions.
- Use the KISS and DRY principles.
- Rules must not extend a new abstract class. Put shared code in utility classes.
- Test each rule with and without the semantic model.
- Do not edit generated rule metadata by hand. Use the [new-rule skill](.agents/skills/new-rule/SKILL.md) to generate it.

## Documentation

- [Documentation index](docs/index.md). Read the [documentation conventions](docs/documentation-conventions.md) before you edit `docs/`.
- [Rule development guide](docs/rule-development.md): module structure, rule API, test conventions and ruling tests.
- Agent skills: `.agents/skills/<name>/SKILL.md`, for example the [new-rule skill](.agents/skills/new-rule/SKILL.md). `.claude/skills` links to this directory. On Windows, turn on Developer Mode before `mise install`: `.claude/skills` is a symbolic link, and `mise install` repairs it when Git wrote it as a text file.
- [Custom rules guide](docs/CUSTOM_RULES_101.md)
- [Contributing guide](CONTRIBUTING.md) and [README](README.md)
- Ownership: [CODEOWNERS](.github/CODEOWNERS)
- Rule specifications: [RSPEC](https://github.com/SonarSource/rspec)

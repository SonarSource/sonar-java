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
package com.sonar.it.java.suite;

import com.sonar.orchestrator.build.SonarScanner;
import com.sonar.orchestrator.junit4.OrchestratorRule;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import org.junit.ClassRule;
import org.junit.Test;
import org.sonarqube.ws.Issues.Issue;

import static com.sonar.it.java.suite.JavaTestSuite.getMeasureAsInteger;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * SONARJAVA-160
 * <p>
 * The other tests on the classpath properties are in {@link com.sonar.it.java.scanner.JavaClasspathPropertiesTest}.
 * Those below need a scanner running on a different JVM than the one of the project, which the scanner integration tester cannot set up.
 */
public class JavaClasspathTest {

  private static final String PROJECT_KEY_AAR = "org.example:using-aar-dep";

  @ClassRule
  public static final OrchestratorRule ORCHESTRATOR = JavaTestSuite.ORCHESTRATOR;

  @org.junit.Ignore("new semantic analysis does not use aar files")
  @Test
  public void should_use_aar_library() {
    SonarScanner scanner = aarProjectSonarScanner();
    String aarPath = new File(new File(TestUtils.projectDir("using-aar-dep"), "lib"), "cache-1.3.0.aar").getAbsolutePath();
    scanner.setProperty("sonar.java.libraries", aarPath);

    TestUtils.provisionProject(ORCHESTRATOR, PROJECT_KEY_AAR, "should_use_aar_library", "java", "using-aar-dep");
    ORCHESTRATOR.executeBuild(scanner);
    assertThat(getMeasureAsInteger(PROJECT_KEY_AAR, "violations")).isEqualTo(1);
  }

  @Test
  public void analyze_java8_project_using_a_modular_runtime_placing_jar_in_libraries() {
    testJdk8ProjectWithModularJdk(false);
  }

  @Test
  public void analyze_java8_project_using_a_modular_runtime_and_dedicated_jdkHome_property() {
    testJdk8ProjectWithModularJdk(true);
  }

  private static void testJdk8ProjectWithModularJdk(boolean useJdkHomeProperty) {
    String projectKey = "use-jdk8-only-api-" + (useJdkHomeProperty ? "with" : "without") + "-jdkHome-property";

    SonarScanner scanner = TestUtils.createSonarScanner()
      .setProjectDir(TestUtils.projectDir("use-jdk8-only-api"))
      .setProperty("sonar.projectKey", projectKey)
      .setProperty("sonar.projectName", projectKey)
      .setProperty("sonar.projectVersion", "1.0-SNAPSHOT")
      .setProperty("sonar.sources", "src/main/java")
      .setProperty("sonar.java.binaries", "fakeoutput")
      .setProperty("sonar.java.source", "8");

    setupEnvironment(scanner, useJdkHomeProperty, true);

    TestUtils.provisionProject(ORCHESTRATOR, projectKey, projectKey, "java", "depends-on-jdk-types");
    ORCHESTRATOR.executeBuild(scanner);

    String componentKey = projectKey + ":src/main/java/foo/Main.java";
    String ruleKey = "java:S4551";
    String issueMessage = "Use \"==\" to perform this enum comparison instead of using \"equals\"";

    List<Issue> issues = TestUtils.issuesForComponent(ORCHESTRATOR, projectKey);
    assertThat(issues).extracting(Issue::getComponent, Issue::getRule, Issue::getMessage, Issue::getLine)
      .containsOnly(
        tuple(componentKey, ruleKey, issueMessage, 11),
        tuple(componentKey, ruleKey, issueMessage, 16),
        tuple(componentKey, ruleKey, issueMessage, 21));
  }

  private static void setupEnvironment(SonarScanner scanner, boolean useJdkHomeProperty, boolean modularRuntime) {
    Path modularJvmHome = Paths.get(System.getProperty("java.home"));
    Path jrtFsPath = modularJvmHome.resolve("lib/jrt-fs.jar");
    assertThat(jrtFsPath).exists();

    Path jre8Home = getJdk8();
    Path rtJar = jre8Home.resolve("lib/rt.jar");
    assertThat(rtJar).exists();

    Path runtimeJDK;
    Path projectJDK;
    Path libraryJar;

    if (modularRuntime) {
      runtimeJDK = modularJvmHome;
      projectJDK = jre8Home;
      libraryJar = rtJar;
    } else {
      runtimeJDK = jre8Home;
      projectJDK = modularJvmHome;
      libraryJar = jrtFsPath;
    }

    scanner.setEnvironmentVariable("JAVA_HOME", runtimeJDK.toAbsolutePath().toString());
    if (useJdkHomeProperty) {
      scanner.setProperty("sonar.java.jdkHome", projectJDK.toAbsolutePath().toString());
    } else {
      scanner.setProperty("sonar.java.libraries", libraryJar.toAbsolutePath().toString());
    }
  }

  private static Path getJdk8() {
    Path jre8Home = Paths.get("target/jre/jdk8u265-b01-jre");
    if (System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("mac")) {
      return jre8Home.resolve("Contents/Home");
    }
    return jre8Home;
  }

  private static SonarScanner aarProjectSonarScanner() {
    return TestUtils.createSonarScanner()
      .setProjectDir(TestUtils.projectDir("using-aar-dep"))
      .setProperty("sonar.projectKey", PROJECT_KEY_AAR)
      .setProperty("sonar.projectName", "using-aar-dep")
      .setProperty("sonar.projectVersion", "1.0-SNAPSHOT")
      .setProperty("sonar.sources", "src/main/java");
  }

}

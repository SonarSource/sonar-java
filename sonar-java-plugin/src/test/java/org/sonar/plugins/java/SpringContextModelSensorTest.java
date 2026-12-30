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
package org.sonar.plugins.java;

import com.sonarsource.scanner.engine.sensor.test.fixtures.SensorContextTester;
import com.sonarsource.scanner.engine.sensor.test.fixtures.TestInputFileBuilder;
import com.sonarsource.scanner.engine.sensor.test.fixtures.TestSonarRuntime;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.event.Level;
import org.sonar.api.batch.bootstrap.ProjectDefinition;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.api.batch.rule.ActiveRules;
import org.sonar.api.batch.sensor.issue.Issue;
import org.sonar.api.issue.NoSonarFilter;
import org.sonar.api.rule.RuleKey;
import org.sonar.api.testfixtures.log.LogTesterJUnit5;
import org.sonar.java.SonarComponents;
import org.sonar.java.model.springcontext.BeanDefinitionHolder;
import org.sonar.java.model.springcontext.BeanDefinitionKind;
import org.sonar.java.model.springcontext.InjectionPoint;
import org.sonar.java.model.springcontext.ProfileExpression;
import org.sonar.java.model.springcontext.SpringContextGatheringModel;
import org.sonar.java.model.springcontext.SpringContextModel;
import org.sonar.java.reporting.AnalyzerMessage.TextSpan;
import org.sonar.java.telemetry.DefaultTelemetry;
import org.sonar.java.telemetry.NoOpTelemetry;
import org.sonar.java.telemetry.Telemetry;
import org.sonar.plugins.java.api.JavaResourceLocator;
import org.sonar.scanner.plugin.api.impl.config.MapSettings;
import org.sonar.scanner.plugin.api.impl.rule.ActiveRulesBuilder;
import org.sonar.scanner.plugin.api.impl.rule.NewActiveRule;
import org.sonar.scanner.plugin.api.impl.sensor.DefaultSensorDescriptor;

import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Disabled("DO NOT MERGE: the default test runtime makes the sensor use the bundled SemSitter server, which exists for Linux only")
class SpringContextModelSensorTest {

  private static final String MODULE_KEY = "module";
  private static final String MODEL_PATH = "state/context.json";
  private static final String DEFAULT_MODEL_PATH = ".sonar/spring-context-model.json";
  private static final RuleKey S4605_RULE_KEY = RuleKey.of("java", "S4605");
  private static final RuleKey S9352_RULE_KEY = RuleKey.of("java", "S9352");
  private static final String FIXTURE_DIRECTORY = "/org/sonar/plugins/java/springcontext/";

  @TempDir
  Path tempDir;

  @RegisterExtension
  public LogTesterJUnit5 logTester = new LogTesterJUnit5();

  @ParameterizedTest
  @ValueSource(strings = {"", "state/context.json"})
  void skips_finalization_without_spring_dependencies(String configuredPath) throws IOException {
    SensorContextTester context = javaSensorContext(tempDir, configuredPath);
    context.setActiveRules(activeRulesWith(S4605_RULE_KEY));
    Path modelPath = tempDir.resolve(configuredPath.isEmpty() ? DEFAULT_MODEL_PATH : configuredPath);
    var gatheringModel = new SpringContextGatheringModel();
    registerBean(gatheringModel, "example.Service", "service", fakeInputFile(context, "Service.java"));
    var telemetry = new DefaultTelemetry();
    var sensor = new SpringContextModelSensor(telemetry, gatheringModel);

    sensor.execute(context);

    assertThat(modelPath).doesNotExist();
    assertThat(context.allIssues()).isEmpty();
    assertThat(telemetry.toMap()).isEmpty();
    Files.createDirectories(modelPath.getParent());
    Files.writeString(modelPath, "previous model");

    sensor.execute(context);

    assertThat(Files.readString(modelPath)).isEqualTo("previous model");
    assertThat(logTester.logs(Level.DEBUG)).noneMatch(message -> message.contains("Saving Spring Context model"));
  }

  @Test
  void skips_finalization_in_sonarlint() {
    SensorContextTester context = javaSensorContext(tempDir);
    context.setRuntime(TestSonarRuntime.forSonarLint(org.sonar.api.utils.Version.create(6, 7)));
    context.setActiveRules(activeRulesWith(S4605_RULE_KEY));
    var gatheringModel = new SpringContextGatheringModel();
    gatheringModel.enable();
    registerBean(gatheringModel, "example.Service", "service", fakeInputFile(context, "Service.java"));
    var telemetry = new DefaultTelemetry();

    new SpringContextModelSensor(telemetry, gatheringModel).execute(context);

    assertThat(tempDir.resolve(DEFAULT_MODEL_PATH)).doesNotExist();
    assertThat(context.allIssues()).isEmpty();
    assertThat(telemetry.toMap()).isEmpty();
  }

  @Test
  void finalizes_an_empty_context_when_spring_dependencies_were_detected() {
    SensorContextTester context = javaSensorContext(tempDir);
    var gatheringModel = new SpringContextGatheringModel();
    gatheringModel.enable();
    var telemetry = new DefaultTelemetry();

    new SpringContextModelSensor(telemetry, gatheringModel).execute(context);

    assertThat(tempDir.resolve(DEFAULT_MODEL_PATH)).exists();
    assertThat(telemetry.toMap()).containsEntry("java.spring.bean_count", "0");
  }

  @Test
  void test_toString() {
    DefaultSensorDescriptor descriptor = new DefaultSensorDescriptor();
    SpringContextModelSensor sensor = enabledSensor(new SpringContextGatheringModel(), new NoOpTelemetry());
    sensor.describe(descriptor);
    assertThat(descriptor.name()).isEqualTo("Java SpringContextModelSensor");
    assertThat(descriptor.languages()).containsExactly("java", "jsp");
  }

  @Test
  void reports_an_issue_for_an_ambiguous_dependency() {
    SensorContextTester context = SensorContextTester.create(tempDir);
    context.setActiveRules(activeRulesWith(S9352_RULE_KEY));
    var gatheringModel = new SpringContextGatheringModel();
    InputFile inputFile = fakeInputFile(context, "UnresolvedConsumer.java");
    String type = "org.springframework.context.ApplicationContextAware";

    registerBean(gatheringModel, type, "componentOne", inputFile);
    registerBean(gatheringModel, type, "componentTwo", inputFile);
    registerDependency(gatheringModel, type, "contextAware", inputFile);

    var telemetry = new DefaultTelemetry();
    enabledSensor(gatheringModel, telemetry).execute(context);

    assertThat(context.allIssues()).hasSize(1);
    Issue issue = context.allIssues().iterator().next();
    assertThat(issue.ruleKey()).isEqualTo(S9352_RULE_KEY);
    assertThat(issue.primaryLocation().message())
      .isEqualTo("Multiple beans match this dependency"
        + " (componentOne, componentTwo); disambiguate it with \"@Qualifier\" or mark one bean as \"@Primary\".");
    assertThat(issue.primaryLocation().textRange().start().line()).isEqualTo(13);
    assertThat(telemetry.toMap().get("java.spring.context_checks_time_ms")).matches("\\d+");
  }

  @Test
  void reports_an_issue_for_an_uncovered_spring_bean() {
    SensorContextTester context = SensorContextTester.create(tempDir);
    context.setActiveRules(activeRulesWith(S4605_RULE_KEY));
    var gatheringModel = new SpringContextGatheringModel();
    InputFile inputFile = fakeInputFile(context, "MyComponent.java");

    registerBean(gatheringModel, "example.MyComponent", "myComponent", inputFile);

    enabledSensor(gatheringModel, new NoOpTelemetry()).execute(context);

    assertThat(context.allIssues()).hasSize(1);
    Issue issue = context.allIssues().iterator().next();
    assertThat(issue.ruleKey()).isEqualTo(S4605_RULE_KEY);
    assertThat(issue.primaryLocation().message())
      .isEqualTo("'MyComponent' is not reachable by @ComponentScan or @SpringBootApplication. "
        + "Either move it to a package configured in @ComponentScan or update your @ComponentScan configuration.");
    assertThat(issue.primaryLocation().textRange().start().line()).isEqualTo(5);
  }

  @Test
  void does_not_report_issues_when_rule_is_not_active() {
    SensorContextTester context = SensorContextTester.create(tempDir);
    // No active rules registered: S9352 is not in the quality profile.
    var gatheringModel = new SpringContextGatheringModel();
    InputFile inputFile = fakeInputFile(context, "UnresolvedConsumer.java");
    String type = "org.springframework.context.ApplicationContextAware";

    registerBean(gatheringModel, type, "componentOne", inputFile);
    registerBean(gatheringModel, type, "componentTwo", inputFile);
    registerDependency(gatheringModel, type, "contextAware", inputFile);

    var telemetry = new DefaultTelemetry();
    enabledSensor(gatheringModel, telemetry).execute(context);

    assertThat(context.allIssues()).isEmpty();
    assertThat(telemetry.toMap().get("java.spring.context_checks_time_ms")).matches("\\d+");
  }

  @Test
  void restored_beans_affect_analyzed_files_in_SQAA_without_reporting_on_restored_files() throws IOException {
    SensorContextTester context = SensorContextTester.create(tempDir);
    context.setActiveRules(activeRulesWith(S9352_RULE_KEY));
    MapSettings settings = new MapSettings();
    settings.setProperty(JavaSensor.SPRING_CONTEXT_MODEL_PATH_PROPERTY, MODEL_PATH);
    context.setSettings(settings);
    InputFile analyzedFile = fakeInputFile(context, "Consumer.java");
    String type = "example.Service";
    var gatheringModel = restoredModel("ambiguous-restored-beans.json");
    var dependency = Map.of(type, Set.of(new InjectionPoint.InputFileData("contextAware", new TextSpan(13, 13, 13, 25), false)));
    gatheringModel.collectBeans(MODULE_KEY, analyzedFile.key(), analyzedFile, List.of(gatheredBean("consumer", "example.Consumer", dependency)));

    enabledSensor(gatheringModel, new NoOpTelemetry()).execute(context);

    assertThat(context.allIssues()).hasSize(1);
    assertThat(context.allIssues().iterator().next().primaryLocation().inputComponent()).isEqualTo(analyzedFile);
    var savedModel = SpringContextModelPersistence.load(tempDir.resolve(MODEL_PATH));
    assertThat(savedModel.filesData().get(MODULE_KEY)).hasSize(4);
  }

  @Test
  void reports_issues_on_analyzed_but_skipped_files_in_incremental_analysis() throws IOException {
    SensorContextTester context = SensorContextTester.create(tempDir);
    context.setActiveRules(activeRulesWith(S9352_RULE_KEY));
    MapSettings settings = new MapSettings();
    settings.setProperty(SonarComponents.SONAR_CAN_SKIP_UNCHANGED_FILES_KEY, true);
    context.setSettings(settings);
    InputFile skippedFile = fakeInputFile(context, "SkippedConsumer.java");
    var gatheringModel = restoredModel("ambiguous-restored-beans.json");
    gatheringModel.collectPackages(MODULE_KEY, "restored-consumer", skippedFile, Set.of());

    enabledSensor(gatheringModel, new NoOpTelemetry()).execute(context);

    assertThat(context.allIssues()).hasSize(1);
    Issue issue = context.allIssues().iterator().next();
    assertThat(issue.ruleKey()).isEqualTo(S9352_RULE_KEY);
    assertThat(issue.primaryLocation().inputComponent()).isEqualTo(skippedFile);
  }

  @Test
  void reports_issues_when_saving_fails() throws IOException {
    SensorContextTester context = configuredContext();
    context.setSettings(new MapSettings().setProperty(JavaSensor.SPRING_CONTEXT_MODEL_PATH_PROPERTY, "blocked/context.json"));
    context.setActiveRules(activeRulesWith(S9352_RULE_KEY));
    Files.writeString(tempDir.resolve("blocked"), "file");
    var gatheringModel = new SpringContextGatheringModel();
    InputFile inputFile = fakeInputFile(context, "UnresolvedConsumer.java");
    String type = "org.springframework.context.ApplicationContextAware";
    registerBean(gatheringModel, type, "componentOne", inputFile);
    registerBean(gatheringModel, type, "componentTwo", inputFile);
    registerDependency(gatheringModel, type, "contextAware", inputFile);

    enabledSensor(gatheringModel, new NoOpTelemetry()).execute(context);

    assertThat(context.allIssues()).hasSize(1);
    assertThat(logTester.logs(Level.WARN)).anyMatch(message -> message.contains("Unable to save Spring context model to "));
  }

  private static ActiveRules activeRulesWith(RuleKey ruleKey) {
    return new ActiveRulesBuilder()
      .addRule(new NewActiveRule.Builder().setRuleKey(ruleKey).build())
      .build();
  }

  @Test
  void records_metrics_for_the_built_model() {
    SensorContextTester context = SensorContextTester.create(tempDir);
    InputFile inputFile = fakeInputFile(context, "Consumer.java");
    var gatheringModel = new SpringContextGatheringModel();
    String type = "example.Service";
    registerBean(gatheringModel, type, "componentOne", inputFile);
    registerBean(gatheringModel, type, "componentTwo", inputFile);
    registerDependency(gatheringModel, type, "contextAware", inputFile);
    gatheringModel.collectPackages(MODULE_KEY, "componentOne", inputFile, Set.of("example"));

    var telemetry = new DefaultTelemetry();
    enabledSensor(gatheringModel, telemetry).execute(context);

    assertThat(telemetry.toMap())
      .containsEntry("java.spring.bean_count", "3")
      .containsEntry("java.spring.bean_name_count", "3")
      .containsEntry("java.spring.injection_point_count", "1")
      .containsEntry("java.spring.component_scan_package_count", "1");
    assertThat(Long.parseLong(telemetry.toMap().get("java.spring.context_model_size_bytes"))).isPositive();
    assertThat(telemetry.toMap().get("java.spring.context_model_gathering_time_ms")).matches("\\d+");
    assertThat(telemetry.toMap().get("java.spring.context_checks_time_ms")).matches("\\d+");
  }

  @Test
  void restores_updates_and_saves_one_model_across_module_contexts() throws IOException {
    Path moduleA = Files.createDirectory(tempDir.resolve("module-a"));
    Path moduleB = Files.createDirectory(tempDir.resolve("module-b"));
    Path modelPath = tempDir.resolve(MODEL_PATH);
    copyModelFixture("two-modules.json", modelPath);

    InputFile analyzedFile = new TestInputFileBuilder("module-a", "src/A.java").setContents("class A {}").build();
    String analyzedFileKey = analyzedFile.key();
    String untouchedFileKey = "module-b:src/B.java";
    var gatheringModel = new SpringContextGatheringModel();
    JavaSensor sensor = javaSensor(gatheringModel);
    sensor.execute(javaSensorContext(moduleA, MODEL_PATH));
    assertThat(gatheringModel.isEnabled()).isTrue();
    assertThat(gatheringModel.filesData()).containsOnlyKeys("module-a", "module-b");

    var updatedBean = bean("updated");
    gatheringModel.collectBeans("module-a", analyzedFileKey, analyzedFile, List.of(updatedBean));
    gatheringModel.collectPackages("module-a", analyzedFileKey, analyzedFile, Set.of("updated.package"));

    Files.writeString(modelPath, "{");
    sensor.execute(javaSensorContext(moduleB, MODEL_PATH));
    assertThat(SpringContextModelPersistence.modelPath(javaSensorContext(moduleB, MODEL_PATH), tempDir.toFile())).isEqualTo(modelPath);
    assertThat(gatheringModel.filesData().get("module-a").get(analyzedFileKey).inputFile()).isSameAs(analyzedFile);
    SpringContextModel projectModel = SpringContextModel.of(gatheringModel);
    assertThat(projectModel.getBeanDefinitionRegistry().getByName("previous")).isEmpty();
    assertThat(projectModel.getBeanDefinitionRegistry().getByName("updated")).hasSize(1);
    assertThat(projectModel.getBeanDefinitionRegistry().getByName("untouched")).hasSize(1);
    assertThat(projectModel.getProjectPackageScan().getPackagesForModule("module-b")).containsExactly("untouched.package");

    enabledSensor(gatheringModel, new NoOpTelemetry()).execute(javaSensorContext(tempDir, MODEL_PATH));

    SpringContextGatheringModel saved = SpringContextModelPersistence.load(modelPath);
    assertThat(saved.filesData()).containsOnlyKeys("module-a", "module-b");
    assertThat(saved.filesData().get("module-a").get(analyzedFileKey).beans()).containsExactly(updatedBean);
    assertThat(saved.filesData().get("module-a").get(analyzedFileKey).packages()).containsExactly("updated.package");
    assertThat(saved.filesData().get("module-b").get(untouchedFileKey).beans())
      .extracting(BeanDefinitionHolder.InputFileData::beanName).containsExactly("untouched");
    assertThat(saved.filesData().get("module-b").get(untouchedFileKey).packages()).containsExactly("untouched.package");
  }

  @Test
  void ignores_the_default_model_and_saves_current_data_when_the_spring_context_model_property_is_unset() throws IOException {
    Path defaultPath = tempDir.resolve(DEFAULT_MODEL_PATH);

    for (boolean incremental : List.of(false, true)) {
      copyModelFixture("default-path.json", defaultPath);
      SensorContextTester analysisContext = javaSensorContext(tempDir);
      analysisContext.setSettings(new MapSettings().setProperty(SonarComponents.SONAR_CAN_SKIP_UNCHANGED_FILES_KEY, incremental));
      var gatheringModel = new SpringContextGatheringModel();

      javaSensor(gatheringModel).execute(analysisContext);

      assertThat(gatheringModel.isRestored()).isFalse();
      assertThat(gatheringModel.filesData()).isEmpty();
      registerBean(gatheringModel, "example.Service", "currentService", fakeInputFile(analysisContext, "Service.java"));

      enabledSensor(gatheringModel, new NoOpTelemetry()).execute(analysisContext);

      var savedModel = SpringContextModelPersistence.load(defaultPath);
      assertThat(savedModel.filesData()).containsOnlyKeys(MODULE_KEY);
      assertThat(savedModel.filesData().get(MODULE_KEY)).containsOnlyKeys("currentService");
    }
  }

  @Test
  void restores_from_the_default_path_when_the_spring_context_model_property_is_blank() throws IOException {
    copyModelFixture("default-path.json", tempDir.resolve(DEFAULT_MODEL_PATH));
    var gatheringModel = new SpringContextGatheringModel();

    javaSensor(gatheringModel).execute(javaSensorContext(tempDir, " "));

    assertThat(gatheringModel.isRestored()).isTrue();
    assertThat(gatheringModel.filesData().get("previous-module")).containsKey("previous-file");
  }

  @Test
  void saves_to_the_default_path_when_the_spring_context_model_property_is_unset_or_blank() {
    Path defaultPath = tempDir.resolve(DEFAULT_MODEL_PATH);
    List<SensorContextTester> contexts = List.of(javaSensorContext(tempDir), javaSensorContext(tempDir, " "));

    for (int i = 0; i < contexts.size(); i++) {
      SensorContextTester analysisContext = contexts.get(i);
      String beanName = "component" + i;
      var gatheringModel = new SpringContextGatheringModel();
      registerBean(gatheringModel, "example.Service", beanName, fakeInputFile(analysisContext, "Component.java"));

      enabledSensor(gatheringModel, new NoOpTelemetry()).execute(analysisContext);

      assertThat(defaultPath).exists();
      assertThat(SpringContextModelPersistence.load(defaultPath).filesData().get(MODULE_KEY)).containsOnlyKeys(beanName);
    }
  }

  @Test
  void resolves_the_configured_path_from_the_root_project() throws IOException {
    Path module = Files.createDirectory(tempDir.resolve("module-a"));
    SensorContextTester moduleContext = javaSensorContext(module, MODEL_PATH);
    ProjectDefinition rootProject = ProjectDefinition.create();
    rootProject.setBaseDir(tempDir.toFile());
    ProjectDefinition moduleProject = ProjectDefinition.create();
    moduleProject.setBaseDir(module.toFile());
    rootProject.addSubProject(moduleProject);
    SonarComponents components = new SonarComponents(null, moduleContext.fileSystem(), null, null, null, null, moduleProject);

    assertThat(components.projectLevelBaseDir()).isEqualTo(tempDir.toFile());
    assertThat(SpringContextModelPersistence.modelPath(moduleContext, components.projectLevelBaseDir()))
      .isEqualTo(tempDir.resolve(MODEL_PATH));
    moduleContext.setSettings(new MapSettings());
    assertThat(SpringContextModelPersistence.modelPath(moduleContext, components.projectLevelBaseDir()))
      .isEqualTo(tempDir.resolve(DEFAULT_MODEL_PATH));
  }

  @Test
  void preserves_an_absolute_configured_path() {
    Path absolutePath = tempDir.resolve(MODEL_PATH);

    assertThat(SpringContextModelPersistence.modelPath(javaSensorContext(tempDir, absolutePath.toString()), tempDir.toFile()))
      .isEqualTo(absolutePath);
  }

  @Test
  void starts_with_an_empty_model_for_invalid_json_without_overwriting_it() throws IOException {
    Path modelPath = tempDir.resolve(MODEL_PATH);
    Files.createDirectories(modelPath.getParent());
    Files.writeString(modelPath, "{");

    assertThat(SpringContextModelPersistence.load(modelPath).filesData()).isEmpty();
    assertThat(logTester.logs(Level.WARN))
      .contains("Unable to load Spring context model from " + modelPath + ", starting from an empty model");
    assertThat(Files.readString(modelPath)).isEqualTo("{");
  }

  @Test
  void saves_a_new_model_in_a_new_directory() {
    Path modelPath = tempDir.resolve(MODEL_PATH);

    SpringContextModelPersistence.save(modelPath, new SpringContextGatheringModel());

    assertThat(modelPath).exists();
    assertThat(SpringContextModelPersistence.load(modelPath).filesData()).isEmpty();
  }

  private SpringContextModelSensor enabledSensor(SpringContextGatheringModel gatheringModel, Telemetry telemetry) {
    gatheringModel.enable();
    return new SpringContextModelSensor(telemetry, gatheringModel);
  }

  private SpringContextGatheringModel restoredModel(String fixtureName) throws IOException {
    var model = new SpringContextGatheringModel();
    model.restoreFrom(SpringContextModelPersistence.load(copyModelFixture(fixtureName, tempDir.resolve(MODEL_PATH))));
    return model;
  }

  private Path copyModelFixture(String fixtureName, Path destination) throws IOException {
    Files.createDirectories(destination.getParent());
    try (InputStream source = getClass().getResourceAsStream(FIXTURE_DIRECTORY + fixtureName)) {
      Files.copy(Objects.requireNonNull(source, fixtureName), destination, REPLACE_EXISTING);
    }
    return destination;
  }

  private SensorContextTester configuredContext() {
    SensorContextTester context = SensorContextTester.create(tempDir);
    context.setSettings(new MapSettings().setProperty(JavaSensor.SPRING_CONTEXT_MODEL_PATH_PROPERTY, MODEL_PATH));
    return context;
  }

  private JavaSensor javaSensor(SpringContextGatheringModel gatheringModel) {
    SonarComponents components = mock(SonarComponents.class);
    when(components.projectLevelBaseDir()).thenReturn(tempDir.toFile());
    when(components.mainChecks()).thenReturn(List.of());
    when(components.testChecks()).thenReturn(List.of());
    when(components.jspChecks()).thenReturn(List.of());
    when(components.getJavaClasspath()).thenReturn(List.of(new File("spring-context-6.0.0.jar")));
    when(components.getJavaTestClasspath()).thenReturn(List.of());
    when(components.getJspClasspath()).thenReturn(List.of());
    return new JavaSensor(components, mock(JavaResourceLocator.class), mock(NoSonarFilter.class), null, new NoOpTelemetry(), gatheringModel);
  }

  private static SensorContextTester javaSensorContext(Path baseDirectory) {
    SensorContextTester context = SensorContextTester.create(baseDirectory);
    context.fileSystem().setWorkDir(baseDirectory);
    return context;
  }

  private static SensorContextTester javaSensorContext(Path baseDirectory, String configuredPath) {
    SensorContextTester context = javaSensorContext(baseDirectory);
    MapSettings settings = new MapSettings();
    settings.setProperty(JavaSensor.SPRING_CONTEXT_MODEL_PATH_PROPERTY, configuredPath);
    context.setSettings(settings);
    return context;
  }

  private static BeanDefinitionHolder.InputFileData bean(String name) {
    return new BeanDefinitionHolder.InputFileData(name, "example.Bean", BeanDefinitionKind.STEREOTYPE, "example", new TextSpan(1, 0, 1, 4),
      false, ProfileExpression.UNCONDITIONAL, null, Map.of(), Set.of("example.Bean"));
  }

  private static BeanDefinitionHolder.InputFileData gatheredBean(String name, String type, Map<String, Set<InjectionPoint.InputFileData>> dependencies) {
    return new BeanDefinitionHolder.InputFileData(name, type, BeanDefinitionKind.STEREOTYPE, "example", new TextSpan(5, 0, 5, 4), false,
      ProfileExpression.UNCONDITIONAL, null, dependencies, Set.of(type));
  }

  private static void registerBean(SpringContextGatheringModel model, String type, String beanName, InputFile inputFile) {
    model.collectBeans(MODULE_KEY, beanName, inputFile, List.of(gatheredBean(beanName, type, Map.of())));
  }

  private static void registerDependency(SpringContextGatheringModel model, String type, String dependencyName, InputFile inputFile) {
    var dependencies = Map.of(type, Set.of(new InjectionPoint.InputFileData(dependencyName, new TextSpan(13, 13, 13, 25), false)));
    model.collectBeans(MODULE_KEY, "consumer", inputFile, List.of(gatheredBean("consumer", "example.Consumer", dependencies)));
  }

  private static InputFile fakeInputFile(SensorContextTester context, String fileName) {
    String line = "// dummy source line //////\n";
    String contents = line.repeat(20);
    InputFile inputFile = new TestInputFileBuilder("", fileName)
      .setContents(contents)
      .setLanguage("java")
      .setType(InputFile.Type.MAIN)
      .build();
    context.fileSystem().add(inputFile);
    return inputFile;
  }

}

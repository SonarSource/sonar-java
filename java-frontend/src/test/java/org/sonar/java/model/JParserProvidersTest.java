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
package org.sonar.java.model;

import com.sonarsource.scanner.engine.sensor.test.fixtures.TestSonarRuntime;
import java.io.File;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.sonar.api.SonarEdition;
import org.sonar.api.SonarQubeSide;
import org.sonar.api.SonarRuntime;
import org.sonar.api.config.Configuration;
import org.sonar.java.jdt.JDTParser;
import org.sonar.java.model.RegisteredParserProviders.CreatedParser;
import org.sonar.plugins.java.api.JavaVersion;
import org.sonar.api.utils.Version;
import org.sonar.scanner.plugin.api.impl.config.MapSettings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JParserProvidersTest {

  private static final JavaVersion VERSION = new JavaVersionImpl(17);

  @AfterEach
  void forgetTheAnalysis() {
    JParserProviders.configure(settings(Map.of()));
  }

  @Test
  void discovered_provider_creates_the_parser_with_the_requested_arguments() {
    List<File> classpath = List.of(new File("a.jar"));
    JParserProviders.configure(settings(Map.of("alpha.enabled", "true")));

    JParser parser = JParserProviders.create(JParser.Mode.FILE_BY_FILE, VERSION, classpath, true, true);

    assertThat(parser).isEqualTo(new CreatedParser("alpha", JParser.Mode.FILE_BY_FILE, VERSION, classpath, true));
  }

  @Test
  void discovered_provider_that_is_not_enabled_is_skipped_for_a_later_one() {
    JParserProviders.configure(settings(Map.of("alpha.enabled", "false", "beta.enabled", "true")));

    JParser parser = JParserProviders.create(JParser.Mode.BATCH, VERSION, List.of(), false, true);

    assertThat(parser).isEqualTo(new CreatedParser("beta", JParser.Mode.BATCH, VERSION, List.of(), false));
  }

  @Test
  void every_discovered_provider_is_configured() {
    JParserProviders.configure(settings(Map.of("beta.enabled", "true")));
    assertThat(JParserProviders.create(JParser.Mode.BATCH, VERSION, List.of(), false, true)).isEqualTo(new CreatedParser("beta", JParser.Mode.BATCH, VERSION, List.of(), false));

    JParserProviders.configure(settings(Map.of("alpha.enabled", "true")));
    assertThat(JParserProviders.create(JParser.Mode.BATCH, VERSION, List.of(), false, true)).isEqualTo(new CreatedParser("alpha", JParser.Mode.BATCH, VERSION, List.of(), false));
  }

  @Test
  void a_provider_that_cannot_be_configured_fails_the_analysis() {
    Configuration configuration = settings(Map.of("alpha.fail", "configure"));

    assertThatThrownBy(() -> JParserProviders.configure(configuration)).hasMessage("alpha fails at configure");
  }

  @Test
  void configuring_again_forgets_the_previous_analysis() {
    JParserProviders.configure(settings(Map.of("alpha.enabled", "true")));

    JParserProviders.configure(settings(Map.of()));

    assertThat(JParserProviders.create(JParser.Mode.BATCH, VERSION, List.of(), false, true)).isInstanceOf(JDTParser.class);
  }

  @Test
  void default_frontend_is_used_when_no_discovered_provider_is_enabled() {
    JParserProviders.configure(settings(Map.of()));

    assertThat(JParserProviders.create(JParser.Mode.BATCH, VERSION, List.of(), false, true)).isInstanceOf(JDTParser.class);
  }

  @Test
  void several_enabled_providers_fail_the_analysis() {
    JParserProviders.configure(settings(Map.of("alpha.enabled", "true", "beta.enabled", "true")));

    assertThatThrownBy(() -> JParserProviders.create(JParser.Mode.BATCH, VERSION, List.of(), false, true))
      .isInstanceOf(IllegalStateException.class)
      .hasMessageStartingWith("Several parser providers are enabled but at most one is allowed: ")
      .hasMessageContaining("RegisteredParserProviders$Alpha")
      .hasMessageContaining("RegisteredParserProviders$Beta");
  }

  @Test
  void an_enabled_provider_that_cannot_create_its_parser_fails_instead_of_falling_back() {
    JParserProviders.configure(settings(Map.of("alpha.enabled", "true", "alpha.fail", "create")));

    assertThatThrownBy(() -> JParserProviders.create(JParser.Mode.BATCH, VERSION, List.of(), false, true))
      .isInstanceOf(IllegalStateException.class).hasMessage("alpha fails at create");
  }

  @Test
  void a_provider_that_cannot_tell_whether_it_is_enabled_fails_instead_of_falling_back() {
    JParserProviders.configure(settings(Map.of("alpha.fail", "enabled")));

    assertThatThrownBy(() -> JParserProviders.create(JParser.Mode.BATCH, VERSION, List.of(), false, true))
      .hasMessage("alpha fails at enabled");
  }

  @Test
  void providers_are_told_the_product_that_runs_the_analysis() {
    Configuration configuration = settings(Map.of("alpha.enabledOnCloud", "true"));

    JParserProviders.configure(configuration, runtime(SonarEdition.SONARCLOUD));
    assertThat(JParserProviders.create(JParser.Mode.BATCH, VERSION, List.of(), false, true)).isEqualTo(new CreatedParser("alpha", JParser.Mode.BATCH, VERSION, List.of(), false));

    JParserProviders.configure(configuration, runtime(SonarEdition.COMMUNITY));
    assertThat(JParserProviders.create(JParser.Mode.BATCH, VERSION, List.of(), false, true)).isInstanceOf(JDTParser.class);
  }

  private static SonarRuntime runtime(SonarEdition edition) {
    return TestSonarRuntime.forSonarQube(Version.create(10, 0), SonarQubeSide.SCANNER, edition);
  }

  private static Configuration settings(Map<String, String> properties) {
    MapSettings settings = new MapSettings();
    properties.forEach(settings::setProperty);
    return settings.asConfig();
  }
}

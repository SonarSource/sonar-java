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
package org.sonar.java.semsitter;

import com.sonarsource.scanner.engine.sensor.test.fixtures.TestSonarRuntime;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;
import org.junit.jupiter.api.Test;
import org.sonar.api.SonarEdition;
import org.sonar.api.SonarQubeSide;
import org.sonar.api.SonarRuntime;
import org.sonar.api.config.Configuration;
import org.sonar.api.utils.Version;
import org.sonar.java.model.JParser;
import org.sonar.java.model.JavaVersionImpl;
import org.sonar.scanner.plugin.api.impl.config.MapSettings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SemSitterParserProviderTest {

  private static final String ENABLED = SemSitterFlag.ENABLED_PROPERTY;
  private static final String EXECUTABLE = SemSitterParserProvider.EXECUTABLE_PROPERTY;
  private static final String FULL_SOURCES = SemSitterFullSources.PROPERTY;

  private final DocumentTranslator translator = (document, loaders, noLibraries, javaVersion) -> {
    throw new UnsupportedOperationException();
  };

  @Test
  void provider_is_disabled_until_configured() {
    assertThat(provider(Map.of()).isEnabled()).isFalse();
  }

  @Test
  void provider_is_disabled_without_property_nor_executable() {
    SemSitterParserProvider provider = provider(Map.of());

    provider.configure(settings(Map.of()));

    assertThat(provider.isEnabled()).isFalse();
  }

  @Test
  void flag_on_without_executable_fails_instead_of_leaving_the_analysis_to_another_frontend() {
    SemSitterParserProvider provider = provider(Map.of());
    Configuration configuration = settings(Map.of(ENABLED, "true"));

    assertThatThrownBy(() -> provider.configure(configuration))
      .isInstanceOf(IllegalStateException.class)
      .hasMessageContaining(ENABLED)
      .hasMessageContaining(EXECUTABLE)
      .hasMessageContaining(SemSitterParserProvider.EXECUTABLE_ENVIRONMENT);
    assertThat(provider.isEnabled()).isFalse();
  }

  @Test
  void blank_executable_counts_as_no_executable() {
    SemSitterParserProvider provider = provider(Map.of(SemSitterParserProvider.EXECUTABLE_ENVIRONMENT, " "));
    Configuration configuration = settings(Map.of(EXECUTABLE, "  ", ENABLED, "true"));

    assertThatThrownBy(() -> provider.configure(configuration)).isInstanceOf(IllegalStateException.class);
  }

  @Test
  void executable_without_flag_keeps_the_default_frontend() {
    SemSitterParserProvider provider = provider(Map.of());

    provider.configure(settings(Map.of(EXECUTABLE, "/bin/semsitter")));

    assertThat(provider.isEnabled()).isEqualTo(SemSitterFlag.DEFAULT);
  }

  @Test
  void property_enables_with_an_executable() {
    SemSitterParserProvider provider = provider(Map.of());

    provider.configure(settings(Map.of(EXECUTABLE, "/bin/semsitter", ENABLED, "true")));

    assertThat(provider.isEnabled()).isTrue();
  }

  @Test
  void property_false_keeps_the_default_frontend() {
    SemSitterParserProvider provider = provider(Map.of());

    provider.configure(settings(Map.of(EXECUTABLE, "/bin/semsitter", ENABLED, "false")));

    assertThat(provider.isEnabled()).isFalse();
  }

  @Test
  void executable_can_come_from_the_environment() {
    SemSitterParserProvider provider = provider(Map.of(SemSitterParserProvider.EXECUTABLE_ENVIRONMENT, "/bin/semsitter"));

    provider.configure(settings(Map.of(ENABLED, "true")));

    assertThat(provider.isEnabled()).isTrue();
  }

  @Test
  void configuring_again_forgets_the_previous_analysis() {
    SemSitterParserProvider provider = provider(Map.of());
    provider.configure(settings(Map.of(EXECUTABLE, "/bin/semsitter", ENABLED, "true")));
    assertThat(provider.isEnabled()).isTrue();

    provider.configure(settings(Map.of()));

    assertThat(provider.isEnabled()).isFalse();
  }

  @Test
  void full_sources_without_the_semsitter_frontend_fail_the_analysis() {
    SemSitterParserProvider provider = provider(Map.of());
    Configuration offByDefault = settings(Map.of(FULL_SOURCES, "src/main/java"));
    Configuration explicitlyOff = settings(Map.of(FULL_SOURCES, "src/main/java", ENABLED, "false", EXECUTABLE, "/bin/semsitter"));

    assertThatThrownBy(() -> provider.configure(offByDefault)).isInstanceOf(IllegalStateException.class).hasMessageContaining(FULL_SOURCES);
    assertThatThrownBy(() -> provider.configure(explicitlyOff)).isInstanceOf(IllegalStateException.class).hasMessageContaining(FULL_SOURCES);
    assertThat(provider.isEnabled()).isFalse();
  }

  @Test
  void full_sources_with_the_semsitter_frontend_are_accepted() {
    SemSitterParserProvider provider = provider(Map.of());

    provider.configure(settings(Map.of(FULL_SOURCES, "src/main/java, src/test/java", EXECUTABLE, "/bin/semsitter", ENABLED, "true")));

    assertThat(provider.isEnabled()).isTrue();
  }

  @Test
  void configuring_again_forgets_the_full_sources() {
    SemSitterParserProvider provider = provider(Map.of());
    provider.configure(settings(Map.of(FULL_SOURCES, "src", EXECUTABLE, "/bin/semsitter", ENABLED, "true")));
    assertThat(provider.fullSources()).containsExactly("src");

    provider.configure(settings(Map.of(EXECUTABLE, "/bin/semsitter", ENABLED, "true")));

    assertThat(provider.isEnabled()).isTrue();
    assertThat(provider.fullSources()).isEmpty();
  }

  @Test
  void created_parser_is_the_semsitter_parser() {
    SemSitterParserProvider provider = provider(Map.of());
    provider.configure(settings(Map.of(EXECUTABLE, Path.of("semsitter").toString(), ENABLED, "true")));

    JParser parser = provider.create(JParser.Mode.BATCH, new JavaVersionImpl(17), List.of(new File("a.jar")), false, true);

    assertThat(parser).isInstanceOf(SemSitterParser.class);
  }

  @Test
  void bundled_server_turns_the_frontend_on_even_without_the_flag() {
    SemSitterParserProvider provider = provider(Map.of(), Optional.of(Path.of("bundled")));

    provider.configure(settings(Map.of()), runtime(SonarEdition.SONARCLOUD));

    assertThat(provider.isEnabled()).isTrue();
  }

  @Test
  void bundled_server_ignores_the_flag_turned_off() {
    SemSitterParserProvider provider = provider(Map.of(), Optional.of(Path.of("bundled")));

    provider.configure(settings(Map.of(ENABLED, "false")), runtime(SonarEdition.SONARCLOUD));

    assertThat(provider.isEnabled()).isTrue();
  }

  @Test
  void full_sources_are_accepted_where_the_bundled_server_turns_the_frontend_on() {
    SemSitterParserProvider provider = provider(Map.of(), Optional.of(Path.of("bundled")));

    provider.configure(settings(Map.of(FULL_SOURCES, "src/main/java")), runtime(SonarEdition.SONARCLOUD));

    assertThat(provider.isEnabled()).isTrue();
  }

  @Test
  void full_sources_fail_when_the_runtime_has_no_bundled_server_and_the_flag_is_off() {
    SemSitterParserProvider provider = provider(Map.of(), Optional.empty());
    Configuration configuration = settings(Map.of(FULL_SOURCES, "src/main/java"));
    SonarRuntime runtime = runtime(SonarEdition.COMMUNITY);

    assertThatThrownBy(() -> provider.configure(configuration, runtime)).isInstanceOf(IllegalStateException.class).hasMessageContaining(FULL_SOURCES);
  }

  @Test
  void configured_executable_wins_over_the_bundled_server() {
    SemSitterParserProvider provider = provider(Map.of(), Optional.of(Path.of("bundled")));
    provider.configure(settings(Map.of(EXECUTABLE, "/bin/semsitter", ENABLED, "true")), runtime(SonarEdition.SONARCLOUD));

    assertThat(provider.isEnabled()).isTrue();
    provider.configure(settings(Map.of(EXECUTABLE, "/bin/semsitter", ENABLED, "false")), runtime(SonarEdition.SONARCLOUD));
    assertThat(provider.isEnabled()).isFalse();
  }

  @Test
  void no_bundled_server_and_no_flag_keeps_the_default_frontend() {
    SemSitterParserProvider provider = provider(Map.of(), Optional.empty());

    provider.configure(settings(Map.of()), runtime(SonarEdition.COMMUNITY));

    assertThat(provider.isEnabled()).isFalse();
  }

  @Test
  void no_bundled_server_and_flag_on_fails() {
    SemSitterParserProvider provider = provider(Map.of(), Optional.empty());
    Configuration configuration = settings(Map.of(ENABLED, "true"));
    SonarRuntime runtime = runtime(SonarEdition.COMMUNITY);

    assertThatThrownBy(() -> provider.configure(configuration, runtime)).isInstanceOf(IllegalStateException.class);
  }

  @Test
  void a_runtime_that_cannot_extract_the_bundled_server_fails_the_analysis() {
    SemSitterParserProvider provider = new SemSitterParserProvider(key -> null, translator, runtime -> {
      throw new IllegalStateException("no server for this host");
    });
    Configuration configuration = settings(Map.of());
    SonarRuntime runtime = runtime(SonarEdition.SONARCLOUD);

    assertThatThrownBy(() -> provider.configure(configuration, runtime)).hasMessage("no server for this host");
  }

  @Test
  void bundled_server_is_not_asked_without_a_runtime() {
    SemSitterParserProvider provider = provider(Map.of(), Optional.of(Path.of("bundled")));

    provider.configure(settings(Map.of()));

    assertThat(provider.isEnabled()).isFalse();
  }

  private SemSitterParserProvider provider(Map<String, String> environment) {
    return provider(environment, Optional.empty());
  }

  private SemSitterParserProvider provider(Map<String, String> environment, Optional<Path> bundled) {
    UnaryOperator<String> lookup = environment::get;
    return new SemSitterParserProvider(lookup, translator, runtime -> bundled);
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

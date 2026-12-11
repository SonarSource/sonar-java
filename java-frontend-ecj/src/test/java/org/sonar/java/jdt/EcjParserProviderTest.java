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
package org.sonar.java.jdt;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.sonar.java.model.JParser;
import org.sonar.java.model.JParserProviders;
import org.sonar.java.model.JavaVersionImpl;
import org.sonar.scanner.plugin.api.impl.config.MapSettings;

import static org.assertj.core.api.Assertions.assertThat;

class EcjParserProviderTest {

  @Test
  void ecj_provider_is_the_default_provider() {
    EcjParserProvider provider = new EcjParserProvider();
    provider.configure(new MapSettings().asConfig());

    assertThat(provider.isDefault()).isTrue();
    assertThat(provider.isEnabled()).isFalse();
    assertThat(provider.create(JParser.Mode.BATCH, new JavaVersionImpl(17), List.of(), false, true))
      .isInstanceOf(JDTParser.class);
  }

  @Test
  void jparser_providers_discovers_ecj_as_default_provider() {
    JParserProviders.configure(new MapSettings().asConfig());

    JParser parser = JParser.Mode.BATCH.create(new JavaVersionImpl(17), List.of(), false, true);

    assertThat(parser).isInstanceOf(JDTParser.class);
  }
}

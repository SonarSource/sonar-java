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
package org.sonar.java.checks.naming;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sonar.check.Rule;
import org.sonar.check.RuleProperty;
import org.sonar.java.utils.PackageUtils;
import org.sonar.plugins.java.api.InputFileScannerContext;
import org.sonar.plugins.java.api.JavaFileScanner;
import org.sonar.plugins.java.api.JavaFileScannerContext;
import org.sonar.plugins.java.api.ModuleScannerContext;
import org.sonar.plugins.java.api.internal.EndOfAnalysis;
import org.sonarsource.analyzer.commons.annotations.DeprecatedRuleKey;

@DeprecatedRuleKey(ruleKey = "S00120", repositoryKey = "squid")
@Rule(key = "S120")
public class BadPackageNameCheck implements JavaFileScanner, EndOfAnalysis {

  private static final Logger LOG = LoggerFactory.getLogger(BadPackageNameCheck.class);
  private static final String DEFAULT_FORMAT = "^[a-z_]+(\\.[a-z_][a-z0-9_]*)*$";
  private static final String CACHE_KEY_PREFIX = "java:S120:package:";

  @RuleProperty(
    key = "format",
    description = "Regular expression used to check the package names against.",
    defaultValue = DEFAULT_FORMAT)
  public String format = DEFAULT_FORMAT;

  private Pattern pattern = null;
  private final Set<String> badPackageNames = new HashSet<>();

  @Override
  public boolean scanWithoutParsing(InputFileScannerContext context) {
    var cacheKey = CACHE_KEY_PREFIX + context.getInputFile().key();
    var bytes = context.getCacheContext().getReadCache().readBytes(cacheKey);
    if (bytes == null) {
      return false;
    }
    context.getCacheContext().getWriteCache().copyFromPrevious(cacheKey);
    String name = new String(bytes, StandardCharsets.UTF_8);
    if (!name.isEmpty()) {
      handlePackageName(name);
    }
    return true;
  }

  @Override
  public void scanFile(JavaFileScannerContext context) {
    var packageDeclaration = context.getTree().packageDeclaration();
    String name = packageDeclaration != null ? PackageUtils.packageName(packageDeclaration, ".") : "";
    if (context.getCacheContext().isCacheEnabled()) {
      String cacheKey = CACHE_KEY_PREFIX + context.getInputFile().key();
      byte[] data = name.getBytes(StandardCharsets.UTF_8);
      try {
        context.getCacheContext().getWriteCache().write(cacheKey, data);
      } catch (IllegalArgumentException e) {
        LOG.trace("Tried to write multiple times to cache key '{}'. Ignoring writes after the first.", cacheKey);
      }
    }
    if (!name.isEmpty()) {
      handlePackageName(name);
    }
  }

  private void handlePackageName(String name) {
    if (pattern == null) {
      pattern = Pattern.compile(format, Pattern.DOTALL);
    }
    if (!pattern.matcher(name).matches() && lastSegmentViolatesFormat(name)) {
      badPackageNames.add(name);
    }
  }

  /**
   * Tests the last segment after the longest matching prefix to preserve position-dependent formats.
   */
  private boolean lastSegmentViolatesFormat(String name) {
    int lastDot = name.lastIndexOf('.');
    String lastSegment = name.substring(lastDot + 1);
    for (int dot = lastDot; dot >= 0; dot = name.lastIndexOf('.', dot - 1)) {
      String prefix = name.substring(0, dot);
      if (pattern.matcher(prefix).matches()) {
        return !pattern.matcher(prefix + '.' + lastSegment).matches();
      }
    }
    return !pattern.matcher(lastSegment).matches();
  }

  @Override
  public void endOfAnalysis(ModuleScannerContext context) {
    for (String badPackageName : badPackageNames) {
      String lastSegment = badPackageName.substring(badPackageName.lastIndexOf('.') + 1);
      context.addIssueOnProject(this, "Rename package \"" + badPackageName + "\": segment \"" + lastSegment
        + "\" does not match the regular expression '" + format + "'.");
    }
    badPackageNames.clear();
  }
}

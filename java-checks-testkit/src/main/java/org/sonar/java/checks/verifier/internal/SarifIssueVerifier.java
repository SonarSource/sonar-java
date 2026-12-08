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
package org.sonar.java.checks.verifier.internal;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.sonar.check.Rule;
import org.sonar.java.reporting.AnalyzerMessage;
import org.sonar.java.reporting.JavaQuickFix;
import org.sonar.java.reporting.JavaTextEdit;
import org.sonar.java.testing.JavaFileScannerContextForTests;
import org.sonar.java.testing.VisitorsBridgeForTests;

import static java.nio.charset.StandardCharsets.UTF_8;

final class SarifIssueVerifier {

  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static final Map<Path, JsonObject> GENERATED = new ConcurrentHashMap<>();

  private SarifIssueVerifier() {
  }

  static void verify(Path expectation, Path source, VisitorsBridgeForTests bridge) {
    JsonObject actual = createSarif(expectation, bridge);
    try {
      if (Boolean.getBoolean("sonar.java.checks.generateSarif")) {
        JsonObject previous = GENERATED.putIfAbsent(expectation.toAbsolutePath().normalize(), actual);
        if (previous != null && !previous.equals(actual)) {
          throw new AssertionError("Different tests produce different SARIF for " + expectation);
        }
        Files.writeString(expectation, GSON.toJson(actual) + "\n", UTF_8);
        generatePreview(source);
      } else {
        JsonObject expected = JsonParser.parseString(Files.readString(expectation, UTF_8)).getAsJsonObject();
        if (!normalize(expected).equals(normalize(actual))) {
          Path output = Files.createTempFile("sonar-java-actual-", ".sarif");
          Files.writeString(output, GSON.toJson(actual) + "\n", UTF_8);
          throw new AssertionError("SARIF differs from " + expectation + "; actual result: " + output);
        }
      }
    } catch (IOException e) {
      throw new IllegalStateException("Could not verify SARIF expectation " + expectation, e);
    }
  }

  private static void generatePreview(Path source) throws IOException {
    Path root = source.toAbsolutePath().getParent();
    while (root != null) {
      Path script = root.resolve("scripts/preview_sample.py");
      if (Files.isRegularFile(script)) {
        Process process = new ProcessBuilder("python3", script.toString(), source.toAbsolutePath().toString())
          .directory(root.toFile())
          .redirectErrorStream(true)
          .start();
        String output = new String(process.getInputStream().readAllBytes(), UTF_8);
        try {
          if (process.waitFor() != 0) {
            throw new IOException("Could not generate sample preview: " + output);
          }
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          throw new IOException("Interrupted while generating sample preview", e);
        }
        return;
      }
      root = root.getParent();
    }
    throw new IOException("Could not find scripts/preview_sample.py for " + source);
  }

  private static JsonObject normalize(JsonObject sarif) {
    for (JsonElement runElement : sarif.getAsJsonArray("runs")) {
      JsonObject run = runElement.getAsJsonObject();
      List<JsonObject> results = new ArrayList<>();
      for (JsonElement resultElement : run.getAsJsonArray("results")) {
        JsonObject result = resultElement.getAsJsonObject();
        if (result.has("relatedLocations")) {
          List<JsonElement> related = new ArrayList<>();
          result.getAsJsonArray("relatedLocations").forEach(related::add);
          related.sort(Comparator.comparing(JsonElement::toString));
          JsonArray sorted = new JsonArray();
          related.forEach(sorted::add);
          result.add("relatedLocations", sorted);
        }
        results.add(result);
      }
      results.sort(Comparator.comparing(JsonObject::toString));
      JsonArray sorted = new JsonArray();
      results.forEach(sorted::add);
      run.add("results", sorted);
    }
    return sarif;
  }

  private static JsonObject createSarif(Path expectation, VisitorsBridgeForTests bridge) {
    JsonArray results = new JsonArray();
    for (JavaFileScannerContextForTests context : bridge.testContexts()) {
      context.getIssues().stream()
        .filter(issue -> issue.getInputComponent().isFile())
        .map(issue -> result(expectation, issue, context))
        .sorted(Comparator.comparing(JsonObject::toString))
        .forEach(results::add);
    }
    JsonObject driver = new JsonObject();
    driver.addProperty("name", "SonarJava unit tests");
    JsonObject tool = new JsonObject();
    tool.add("driver", driver);
    JsonObject run = new JsonObject();
    run.add("tool", tool);
    run.add("results", results);
    JsonArray runs = new JsonArray();
    runs.add(run);
    JsonObject sarif = new JsonObject();
    sarif.addProperty("$schema", "https://json.schemastore.org/sarif-2.1.0.json");
    sarif.addProperty("version", "2.1.0");
    sarif.add("runs", runs);
    return sarif;
  }

  private static JsonObject result(Path expectation, AnalyzerMessage issue, JavaFileScannerContextForTests context) {
    JsonObject result = new JsonObject();
    Rule annotation = issue.getCheck().getClass().getAnnotation(Rule.class);
    result.addProperty("ruleId", annotation == null ? issue.getCheck().getClass().getSimpleName() : "java:" + annotation.key());
    result.addProperty("level", "warning");
    result.add("message", message(issue.getMessage()));
    Path source = ((InternalInputFile) issue.getInputComponent()).path();
    JsonArray locations = new JsonArray();
    locations.add(location(expectation, source, issue.primaryLocation()));
    result.add("locations", locations);
    if (issue.getCost() != null) {
      JsonObject properties = new JsonObject();
      properties.addProperty("effortToFix", issue.getCost());
      result.add("properties", properties);
    }
    addFlows(result, expectation, source, issue.flows);
    addFixes(result, expectation, source, context.getQuickFixes().get(issue.primaryLocation()));
    return result;
  }

  private static void addFlows(JsonObject result, Path expectation, Path source, List<List<AnalyzerMessage>> flows) {
    List<JsonObject> related = new ArrayList<>();
    JsonArray codeFlows = new JsonArray();
    for (List<AnalyzerMessage> flow : flows) {
      if (flow.size() == 1) {
        AnalyzerMessage secondary = flow.get(0);
        JsonObject location = location(expectation, source, secondary.primaryLocation());
        location.add("message", message(secondary.getMessage()));
        related.add(location);
      } else if (!flow.isEmpty()) {
        JsonArray threadLocations = new JsonArray();
        for (AnalyzerMessage step : flow) {
          JsonObject threadLocation = new JsonObject();
          JsonObject location = location(expectation, source, step.primaryLocation());
          location.add("message", message(step.getMessage()));
          threadLocation.add("location", location);
          threadLocations.add(threadLocation);
        }
        JsonObject threadFlow = new JsonObject();
        threadFlow.add("locations", threadLocations);
        JsonArray threadFlows = new JsonArray();
        threadFlows.add(threadFlow);
        JsonObject codeFlow = new JsonObject();
        codeFlow.add("threadFlows", threadFlows);
        codeFlows.add(codeFlow);
      }
    }
    if (!related.isEmpty()) {
      related.sort(Comparator.comparing(JsonObject::toString));
      JsonArray relatedLocations = new JsonArray();
      related.forEach(relatedLocations::add);
      result.add("relatedLocations", relatedLocations);
    }
    if (!codeFlows.isEmpty()) {
      result.add("codeFlows", codeFlows);
    }
  }

  private static void addFixes(JsonObject result, Path expectation, Path source, List<JavaQuickFix> fixes) {
    if (fixes == null || fixes.isEmpty()) {
      return;
    }
    JsonArray sarifFixes = new JsonArray();
    for (JavaQuickFix fix : fixes) {
      JsonArray replacements = new JsonArray();
      for (JavaTextEdit edit : fix.getTextEdits()) {
        JsonObject replacement = new JsonObject();
        replacement.add("deletedRegion", region(edit.getTextSpan()));
        JsonObject insertedContent = new JsonObject();
        insertedContent.addProperty("text", edit.getReplacement());
        replacement.add("insertedContent", insertedContent);
        replacements.add(replacement);
      }
      JsonObject artifactChange = new JsonObject();
      artifactChange.add("artifactLocation", artifactLocation(expectation, source));
      artifactChange.add("replacements", replacements);
      JsonArray artifactChanges = new JsonArray();
      artifactChanges.add(artifactChange);
      JsonObject fixObject = new JsonObject();
      fixObject.add("description", message(fix.getDescription()));
      fixObject.add("artifactChanges", artifactChanges);
      sarifFixes.add(fixObject);
    }
    result.add("fixes", sarifFixes);
  }

  private static JsonObject location(Path expectation, Path source, AnalyzerMessage.TextSpan span) {
    JsonObject physical = new JsonObject();
    physical.add("artifactLocation", artifactLocation(expectation, source));
    if (span != null) {
      physical.add("region", region(span));
    }
    JsonObject location = new JsonObject();
    location.add("physicalLocation", physical);
    return location;
  }

  private static JsonObject artifactLocation(Path expectation, Path source) {
    JsonObject artifact = new JsonObject();
    artifact.addProperty("uri", expectation.toAbsolutePath().getParent().relativize(source.toAbsolutePath()).toString().replace('\\', '/'));
    return artifact;
  }

  private static JsonObject region(AnalyzerMessage.TextSpan span) {
    JsonObject region = new JsonObject();
    region.addProperty("startLine", span.startLine);
    if (!span.onLine()) {
      region.addProperty("startColumn", span.startCharacter + 1);
      region.addProperty("endLine", span.endLine);
      region.addProperty("endColumn", span.endCharacter + 1);
    }
    return region;
  }

  private static JsonObject message(String text) {
    JsonObject message = new JsonObject();
    message.addProperty("text", text);
    return message;
  }
}

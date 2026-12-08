#!/usr/bin/env python3
"""Render a Sample.java file and its SARIF expectations as HTML or Markdown."""

import argparse
from collections import Counter
import json
import os
from pathlib import Path
import re
import sys
import textwrap


ROOT = Path(os.environ.get("SONAR_SAMPLE_ROOT", Path(__file__).resolve().parents[1])).resolve()


def resolve_sample(value):
    """Accept a repository path, a current-directory path, or a unique sample name."""
    input_path = Path(value)
    for candidate in (input_path, ROOT / input_path):
        if candidate.is_file():
            sample = candidate.resolve()
            if not sample.is_relative_to(ROOT) or not sample.name.endswith("Sample.java"):
                raise ValueError("The input must be a *Sample.java file inside this repository.")
            return sample
    if input_path.parent != Path("."):
        raise ValueError("No sample exists at path " + value)
    name = input_path.name
    matches = [
        path.resolve()
        for path in ROOT.rglob("*Sample.java")
        if "target" not in path.relative_to(ROOT).parts
        and (path.name == name or path.stem == name)
    ]
    if len(matches) == 1:
        return matches[0]
    if not matches:
        raise ValueError("No Sample.java file matches " + value)
    choices = "\n".join("  " + str(path.relative_to(ROOT)) for path in matches[:12])
    remainder = "" if len(matches) <= 12 else "\n  ... and " + str(len(matches) - 12) + " more"
    raise ValueError("Multiple samples match " + value + "; use a path:\n" + choices + remainder)


def source_location(location, sarif):
    physical = location.get("physicalLocation", {})
    uri = physical.get("artifactLocation", {}).get("uri", "")
    return {
        "file": str((sarif.parent / uri).resolve()) if uri else "",
        "region": physical.get("region", {}),
        "message": location.get("message", {}).get("text", ""),
    }


def load_cases(sample, selected=None):
    """Keep each test call's results separate and retain secondary locations and fixes."""
    files = sorted(sample.parent.glob(sample.stem + ".*.sarif"))
    direct = sample.with_suffix(".sarif")
    if direct.is_file():
        files.insert(0, direct)
    if selected is not None:
        selected = selected.resolve()
        if selected not in files:
            raise ValueError("SARIF expectation is not adjacent to " + str(sample.relative_to(ROOT)))
        files = [selected]
    if not files:
        raise ValueError("No adjacent SARIF expectation found for " + str(sample.relative_to(ROOT)))
    cases = []
    for sarif in files:
        data = json.loads(sarif.read_text(encoding="utf-8"))
        if data.get("version") != "2.1.0":
            raise ValueError("Unsupported SARIF version in " + str(sarif))
        issues = []
        for run in data.get("runs", []):
            for result in run.get("results", []):
                locations = result.get("locations", [])
                if not locations:
                    continue
                primary = source_location(locations[0], sarif)
                if primary["file"] != str(sample):
                    continue
                related = [source_location(location, sarif) for location in result.get("relatedLocations", [])]
                flows = [
                    [
                        source_location(step.get("location", {}), sarif)
                        for thread in code_flow.get("threadFlows", [])
                        for step in thread.get("locations", [])
                    ]
                    for code_flow in result.get("codeFlows", [])
                ]
                issues.append({
                    "rule": result.get("ruleId", ""),
                    "level": result.get("level", "warning"),
                    "message": result.get("message", {}).get("text", ""),
                    "region": primary["region"],
                    "related": related,
                    "flows": flows,
                    "fixes": [
                        fix.get("description", {}).get("text", "")
                        for fix in result.get("fixes", [])
                    ],
                })
        label = sarif.name.removeprefix(sample.stem + ".").removesuffix(".sarif")
        cases.append({"label": label, "issues": issues, "file": sarif.name})
    cases.sort(key=lambda case: (-len(case["issues"]), case["label"]))
    return cases


def utf16_index(text, column):
    units = 0
    for index, character in enumerate(text):
        if units >= column:
            return index
        units += 2 if ord(character) > 0xFFFF else 1
    return len(text)


def markdown_text(text):
    special = "\\`*_{}[]()#+-.!|"
    return "".join(
        "&lt;" if character == "<" else "&gt;" if character == ">" else "&amp;" if character == "&"
        else "\\" + character if character in special else character
        for character in text
    )


def fenced(language, lines):
    longest = max((len(run) for line in lines for run in re.findall(r"`+", line)), default=0)
    fence = "`" * max(3, longest + 1)
    return "\n".join([fence + language, *lines, fence])


def marked_columns(line, region):
    if "startColumn" not in region:
        return "^"
    start = utf16_index(line, region["startColumn"] - 1)
    end_line = region.get("endLine", region.get("startLine"))
    end = utf16_index(line, region.get("endColumn", len(line.encode("utf-16-le")) // 2 + 1) - 1) if end_line == region.get("startLine") else len(line)
    prefix = "".join("\t" if character == "\t" else " " for character in line[:start])
    return prefix + "^" * max(1, end - start)


def wrapped_annotation(prefix, label, value):
    lines = []
    for index, paragraph in enumerate(value.splitlines() or [""]):
        indent = label if index == 0 else " " * len(label)
        wrapped = textwrap.wrap(
            paragraph,
            width=90 - len(prefix),
            initial_indent=indent,
            subsequent_indent=" " * len(label),
            break_on_hyphens=False,
        )
        lines.extend(prefix + line for line in (wrapped or [indent]))
    return lines


def issue_details(issue, prefix):
    rule = issue["rule"].removeprefix("java:")
    parts = wrapped_annotation(prefix, rule + " — ", issue["message"])
    related = Counter(
        (location["file"], location["region"].get("startLine"), location["message"])
        for location in [*issue["related"], *(step for flow in issue["flows"] for step in flow)]
    )
    for (file, related_line, message), count in related.items():
        location = Path(file).name + (":" + str(related_line) if related_line else "")
        suffix = " (" + str(count) + " locations)" if count > 1 else ""
        parts.extend(wrapped_annotation(prefix, "Related: ", location + (" — " + message if message else "") + suffix))
    for fix in issue["fixes"]:
        parts.extend(wrapped_annotation(prefix, "Quick fix: ", fix))
    return parts


def render_markdown(sample, cases, lines):
    """Render each full numbered file with unnumbered issue annotations inline."""
    parts = ["### " + markdown_text(sample.name) + " — SARIF preview", "", markdown_text(str(sample.relative_to(ROOT))), ""]
    width = max(2, len(str(len(lines))))
    for case in cases:
        count = len(case["issues"])
        parts.extend(["#### " + markdown_text(case["label"]) + " (" + str(count)
                      + (" issue)" if count == 1 else " issues)"), ""])
        by_line = {}
        file_issues = []
        for issue in case["issues"]:
            line_number = issue["region"].get("startLine")
            if line_number and 1 <= line_number <= len(lines):
                by_line.setdefault(line_number, []).append(issue)
            else:
                file_issues.append(issue)
        segment = []
        annotation_prefix = "//" + " " * (width - 2) + " | "
        for issue in file_issues:
            segment.extend(issue_details(issue, annotation_prefix))
        for line_number, line in enumerate(lines, 1):
            segment.append(f"{line_number:>{width}} | {line}")
            if line_number in by_line:
                issues = sorted(by_line[line_number], key=lambda item: (item["region"].get("startColumn", 0), item["rule"], item["message"]))
                for issue in issues:
                    segment.append(annotation_prefix + marked_columns(line, issue["region"]))
                    segment.extend(issue_details(issue, annotation_prefix))
        parts.extend([fenced("java", segment), ""])
    return "\n".join(parts).rstrip() + "\n"


HTML = r"""<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>SonarJava sample preview</title>
<style>
  :root { color-scheme: light; font-family: Inter, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif; color: #1f2937; background: #f3f5f7; }
  * { box-sizing: border-box; }
  body { margin: 0; }
  header { height: 68px; display: flex; align-items: center; justify-content: space-between; gap: 24px; padding: 0 24px; background: #fff; border-bottom: 1px solid #d8dee5; }
  .brand { display: flex; align-items: center; gap: 14px; min-width: 0; }
  .brand-mark { width: 32px; height: 32px; border-radius: 8px; background: #1167a8; color: white; display: grid; place-items: center; font-weight: 800; font-size: 20px; }
  h1 { margin: 0; font-size: 17px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  .subtitle { margin-top: 3px; font-size: 12px; color: #6b7785; }
  .case-control { display: flex; align-items: center; gap: 9px; font-size: 13px; white-space: nowrap; }
  select { max-width: 390px; padding: 9px 12px; border: 1px solid #bdc9d3; border-radius: 6px; background: #fff; color: #263746; font: inherit; }
  main { display: grid; grid-template-columns: minmax(290px, 350px) minmax(0, 1fr); height: calc(100vh - 68px); }
  aside { overflow: auto; background: #fff; border-right: 1px solid #d8dee5; }
  .aside-heading { position: sticky; top: 0; z-index: 2; background: #fff; border-bottom: 1px solid #e5e9ed; padding: 19px 20px 15px; }
  .aside-heading strong { font-size: 15px; }
  .aside-heading p { margin: 5px 0 0; color: #6b7785; font-size: 12px; }
  #issue-list { padding: 10px; }
  .issue { width: 100%; text-align: left; display: block; background: #fff; border: 1px solid transparent; border-radius: 7px; padding: 12px; margin-bottom: 5px; cursor: pointer; color: inherit; font: inherit; }
  .issue:hover { background: #f4f8fb; }
  .issue.selected { background: #edf5fb; border-color: #90c6e5; }
  .issue-top { display: flex; align-items: center; justify-content: space-between; gap: 10px; font-size: 12px; font-weight: 700; }
  .rule { color: #1167a8; }
  .line-ref { color: #697988; font-weight: 500; }
  .issue-message { display: block; margin-top: 8px; line-height: 1.4; font-size: 13px; }
  .issue-extra { margin-top: 9px; color: #526474; font-size: 11px; }
  .empty { margin: 18px 10px; padding: 16px; color: #637381; background: #f6f8fa; border-radius: 6px; font-size: 13px; }
  .content { overflow: auto; padding: 22px 24px 50px; }
  .panel { background: white; border: 1px solid #d8dee5; border-radius: 8px; overflow: hidden; min-width: 620px; }
  .panel-title { padding: 13px 18px; border-bottom: 1px solid #e5e9ed; color: #536575; font-size: 12px; }
  .code { padding: 12px 0; font: 13px/22px "SFMono-Regular", Consolas, "Liberation Mono", monospace; tab-size: 2; }
  .code-line { display: flex; min-height: 22px; scroll-margin-top: 16px; }
  .code-line.has-issue { background: #fff8f6; }
  .code-line.has-secondary { background: #fffcf2; }
  .code-line.active { background: #fff0e8; }
  .line-number { flex: 0 0 64px; padding-right: 17px; text-align: right; color: #99a5af; user-select: none; border-right: 1px solid #e8ecf0; cursor: pointer; }
  .code-line.has-issue .line-number { color: #d34b35; font-weight: 700; }
  .line-text { white-space: pre; padding-left: 18px; }
  .issue-mark { background: #ffe1db; border-bottom: 2px solid #d74832; cursor: pointer; }
  .issue-mark.selected { background: #ffbdaf; border-bottom-color: #ae2c18; }
  .secondary-mark { background: #fff0c2; border-bottom: 2px dotted #be861b; }
  .detail { margin-top: 16px; background: white; border: 1px solid #d8dee5; border-radius: 8px; padding: 16px 18px; font-size: 13px; }
  .detail h2 { margin: 0 0 8px; font-size: 14px; }
  .detail p { margin: 6px 0; }
  .detail ul { margin: 6px 0 0; padding-left: 20px; }
  .muted { color: #687987; }
  @media (max-width: 850px) { header { height: auto; padding: 15px; flex-wrap: wrap; } main { grid-template-columns: 1fr; height: auto; } aside { max-height: 300px; border-right: 0; border-bottom: 1px solid #d8dee5; } .content { padding: 15px; } }
</style>
</head>
<body>
<header>
  <div class="brand"><div class="brand-mark">S</div><div><h1 id="title"></h1><div class="subtitle">SonarJava sample issue preview</div></div></div>
  <label class="case-control">Test expectation <select id="case-select"></select></label>
</header>
<main>
  <aside><div class="aside-heading"><strong id="issue-count"></strong><p id="case-name"></p></div><div id="issue-list"></div></aside>
  <section class="content"><div class="panel"><div class="panel-title" id="source-path"></div><div class="code" id="code"></div></div><div class="detail" id="detail"></div></section>
</main>
<script id="preview-data" type="application/json">__DATA__</script>
<script>
  const data = JSON.parse(document.getElementById("preview-data").textContent);
  const select = document.getElementById("case-select");
  let current = 0;
  let selected = -1;
  document.getElementById("title").textContent = data.name;
  document.getElementById("source-path").textContent = data.path;
  data.cases.forEach((item, index) => {
    const option = document.createElement("option");
    option.value = String(index);
    option.textContent = item.label + " (" + item.issues.length + ")";
    select.appendChild(option);
  });
  select.addEventListener("change", () => { current = Number(select.value); selected = -1; render(); });

  function rangeOnLine(region, lineNumber, length) {
    if (!region || !region.startLine) return null;
    const endLine = region.endLine || region.startLine;
    if (lineNumber < region.startLine || lineNumber > endLine) return null;
    const start = lineNumber === region.startLine ? Math.max(0, (region.startColumn || 1) - 1) : 0;
    const end = lineNumber === endLine ? (region.endColumn ? region.endColumn - 1 : length) : length;
    return [Math.min(start, length), Math.max(Math.min(end, length), Math.min(start, length))];
  }

  function selectIssue(index) {
    selected = index;
    render();
    const line = data.cases[current].issues[index].region.startLine;
    const target = document.querySelector('.code-line[data-line="' + line + '"]');
    if (target) target.scrollIntoView({ behavior: "smooth", block: "center" });
  }

  function renderCode(issues) {
    const container = document.getElementById("code");
    container.replaceChildren();
    const secondaryLocations = selected < 0 ? [] : [...issues[selected].related, ...issues[selected].flows.flat()]
      .filter(location => location.file === data.absolute);
    data.lines.forEach((text, offset) => {
      const lineNumber = offset + 1;
      const intervals = issues.map((issue, index) => {
        const range = rangeOnLine(issue.region, lineNumber, text.length);
        return range ? { start: range[0], end: range[1], index } : null;
      }).filter(Boolean);
      const secondary = secondaryLocations.map(location => {
        const range = rangeOnLine(location.region, lineNumber, text.length);
        return range ? { start: range[0], end: range[1], message: location.message } : null;
      }).filter(Boolean);
      const row = document.createElement("div");
      row.className = "code-line" + (intervals.length ? " has-issue" : "") + (secondary.length ? " has-secondary" : "") + (intervals.some(item => item.index === selected) ? " active" : "");
      row.dataset.line = String(lineNumber);
      const gutter = document.createElement("span");
      gutter.className = "line-number";
      gutter.textContent = String(lineNumber);
      if (intervals.length) gutter.addEventListener("click", () => selectIssue(intervals[0].index));
      const code = document.createElement("span");
      code.className = "line-text";
      const boundaries = [...new Set([0, text.length, ...intervals.flatMap(item => [item.start, item.end]), ...secondary.flatMap(item => [item.start, item.end])])].sort((a, b) => a - b);
      for (let n = 0; n < boundaries.length - 1; n++) {
        const start = boundaries[n];
        const end = boundaries[n + 1];
        if (start === end) continue;
        const active = intervals.filter(item => item.start < end && item.end > start);
        const activeSecondary = secondary.filter(item => item.start < end && item.end > start);
        const piece = document.createElement("span");
        piece.textContent = text.slice(start, end);
        if (active.length) {
          piece.className = "issue-mark" + (active.some(item => item.index === selected) ? " selected" : "");
          piece.title = active.map(item => issues[item.index].message).join("\n");
          piece.addEventListener("click", () => selectIssue(active[0].index));
        } else if (activeSecondary.length) {
          piece.className = "secondary-mark";
          piece.title = activeSecondary.map(item => item.message).join("\n");
        }
        code.appendChild(piece);
      }
      if (!text.length || !code.childNodes.length) code.textContent = text || " ";
      row.append(gutter, code);
      container.appendChild(row);
    });
  }

  function renderDetail(issues) {
    const detail = document.getElementById("detail");
    detail.replaceChildren();
    if (selected < 0) {
      const note = document.createElement("span");
      note.className = "muted";
      note.textContent = "Select an issue to inspect its locations and available fixes.";
      detail.appendChild(note);
      return;
    }
    const issue = issues[selected];
    const heading = document.createElement("h2");
    heading.textContent = issue.rule + " · " + issue.message;
    detail.appendChild(heading);
    const locations = [...issue.related, ...issue.flows.flat()];
    if (locations.length) {
      const title = document.createElement("p");
      title.textContent = "Secondary locations";
      detail.appendChild(title);
      const list = document.createElement("ul");
      locations.forEach(location => {
        const item = document.createElement("li");
        const line = location.region.startLine ? ":" + location.region.startLine : "";
        item.textContent = location.file.split("/").pop() + line + (location.message ? " — " + location.message : "");
        list.appendChild(item);
      });
      detail.appendChild(list);
    }
    if (issue.fixes.length) {
      const title = document.createElement("p");
      title.textContent = "Quick fixes";
      detail.appendChild(title);
      const list = document.createElement("ul");
      issue.fixes.forEach(fix => {
        const item = document.createElement("li");
        item.textContent = fix;
        list.appendChild(item);
      });
      detail.appendChild(list);
    }
  }

  function render() {
    const caseData = data.cases[current];
    const issues = caseData.issues;
    document.getElementById("issue-count").textContent = issues.length + (issues.length === 1 ? " issue" : " issues");
    document.getElementById("case-name").textContent = caseData.file;
    const list = document.getElementById("issue-list");
    list.replaceChildren();
    if (!issues.length) {
      const empty = document.createElement("div");
      empty.className = "empty";
      empty.textContent = "This test expectation has no issues.";
      list.appendChild(empty);
    }
    issues.forEach((issue, index) => {
      const button = document.createElement("button");
      button.type = "button";
      button.className = "issue" + (index === selected ? " selected" : "");
      const top = document.createElement("span");
      top.className = "issue-top";
      const rule = document.createElement("span");
      rule.className = "rule";
      rule.textContent = issue.rule;
      const line = document.createElement("span");
      line.className = "line-ref";
      line.textContent = issue.region.startLine ? "Line " + issue.region.startLine : "File";
      top.append(rule, line);
      const message = document.createElement("span");
      message.className = "issue-message";
      message.textContent = issue.message;
      button.append(top, message);
      const secondaryCount = issue.related.length + issue.flows.flat().length;
      if (secondaryCount || issue.fixes.length) {
        const extra = document.createElement("span");
        extra.className = "issue-extra";
        extra.textContent = [
          secondaryCount ? secondaryCount + " secondary" : "",
          issue.fixes.length ? issue.fixes.length + " quick fix" : ""
        ].filter(Boolean).join(" · ");
        button.appendChild(extra);
      }
      button.addEventListener("click", () => selectIssue(index));
      list.appendChild(button);
    });
    renderCode(issues);
    renderDetail(issues);
  }
  render();
</script>
</body>
</html>
"""


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("sample", help="Path or unique name of a *Sample.java file")
    parser.add_argument("-o", "--output", type=Path, help="Output path")
    parser.add_argument("--sarif", type=Path, help="Render only this adjacent SARIF expectation")
    format_options = parser.add_mutually_exclusive_group()
    format_options.add_argument("--github", "--markdown", action="store_true", help="Generate GitHub Markdown")
    format_options.add_argument("--standalone", action="store_true", help="Generate the interactive HTML preview (the default)")
    args = parser.parse_args()
    try:
        sample = resolve_sample(args.sample)
        selected = args.sarif
        if selected is not None and not selected.is_absolute():
            selected = sample.parent / selected if selected.parent == Path(".") else ROOT / selected
        cases = load_cases(sample, selected)
    except (ValueError, OSError, json.JSONDecodeError) as error:
        parser.error(str(error))
    relative = sample.relative_to(ROOT)
    github = args.github
    extension = ".github.md" if github else ".html"
    output = args.output or ROOT / "target" / "sample-previews" / relative.with_suffix(extension)
    lines = sample.read_text(encoding="utf-8").splitlines() or [""]
    if github:
        content = render_markdown(sample, cases, lines)
    else:
        payload = {
            "name": sample.name,
            "path": str(relative),
            "absolute": str(sample),
            "lines": lines,
            "cases": cases,
        }
        serialized = json.dumps(payload, ensure_ascii=False).replace("<", "\\u003c").replace(">", "\\u003e").replace("&", "\\u0026")
        content = HTML.replace("__DATA__", serialized)
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(content, encoding="utf-8")
    print(output.resolve())


if __name__ == "__main__":
    sys.exit(main())

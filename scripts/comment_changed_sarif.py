#!/usr/bin/env python3
"""Post or update GitHub comments for changed sample SARIF expectations."""

import argparse
import json
from pathlib import Path
import subprocess

import preview_sample


def github_lines(endpoint, query):
    result = subprocess.run(
        ["gh", "api", "--paginate", endpoint, "--jq", query],
        check=True,
        capture_output=True,
        text=True,
    )
    return result.stdout.splitlines()


def github_comment(endpoint, method, body):
    subprocess.run(
        ["gh", "api", "--method", method, endpoint, "--input", "-"],
        input=json.dumps({"body": body}),
        check=True,
        capture_output=True,
        text=True,
    )


def sample_for_sarif(sarif):
    candidates = [
        sample for sample in sarif.parent.glob("*Sample.java")
        if sarif.name == sample.stem + ".sarif" or sarif.name.startswith(sample.stem + ".")
    ]
    if len(candidates) > 1:
        raise ValueError("Ambiguous sample for " + str(sarif))
    return candidates[0] if candidates else None


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", required=True)
    parser.add_argument("--pr", required=True, type=int)
    parser.add_argument("--head-root", required=True, type=Path)
    args = parser.parse_args()

    root = args.head_root.resolve()
    preview_sample.ROOT = root
    changed = github_lines(
        f"repos/{args.repo}/pulls/{args.pr}/files?per_page=100",
        ".[].filename",
    )
    comments = github_lines(
        f"repos/{args.repo}/issues/{args.pr}/comments?per_page=100",
        '.[] | select(.user.type == "Bot") | [.id, (.body | split("\\n")[0])] | @tsv',
    )
    existing = {}
    for row in comments:
        if "\t" in row:
            comment_id, marker = row.split("\t", 1)
            existing[marker] = comment_id

    for filename in changed:
        if not filename.endswith(".sarif"):
            continue
        sarif = (root / filename).resolve()
        if not sarif.is_relative_to(root) or not sarif.is_file():
            continue
        sample = sample_for_sarif(sarif)
        if sample is None:
            continue
        cases = preview_sample.load_cases(sample.resolve(), sarif)
        lines = sample.read_text(encoding="utf-8").splitlines() or [""]
        marker = "<!-- sonar-java-sarif-preview:" + filename + " -->"
        body = marker + "\n" + preview_sample.render_markdown(sample.resolve(), cases, lines)
        if marker in existing:
            github_comment(f"repos/{args.repo}/issues/comments/{existing[marker]}", "PATCH", body)
            print("Updated " + filename)
        else:
            github_comment(f"repos/{args.repo}/issues/{args.pr}/comments", "POST", body)
            print("Posted " + filename)


if __name__ == "__main__":
    main()

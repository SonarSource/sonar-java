import sys
import unittest
from pathlib import Path
from unittest.mock import patch

import comment_changed_sarif


ROOT = Path(__file__).resolve().parents[1]
SARIF = "java-checks/src/test/files/checks/OctalValuesCheckSample.OctalValuesCheckTest.test.L29.sarif"
MARKER = "<!-- sonar-java-sarif-preview:" + SARIF + " -->"


class CommentChangedSarifTest(unittest.TestCase):

    def run_commenter(self, comments):
        calls = []

        def github_lines(endpoint, query):
            return comments if "/comments?" in endpoint else [SARIF]

        with patch.object(comment_changed_sarif, "github_lines", side_effect=github_lines), \
             patch.object(comment_changed_sarif, "github_comment", side_effect=lambda *args: calls.append(args)), \
             patch.object(sys, "argv", ["comment_changed_sarif.py", "--repo", "SonarSource/sonar-java", "--pr", "1", "--head-root", str(ROOT)]):
            comment_changed_sarif.main()
        return calls

    def test_posts_one_changed_expectation(self):
        calls = self.run_commenter([])
        self.assertEqual(len(calls), 1)
        endpoint, method, body = calls[0]
        self.assertEqual(endpoint, "repos/SonarSource/sonar-java/issues/1/comments")
        self.assertEqual(method, "POST")
        self.assertTrue(body.startswith(MARKER + "\n"))
        self.assertEqual(body.count("#### "), 1)

    def test_updates_existing_comment(self):
        calls = self.run_commenter(["42\t" + MARKER])
        self.assertEqual(len(calls), 1)
        self.assertEqual(calls[0][0], "repos/SonarSource/sonar-java/issues/comments/42")
        self.assertEqual(calls[0][1], "PATCH")


if __name__ == "__main__":
    unittest.main()

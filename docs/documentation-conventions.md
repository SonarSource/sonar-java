---
title: 'Documentation conventions'
description: 'Rules for the frontmatter, index and paths of the Markdown documents in docs.'
---

# Documentation conventions

These rules apply to the Markdown files under `docs/`. They do not apply to the custom rules example project in `docs/java-custom-rules-example/`.

## Frontmatter

Start each document with YAML frontmatter:

```yaml
---
title: '<Document title>'
description: '<One sentence that tells a reader what the document contains.>'
---
```

- Make `title` the same text as the first heading.
- Write `description` as a summary of the content. Do not repeat the title.

## Index

- Link each document from `docs/index.md`.
- Use the document title as the link text.

## Paths

- In a link, use a path relative to the current file.
- In code text, write a repository path from the repository root, for example `java-checks/src/main/java/org/sonar/java/checks/`.
- For a file in another repository, use a GitHub URL.
- Make sure that each path points to a file or directory that exists.

## Style

Apply these rules to the text that you add or change. Do not reformat a document only to apply them.

- Use ASD-STE100 Simplified Technical English.
- Write each paragraph and each list item on one line. Do not hard-wrap.

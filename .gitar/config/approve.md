# Approval criteria

Approve only when Gitar's current whole-PR risk assessment classifies the PR as **Low** under
Gitar's configured risk policy, including organization and repository risk instructions.

Withhold approval for Medium or High risk. Also withhold approval when the risk assessment is
missing, unavailable, unrecognized, or stale for the current PR changes. A clean review, a small
diff, or a PR label alone does not establish Low risk.

Low risk does not bypass Gitar's blocking review findings or any other approval criteria.

## Performance Validation (PVF) requirement

If the PR adds or modifies any rule, frontend, engine, symbolic execution, or other code that can
change reported issues, withhold approval unless a completed PVF run is present on the PR for the
current changes.

Verify completion from a PR comment posted by `hashicorp-vault-sonar-prod` reporting
`Performance Validation complete` (with new/lost issue counts and dashboard link). The comment
must identify the tested commit SHA or plugin build version, and it must match the current PR
head commit. Withhold approval if the PVF comment is missing, still in progress, does not
identify the tested revision, or the tested revision is not the current head, even if the
comment was posted after the latest push.

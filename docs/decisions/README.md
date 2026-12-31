# Architecture decision records

An architecture decision record (ADR) explains one significant technical choice
and the trade-offs behind it. It helps future maintainers understand the original
constraints and decide when to revisit the choice.

Draft an ADR when a change affects package boundaries, persistence, deployment
or another decision that would be costly to reverse. Use the PR description
for routine implementation details. Add a numbered Markdown file in this
directory and review it with the [related PR](../development-workflow.md).
If a later decision replaces it, link the two records and mark the older one
as superseded.

## Suggested template

```markdown
# Title

## Status

Proposed, accepted, rejected or superseded.

## Context

What problem and constraints prompted this decision?

## Decision

What approach did we choose and why?

## Alternatives considered

Which other approaches were viable and why were they set aside?

## Consequences

What improves, what becomes harder and what follow-up is needed?
```

See the [current architecture](../architecture.md) for implemented behavior.

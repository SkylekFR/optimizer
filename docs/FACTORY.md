# How we build

Product owner: the human. Factory: Claude and sub-agents. One story = one branch = one change.

## Flow
1. Story in `docs/BACKLOG.md` has acceptance criteria and is marked `ready`.
2. An agent takes one story, works on branch `story/us-XX-short-name`, and nothing else.
3. Agent commits with tests, pushes the branch, reports what it did and what it could not verify.
4. A separate reviewer agent reads the diff against the criteria and the rules below.
5. Merge to `main` only after the review and, when possible, a green CI run on GitHub.

## Commits
Conventional Commits, checked by the `commit-msg` hook. Run `scripts/setup-hooks.sh` once per clone. Details in `docs/COMMITS.md`. The `commit` skill in `.claude/skills/commit` does it for agents.

## Definition of done
- Every acceptance criterion has a test, using hand-written fakes (no mocking library).
- Domain code returns `Result<T, DomainError>`; it never throws for expected failures.
- Clean architecture: `domain` knows nothing about Android, iOS, SQL or HTTP. Use cases are small classes with one `invoke`. Depend on interfaces, inject them (SOLID).
- No product name in code, packages, ids or comments. French texts live in resource keys, not in code.
- No names, free text or personal data leave the phone. Custom task names stay local.
- Unverified code is labelled as unverified in the report. Never claim a test passed if it was not run.

## Known limit
The agent workspace cannot download Gradle dependencies, so agents cannot compile or run tests. Until CI runs on GitHub, the human runs `./gradlew :shared:allTests` and reports failures.

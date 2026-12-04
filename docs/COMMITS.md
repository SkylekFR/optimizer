# Commit convention

We use [Conventional Commits](https://www.conventionalcommits.org/). A `commit-msg` hook checks the subject line.

```
type(scope): subject

Optional body: what and why, not how.

Refs: US-01
```

## Types
- `feat` new behaviour for the user
- `fix` bug fix
- `refactor` code change with no behaviour change
- `test` tests only
- `docs` documentation, backlog
- `build` Gradle, dependencies
- `ci` GitHub Actions
- `perf`, `style`, `chore`, `revert` as usual

## Scopes
`domain`, `data`, `shared`, `android`, `ios`, `docs`, `ci`, `build`. Use the story's area, not the story id.

## Rules
- Subject: imperative, lower case, no final period, 72 characters at most.
- Breaking change: `!` after the scope, and a `BREAKING CHANGE:` line in the footer.
- Every story commit has a `Refs: US-XX` footer.
- One story, one branch (`story/us-XX-short-name`). Squash on merge, keep the Conventional subject.
- Agents add the `Co-Authored-By` and `Claude-Session` trailers after `Refs:`.
- The product name never appears in a commit message.

## Setup
Run `scripts/setup-hooks.sh` once per clone. CI will repeat the check on pull requests.

---
name: commit
description: Write a Conventional Commits message for this repo and commit staged changes. Use when committing or squashing a story branch.
---

# Commit with Conventional Commits

Follow `docs/COMMITS.md`.

1. Run `git status` and `git diff --staged`. If nothing is staged, stage only the files of the current story. Never commit secrets or build output.
2. Pick the type from the change itself (`feat`, `fix`, `refactor`, `test`, `docs`, `build`, `ci`, `chore`). Pick the scope from `domain`, `data`, `shared`, `android`, `ios`, `docs`, `ci`, `build`.
3. Write the subject: imperative, lower case, no final period, 72 characters at most. No product name.
4. Body only if the why is not obvious. Footer: `Refs: US-XX` for the story.
5. Add the trailers required by the session (`Co-Authored-By`, `Claude-Session`) after the `Refs:` line.
6. Commit. If the `commit-msg` hook rejects it, fix the message; do not bypass the hook with `--no-verify`.
7. Report the commit subject and anything you could not verify (for example, tests not run).

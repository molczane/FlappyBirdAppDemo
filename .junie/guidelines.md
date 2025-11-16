# Working with the Tasks Checklist

These guidelines explain how to use and maintain `docs/tasks.md` during development.

## 1. Marking Progress
- Each task has a checkbox. Change `[ ]` to `[x]` when the task is completed.
- Only mark a task `[x]` after verifying its acceptance criteria per the linked requirement(s).

## 2. Keeping Links Intact
- Every task references a Plan item (P#) and one or more Requirements (R#).
- When editing or adding tasks, always include both references, e.g., `(P6 • R2)`.

## 3. Adding Tasks
- Keep existing phases as-is (do not remove or rename phases).
- You may append new tasks to the most relevant phase when needed.
- For any new task, ensure it:
  - States the concrete action to perform.
  - Links to the correct Plan item(s) and Requirement(s).
  - Matches the formatting and numbering style of surrounding tasks.

## 4. Modifying Tasks
- If scope changes, prefer adding a follow-up task rather than rewriting history.
- If a task must be clarified, update its text but preserve the intent and links.

## 5. Consistency & Style
- Keep wording action-oriented and specific (what to do, where, how it’s verified).
- Use the same terminology as in `docs/plan.md` and `docs/requirements.md`.

## 6. Verification
- Before checking off a task, confirm that:
  - The linked requirement(s) acceptance criteria are satisfied in the running app.
  - Any related UI/UX expectations (readability, accessibility basics) are met.
  - Regressions were not introduced (quick smoke test where applicable).

## 7. Cross-Platform Focus
- Prioritize wasmJs web target for demos, then verify Android and iOS smoke tests.
- If a platform-specific deviation is required, note it in the task description.

---
name: project-orchestrator
description: Drive the full SA → Archi → SD → PG → QA delivery pipeline from a single Scenario ID. Manages phase gates, passes deliverable paths between sub-agents, and handles QA failure retry loops (max 2 retries). Use when user asks to run the full project workflow for a given scenario.
---

# Project Orchestrator

Run this workflow to coordinate the complete delivery pipeline end-to-end from a Scenario ID.

## Inputs

- `scenario_id`: The scenario identifier provided by the user (e.g. `SCN-LIB-001`).
- `docs/scenarios/{scenario_id}.md`: Corresponding scenario document.
- `docs/figma/`: Figma design reference folder (consumed by SA).

## Workflow

### Phase 1 — SA: Requirements Analysis

1. Verify `docs/scenarios/{scenario_id}.md` exists. If missing, stop and report the missing file to the user.
2. Invoke SA role with:
   - Input: `docs/scenarios/{scenario_id}.md` + `docs/figma/` folder path.
   - Expected output: `docs/requirements/{req_id}.md` containing FR, NFR, and AC.
3. **Gate-1**: Confirm `docs/requirements/{req_id}.md` exists and contains at least one UI-alignment FR with a Given/When/Then AC.
   - If gate fails: report the gap to the user and stop.

### Phase 2 — Archi: Architecture Design

1. Invoke Archi role with:
   - Input: `docs/requirements/{req_id}.md`.
   - Expected output: `docs/architecture/ARCH-{arch_id}.md` (C4 diagram or equivalent + NFR strategy).
2. **Gate-2**: Confirm `docs/architecture/ARCH-{arch_id}.md` exists.
   - If gate fails: report the gap to the user and stop.

### Phase 3 — SD: System Design

1. Invoke SD role with:
   - Input: `docs/requirements/{req_id}.md` + `docs/architecture/ARCH-{arch_id}.md`.
   - Expected outputs:
     - `docs/openapi.yaml`
     - `docs/schema/*.md` (one file per table)
     - `docs/api/{api_id}_{name}.md` (one file per API)
2. **Gate-3**: Confirm all three output types exist.
   - If gate fails: report the missing deliverables and stop.

### Phase 4 — PG: Task Planning and Implementation

1. Invoke PG role with:
   - Input: `docs/openapi.yaml` + `docs/schema/*.md` + `docs/api/*.md`.
   - PG internally executes: BE (Gate-A → Gate-B) → FE (Gate-C) → Integration (Gate-D).
   - Expected outputs: `docs/tasks/{task_id}_{task_name}.md`, `apps/api/**`, `apps/web/**`.
2. **Gate-4**: Confirm PG Gate-D passed (all Maven and frontend checks green, no errors).
   - If gate fails: report blocker details and stop.

### Phase 5 — QA: Acceptance Testing

1. Invoke QA role with:
   - Input: `docs/requirements/{req_id}.md` + running services (API `:8080`, Web `:5173`).
   - Expected outputs: `apps/web/**/e2e/*.spec.ts` + `docs/qa-report.md`.
2. **Gate-5**: Confirm Playwright E2E all passed and `docs/qa-report.md` states PASS.
   - If gate passes: go to **Phase 6 (Done)**.
   - If gate fails: go to **Phase 5R (Retry)**.

### Phase 5R — QA Failure Retry Loop

Maintain a `retry_count` starting at 0.

1. Increment `retry_count`.
2. If `retry_count > 2`:
   - Create `docs/tasks/{task_id}-blocked.md` with:
     - Failure reason from QA report.
     - List of all remediation attempts tried.
     - Request for human intervention.
   - Stop and notify the user.
3. Pass QA failure details to PG with a clear fix request.
4. Re-execute Phase 4 (PG fixes) → Phase 5 (QA re-runs).

### Phase 6 — Done

Announce pipeline completion. Print the following deliverable status table:

| Phase | Deliverable | Status |
|-------|-------------|--------|
| SA | `docs/requirements/{req_id}.md` | ✓ |
| Archi | `docs/architecture/ARCH-{arch_id}.md` | ✓ |
| SD | `docs/openapi.yaml` | ✓ |
| SD | `docs/schema/*.md` | ✓ |
| SD | `docs/api/*.md` | ✓ |
| PG | `docs/tasks/{task_id}_{task_name}.md` | ✓ |
| PG | `apps/api/**` | ✓ |
| PG | `apps/web/**` | ✓ |
| QA | `apps/web/**/e2e/*.spec.ts` | ✓ |
| QA | `docs/qa-report.md` | ✓ PASS |

## Execution Rules

- **Never** produce content on behalf of a sub-role. Orchestrator only drives and validates.
- Each gate must verify file existence before proceeding. A missing file = gate not passed.
- Always pass explicit file paths when invoking sub-roles. Do not let sub-roles guess their inputs.
- Do not modify SA / Archi / SD deliverables unless the user explicitly requests it with a stated reason.
- `retry_count` resets to 0 at the start of each new pipeline run.
- This skill is self-contained and does NOT depend on any `.codex/agents/*.toml` file for its logic.

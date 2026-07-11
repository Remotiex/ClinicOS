# ClinicOS — project rules for Claude

This is a JHipster (Spring Boot + React) monolith. Backend package: `com.remotiex.clinicos`;
frontend: `src/main/webapp/app` (React 19 / Redux Toolkit / react-router 7). Entities and
relationships are generated from `ClinicOS.jdl` and **regeneration overwrites all generated files,
both backend and frontend.**

## Hard rule: never edit generated files — use the "Ex" extension pattern

When adding any custom backend code (new REST API, service, business logic, or a query not
present in a generated repository), do **not** modify generated classes (`domain/*`,
`repository/XxxRepository`, `service/XxxService`, `service/XxxQueryService`,
`web/rest/XxxResource`, mappers/DTOs). They get overwritten on entity regeneration.

Instead create **new** files, suffixed **`Ex`** (external), named after their generated sibling
(types with no counterpart still get `Ex`, e.g. `AppointmentQueryRepository` →
`AppointmentQueryRepositoryEx`):

**Backend** — do not edit `domain/*`, `repository/XxxRepository`, `service/XxxService`,
`service/XxxQueryService`, `web/rest/XxxResource`, mappers/DTOs.
- `Ex` files in an `ex` sub-package of the layer (`repository.ex`, `service.ex`, `web.rest.ex`):
  `BookingRepositoryEx`, `BookingServiceEx`, `BookingResourceEx`.
- Custom controllers use base path `/api/ex/...`; keep custom logic out of `domain/` entities.

**Frontend** — do not edit `app/entities/<entity>/*`, the generated aggregators
(`app/entities/routes.tsx`, `reducers.ts`, `menu.tsx`), or `app/shared/model/*.model.ts`.
- Put all custom code under `app/ex/`; name components/types `...Ex` and files `.ex.tsx` / `.ex.ts`
  (e.g. `app/ex/booking/booking.ex.tsx` → `BookingEx`, `booking.model.ex.ts` → `IBookingEx`).
- Custom API calls hit `/api/ex/...`. Wire via `app/ex/routes.tsx` + `app/ex/reducers.ts`; the ONLY
  generated-file edits allowed are two one-time wiring lines in `app/routes.tsx` and
  `app/shared/reducers/index.ts`.

Full procedure, templates, and the regeneration workflow: **skill `jhipster-ex-extensions`**
(`.claude/skills/jhipster-ex-extensions/SKILL.md`). Load it before writing backend or frontend code.

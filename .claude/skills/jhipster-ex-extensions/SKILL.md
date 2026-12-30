---
name: jhipster-ex-extensions
description: How to add custom code to this JHipster app WITHOUT editing generated files (which get overwritten on entity regeneration) — covers BOTH the Spring Boot backend (REST APIs, services, custom queries) and the React/Redux frontend (pages, routes, reducers, API calls, models). Use whenever writing any hand-written backend or frontend code, or when the user mentions JHipster regeneration overwriting changes. Enforces the mandatory "Ex" (external) naming convention.
---

# JHipster "Ex" Extension Pattern

JHipster **overwrites** its generated files every time entities/relationships are regenerated
from the JDL. Any hand-written change inside a generated file is lost. This skill defines the
one safe way to add custom code in this repo.

Stack: Spring Boot backend (`com.remotiex.clinicos`) + React 19 / Redux Toolkit / react-router 7
frontend (`src/main/webapp/app`). JDL source of truth: `ClinicOS.jdl` (repo root). The same rule
applies to both tiers — this skill has a **Backend** and a **Frontend** section.

# Backend (Spring Boot)

## The one rule: never edit generated files

Do **not** add fields, methods, queries, or endpoints to any JHipster-generated class:
`domain/Xxx.java`, `repository/XxxRepository.java`, `service/XxxService.java`,
`service/XxxQueryService.java`, `web/rest/XxxResource.java`, mappers, DTOs, criteria.

All custom code goes into **new files that JHipster never touches**.

## Mandatory naming convention: `Ex` suffix

Every custom file is named after the generated file it extends/parallels, with the suffix
**`Ex`** (for *external* / *extension*). The class name and file name both get `Ex`.

| Layer            | Generated file            | Your custom file (`Ex`)      |
| ---------------- | ------------------------- | ---------------------------- |
| REST controller  | `BookingResource`         | `BookingResourceEx`          |
| Service          | `BookingService`          | `BookingServiceEx`           |
| Query service    | `BookingQueryService`     | `BookingQueryServiceEx`      |
| Repository       | `BookingRepository`       | `BookingRepositoryEx`        |
| A brand-new type | `BookingQueryRepository`  | `BookingQueryRepositoryEx`   |

Even for a type that has **no** generated counterpart, still append `Ex` (e.g. a new
`AppointmentQueryRepository` is created as `AppointmentQueryRepositoryEx`). The `Ex` suffix is
what marks a file as "hand-written, safe from regeneration" — it is never optional.

## Where the files live

Put `Ex` files in an `ex` sub-package of the matching layer, so generated vs. custom is obvious
in the IDE and in every `git diff`:

```
com.remotiex.clinicos.web.rest.ex.BookingResourceEx
com.remotiex.clinicos.service.ex.BookingServiceEx
com.remotiex.clinicos.repository.ex.BookingRepositoryEx
```

## How to build the described flow (new API → service → business logic → persist/query)

### 1. Custom REST endpoint — new controller, new base path
Never touch `BookingResource`. Give the `Ex` controller its own path so it can't collide with
generated CRUD routes.

```java
package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.BookingServiceEx;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ex/bookings") // distinct from generated /api/bookings
public class BookingResourceEx {

    private final BookingServiceEx bookingServiceEx;

    public BookingResourceEx(BookingServiceEx bookingServiceEx) {
        this.bookingServiceEx = bookingServiceEx;
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<Booking> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(bookingServiceEx.confirm(id));
    }
}
```

A path that must work without signing in, or a new `/api/admin/ex/...` path for a role other than
`ROLE_ADMIN`, needs a rule in `config/ex/SecurityConfigurationEx`. Never add it to `SecurityConfiguration`.

### 2. Business logic — new service
```java
package com.remotiex.clinicos.service.ex;

@Service
@Transactional
public class BookingServiceEx {

    private final BookingRepositoryEx bookingRepositoryEx;

    public BookingServiceEx(BookingRepositoryEx bookingRepositoryEx) {
        this.bookingRepositoryEx = bookingRepositoryEx;
    }

    public Booking confirm(Long id) {
        // custom business logic here
        ...
    }
}
```

### 3. Custom query — separate repository for the SAME entity
Spring Data allows multiple repositories per entity, so you never have to add `@Query` methods
to the generated repository. Extend `JpaRepository` for the same entity in an `Ex` repository:

```java
package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.Booking;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepositoryEx extends JpaRepository<Booking, Long> {

    @Query("select b from Booking b where b.clinic.id = :clinicId and b.status = 'CONFIRMED'")
    List<Booking> findConfirmedByClinic(@Param("clinicId") Long clinicId);
}
```

For queries too dynamic for `@Query`, create an `Ex` class that injects `EntityManager` and uses
the Criteria API / JPQL / native SQL — still suffixed `Ex`.

## Keep entities logic-free

Do not plan to add helper methods or computed fields to `domain/*.java` — they get wiped on
regeneration. Put derived/computed logic in an `Ex` service instead. This makes relationship
regeneration a non-event: it has none of your code to destroy.

## Regeneration workflow (safe by construction)

1. Make all schema/relationship changes in `ClinicOS.jdl` (the single source of truth), never by
   hand-editing entities.
2. **New entity? Add its name to the lists in `.yo-resolve` before regenerating.** JHipster has no option to skip
   REST resources, so without this it creates an endpoint that any signed-in user can read and write.
3. Regenerate (`jhipster jdl ClinicOS.jdl`).
4. Run `scripts/check-regeneration.sh`. It regenerates again in a temporary copy and fails if a hand-edited file
   would change, a removed file would return, or a new `*Resource.java` would appear.
5. Review `git diff`: only generated files change; every `*Ex` file in `ex` packages is untouched.
6. Accept the generated diff wholesale — no custom code to reconcile.

# Frontend (React / Redux Toolkit / react-router)

The client tier has the **exact same problem**: JHipster regenerates the per-entity UI and the
aggregator files that wire it together, wiping any hand edits.

## Generated files — never hand-edit
- `app/entities/<entity>/*` — `<entity>.tsx` (list), `<entity>-detail.tsx`, `<entity>-update.tsx`,
  `<entity>-delete-dialog.tsx`, `<entity>.reducer.ts`, `index.tsx`, specs.
- Aggregators regenerated on every entity change: `app/entities/routes.tsx`,
  `app/entities/reducers.ts`, `app/entities/menu.tsx`.
- `app/shared/model/<entity>.model.ts` (the `IXxx` interfaces).

## Custom code home: `app/ex/`
Put ALL custom frontend code under a single top-level folder JHipster never generates:

```
app/ex/
  routes.tsx                     // ExRoutes — your own route aggregator (no needles)
  reducers.ts                    // exReducers — your own reducer map
  booking/
    booking.ex.tsx               // component BookingEx (custom page)
    booking.reducer.ex.ts        // custom slice, hits /api/ex/bookings
  model/
    booking.model.ex.ts          // IBookingEx extends IBooking
```

Console pages: `app/ex/clinics/`, with the shared pieces of `app/ex/ui/` (`PageHeaderEx`, `DataTableEx`, `LoadingEx`,
`useFetchEx`, `useFormatEx`). Add the page to `app/ex/routes.tsx` and to the menu in
`app/ex/console/console-layout.ex.tsx`. Load clinic data with `useFetchEx`, not a reducer: the store logs its actions
in development.

## Naming convention (same `Ex` rule, FE spelling)
The mandated `Ex` suffix maps to frontend idiom as: **component/const/type name gets `Ex`**, and the
**filename gets `.ex` before its extension**, mirroring the generated sibling.

| Generated                    | Custom (`Ex`)                       |
| ---------------------------- | ----------------------------------- |
| `booking.tsx` → `Booking`    | `booking.ex.tsx` → `BookingEx`      |
| `booking.reducer.ts`         | `booking.reducer.ex.ts`             |
| `booking.model.ts`→`IBooking`| `booking.model.ex.ts` → `IBookingEx`|
| a brand-new page `Scheduler` | `scheduler.ex.tsx` → `SchedulerEx`  |

### Extend a regenerated model instead of editing it
```ts
// app/ex/model/booking.model.ex.ts
import { IBooking } from 'app/shared/model/booking.model';

export interface IBookingEx extends IBooking {
  computedTotal?: number; // extra fields returned by the /api/ex endpoint
}
```

### Custom API call — own reducer, own `/api/ex/...` url
Mirror the generated `createAsyncThunk` / `createEntitySlice` pattern, but in the `.ex` file and
pointed at the backend `Ex` controller path:

```ts
// app/ex/booking/booking.reducer.ex.ts
import { createAsyncThunk } from '@reduxjs/toolkit';
import axios from 'axios';
import { serializeAxiosError } from 'app/shared/reducers/reducer.utils';
import { IBookingEx } from 'app/ex/model/booking.model.ex';

const apiUrl = 'api/ex/bookings';

export const confirmBooking = createAsyncThunk(
  'bookingEx/confirm',
  async (id: number) => axios.post<IBookingEx>(`${apiUrl}/${id}/confirm`),
  { serializeError: serializeAxiosError },
);
// ...build a createSlice named 'bookingEx' and export its reducer
```

### Your own aggregators (no needles, fully yours)
```tsx
// app/ex/routes.tsx
import React from 'react';
import { Route } from 'react-router';
import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';
import BookingEx from 'app/ex/booking/booking.ex';

export default () => (
  <ErrorBoundaryRoutes>
    <Route path="bookings/*" element={<BookingEx />} />
  </ErrorBoundaryRoutes>
);
```
```ts
// app/ex/reducers.ts
import bookingEx from 'app/ex/booking/booking.reducer.ex';
export default { bookingEx };
```

## Wiring: exactly TWO one-time edits to generated files
`app/routes.tsx` and `app/shared/reducers/index.ts` are generated but are **not touched by entity
regeneration** (only by a full app re-gen, which is rare). Add one line to each, once:

1. Mount custom routes in `app/routes.tsx` (inside the authenticated area):
   ```tsx
   import ExRoutes from 'app/ex/routes';
   // ...
   <Route path="ex/*" element={
     <PrivateRoute hasAnyAuthorities={STAFF_AUTHORITIES}><ExRoutes /></PrivateRoute>
   } />
   ```
2. Register custom reducers in `app/shared/reducers/index.ts`:
   ```ts
   import exReducers from 'app/ex/reducers';
   const rootReducer: ReducersMapObject = {
     /* ...existing... */
     ...exReducers,
     ...entitiesReducers,
   };
   ```

If a rare full app re-gen ever reverts these, just re-add the two lines. Do **not** try to wire
custom routes/reducers through the generated `app/entities/*` aggregators — those are rewritten
every entity regeneration.

Custom pages live under the `/ex/...` URL prefix. For navigation, add links from within your own
`Ex` pages, or a custom menu component you render yourself — don't edit generated `menu.tsx` or the
generated header. Custom i18n goes in new files (e.g. `i18n/<lang>/ex.json`), never in generated
entity translation files.

# Shared

## Escape hatch (rare)

If you are truly forced to modify a generated file, add its path to a `.yo-resolve` file at the
repo root marked `skip` so regeneration won't overwrite it — but know that file then stops
receiving relationship/field updates. Prefer the `Ex` pattern in almost all cases.

## Checklist before writing any code

Backend:
- [ ] Am I about to edit a generated file? → Stop. Create an `Ex` file instead.
- [ ] Is the new file named `<GeneratedName>Ex` (or `<NewName>Ex`) in the `ex` sub-package?
- [ ] Does a custom controller use a distinct base path (`/api/ex/...`)?
- [ ] Is all custom logic outside `domain/` entities?

Frontend:
- [ ] Is the custom code under `app/ex/`, not in `app/entities/<entity>/`?
- [ ] Is the component/type named `...Ex` and the file `.ex.tsx` / `.ex.ts`?
- [ ] Are custom API calls pointed at `/api/ex/...`?
- [ ] Did I avoid editing generated aggregators (`entities/routes.tsx`, `entities/reducers.ts`,
      `entities/menu.tsx`) and models — using `app/ex/routes.tsx` + `app/ex/reducers.ts` instead?
- [ ] Are the only generated-file edits the two one-time wiring lines in `app/routes.tsx` and
      `app/shared/reducers/index.ts`?

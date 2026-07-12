import clinicsAdminEx from 'app/ex/clinics-admin/clinics-admin.reducer.ex';
import clinicOverviewEx from 'app/ex/clinics-admin/clinic-overview.reducer.ex';

/**
 * Custom ("Ex") reducer map — fully owned by us, never regenerated. Spread into the root reducer
 * via the single wiring line in app/shared/reducers/index.ts.
 */
const exReducers = {
  clinicsAdminEx,
  clinicOverviewEx,
};

export default exReducers;

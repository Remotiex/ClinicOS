import { hasAnyAuthority } from 'app/shared/auth/private-route';
import { Authority } from 'app/shared/jhipster/constants';

/** Roles of the Clinic OS team. Same names as StaffRoleEx on the server, which does the enforcing. */
export const STAFF_ROLES = ['ADMIN', 'OPS', 'MANAGEMENT'] as const;
export type StaffRole = (typeof STAFF_ROLES)[number];

export const STAFF_AUTHORITIES: string[] = [Authority.ADMIN, 'ROLE_OPS', 'ROLE_MANAGEMENT'];

/** Held by an account that still has its temporary password. */
const PENDING_AUTHORITIES = STAFF_ROLES.map(role => `ROLE_${role}_PENDING`);

export const isStaff = (authorities: string[]) => hasAnyAuthority(authorities, STAFF_AUTHORITIES);
export const mustChoosePassword = (authorities: string[]) => hasAnyAuthority(authorities, PENDING_AUTHORITIES);

/** Operations and admins: problems, messages, the audit log and support actions. Management only looks at clinics. */
export const SUPPORT_AUTHORITIES: string[] = [Authority.ADMIN, 'ROLE_OPS'];
export const canSupport = (authorities: string[]) => hasAnyAuthority(authorities, SUPPORT_AUTHORITIES);

/** Management and admins: growth, usage and revenue over all clinics. */
export const DASHBOARD_AUTHORITIES: string[] = [Authority.ADMIN, 'ROLE_MANAGEMENT'];
export const canSeeDashboard = (authorities: string[]) => hasAnyAuthority(authorities, DASHBOARD_AUTHORITIES);

/** Where staff land after signing in: operations start from the problems, management from the dashboard. */
export const startPage = (authorities: string[]) => {
  if (hasAnyAuthority(authorities, ['ROLE_OPS'])) {
    return '/ex/admin/attention';
  }
  return hasAnyAuthority(authorities, ['ROLE_MANAGEMENT']) ? '/ex/admin/dashboard' : '/ex/admin/clinics';
};

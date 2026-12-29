import { hasAnyAuthority } from 'app/shared/auth/private-route';
import { Authority } from 'app/shared/jhipster/constants';

/** Roles of the ClinicOS team. Same names as StaffRoleEx on the server, which does the enforcing. */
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

/** Where staff land after signing in: operations start from the problems, everyone else from the clinics. */
export const startPage = (authorities: string[]) =>
  hasAnyAuthority(authorities, ['ROLE_OPS']) ? '/ex/admin/attention' : '/ex/admin/clinics';

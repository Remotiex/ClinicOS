import { ConfirmationMode } from 'app/shared/model/enumerations/confirmation-mode.model';
import { QueuePolicy } from 'app/shared/model/enumerations/queue-policy.model';

/**
 * Row returned by GET /api/admin/ex/clinics — one onboarded clinic plus its OWNER's identity.
 * Mirrors the backend record AdminClinicRowEx.
 */
export interface IAdminClinicRowEx {
  clinicId: number;
  name: string;
  slug: string;
  specialty?: string | null;
  address?: string | null;
  confirmationMode?: keyof typeof ConfirmationMode | null;
  queuePolicy?: keyof typeof QueuePolicy | null;
  ownerFullName?: string | null;
  ownerPhone?: string | null;
}

import { ConfirmationMode } from 'app/shared/model/enumerations/confirmation-mode.model';
import { FirstVisitFeeScope } from 'app/shared/model/enumerations/first-visit-fee-scope.model';
import { QueuePolicy } from 'app/shared/model/enumerations/queue-policy.model';

export interface IClinic {
  id?: number;
  name?: string;
  slug?: string;
  specialty?: string | null;
  address?: string | null;
  phone?: string | null;
  whatsappNumber?: string | null;
  confirmationMode?: keyof typeof ConfirmationMode;
  queuePolicy?: keyof typeof QueuePolicy;
  firstVisitFeeScope?: keyof typeof FirstVisitFeeScope;
  pendingTtlMinutes?: number | null;
  noShowAutoHours?: number | null;
}

export const defaultValue: Readonly<IClinic> = {};

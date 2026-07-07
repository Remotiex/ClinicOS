import { IClinic } from 'app/shared/model/clinic.model';
import { ComplaintStatus } from 'app/shared/model/enumerations/complaint-status.model';
import { ILedgerTransaction } from 'app/shared/model/ledger-transaction.model';
import { IReceipt } from 'app/shared/model/receipt.model';
import { IUserProfile } from 'app/shared/model/user-profile.model';

export interface IPaymentComplaint {
  id?: number;
  claimedAmount?: number;
  note?: string | null;
  status?: keyof typeof ComplaintStatus;
  clinic?: IClinic;
  receipt?: IReceipt;
  resolvedBy?: IUserProfile | null;
  resolutionTransaction?: ILedgerTransaction | null;
}

export const defaultValue: Readonly<IPaymentComplaint> = {};

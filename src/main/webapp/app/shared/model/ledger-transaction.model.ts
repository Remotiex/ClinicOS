import dayjs from 'dayjs';

import { IBooking } from 'app/shared/model/booking.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { TransactionKind } from 'app/shared/model/enumerations/transaction-kind.model';
import { IShiftInstance } from 'app/shared/model/shift-instance.model';
import { IUserProfile } from 'app/shared/model/user-profile.model';

export interface ILedgerTransaction {
  id?: number;
  kind?: keyof typeof TransactionKind;
  overrideReason?: string | null;
  at?: dayjs.Dayjs;
  clientId?: string | null;
  clinic?: IClinic;
  booking?: IBooking | null;
  shiftInstance?: IShiftInstance | null;
  reversesTransaction?: ILedgerTransaction | null;
  createdBy?: IUserProfile | null;
}

export const defaultValue: Readonly<ILedgerTransaction> = {};

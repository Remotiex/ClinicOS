import { IBooking } from 'app/shared/model/booking.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { PaymentMethod } from 'app/shared/model/enumerations/payment-method.model';
import { ILedgerTransaction } from 'app/shared/model/ledger-transaction.model';
import { IUserProfile } from 'app/shared/model/user-profile.model';

export interface IPayment {
  id?: number;
  method?: keyof typeof PaymentMethod;
  amount?: number;
  screenshotUrl?: string | null;
  clientId?: string | null;
  clinic?: IClinic;
  booking?: IBooking;
  transaction?: ILedgerTransaction | null;
  verifiedBy?: IUserProfile | null;
}

export const defaultValue: Readonly<IPayment> = {};

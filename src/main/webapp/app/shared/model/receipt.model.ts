import dayjs from 'dayjs';

import { IClinicMessage } from 'app/shared/model/clinic-message.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { ReceiptDelivery } from 'app/shared/model/enumerations/receipt-delivery.model';
import { IPayment } from 'app/shared/model/payment.model';

export interface IReceipt {
  id?: number;
  receiptNo?: number;
  version?: number;
  amount?: number;
  linesJson?: string | null;
  publicToken?: string;
  delivery?: keyof typeof ReceiptDelivery;
  deliveredAt?: dayjs.Dayjs | null;
  clinic?: IClinic;
  payment?: IPayment;
  supersedesReceipt?: IReceipt | null;
  message?: IClinicMessage | null;
}

export const defaultValue: Readonly<IReceipt> = {};

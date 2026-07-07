import { IBooking } from 'app/shared/model/booking.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { MessageChannel } from 'app/shared/model/enumerations/message-channel.model';
import { MessageStatus } from 'app/shared/model/enumerations/message-status.model';

export interface IClinicMessage {
  id?: number;
  channel?: keyof typeof MessageChannel;
  purpose?: string;
  toPhone?: string;
  templateKey?: string | null;
  paramsJson?: string | null;
  status?: keyof typeof MessageStatus;
  cost?: number;
  clinic?: IClinic;
  booking?: IBooking | null;
}

export const defaultValue: Readonly<IClinicMessage> = {};

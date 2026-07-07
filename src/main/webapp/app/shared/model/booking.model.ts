import dayjs from 'dayjs';

import { IClinicPolicy } from 'app/shared/model/clinic-policy.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { BookingSource } from 'app/shared/model/enumerations/booking-source.model';
import { BookingState } from 'app/shared/model/enumerations/booking-state.model';
import { IPatientAccount } from 'app/shared/model/patient-account.model';
import { IPatientProfile } from 'app/shared/model/patient-profile.model';
import { IServiceItem } from 'app/shared/model/service-item.model';
import { IShiftInstance } from 'app/shared/model/shift-instance.model';

export interface IBooking {
  id?: number;
  state?: keyof typeof BookingState;
  queueNumber?: number | null;
  queuePosition?: number | null;
  source?: keyof typeof BookingSource;
  isOverbook?: boolean;
  isSkipped?: boolean | null;
  cancellationReason?: string | null;
  expiresAt?: dayjs.Dayjs | null;
  clientId?: string | null;
  clinic?: IClinic;
  shiftInstance?: IShiftInstance;
  profile?: IPatientProfile;
  account?: IPatientAccount;
  visitTypeService?: IServiceItem | null;
  parentBooking?: IBooking | null;
  policyVersion?: IClinicPolicy | null;
}

export const defaultValue: Readonly<IBooking> = {
  isOverbook: false,
  isSkipped: false,
};

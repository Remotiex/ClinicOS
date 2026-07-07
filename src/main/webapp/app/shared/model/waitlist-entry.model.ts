import dayjs from 'dayjs';

import { IClinic } from 'app/shared/model/clinic.model';
import { WaitlistStatus } from 'app/shared/model/enumerations/waitlist-status.model';
import { IPatientProfile } from 'app/shared/model/patient-profile.model';
import { IShiftInstance } from 'app/shared/model/shift-instance.model';

export interface IWaitlistEntry {
  id?: number;
  position?: number;
  status?: keyof typeof WaitlistStatus;
  offerExpiresAt?: dayjs.Dayjs | null;
  clinic?: IClinic;
  shiftInstance?: IShiftInstance;
  profile?: IPatientProfile;
}

export const defaultValue: Readonly<IWaitlistEntry> = {};

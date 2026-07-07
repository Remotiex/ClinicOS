import dayjs from 'dayjs';

import { IExternalLocation } from 'app/shared/model/external-location.model';
import { IUserProfile } from 'app/shared/model/user-profile.model';

export interface IOperation {
  id?: number;
  startsAt?: dayjs.Dayjs;
  durationMin?: number | null;
  operationType?: string | null;
  patientName?: string | null;
  fee?: number | null;
  notes?: string | null;
  clientId?: string | null;
  ownerProfile?: IUserProfile;
  location?: IExternalLocation;
}

export const defaultValue: Readonly<IOperation> = {};

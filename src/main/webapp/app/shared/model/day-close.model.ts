import dayjs from 'dayjs';

import { IClinic } from 'app/shared/model/clinic.model';
import { IUserProfile } from 'app/shared/model/user-profile.model';

export interface IDayClose {
  id?: number;
  date?: dayjs.Dayjs;
  expectedCash?: number;
  countedCash?: number;
  discrepancy?: number;
  note?: string | null;
  clinic?: IClinic;
  closedBy?: IUserProfile | null;
}

export const defaultValue: Readonly<IDayClose> = {};

import dayjs from 'dayjs';

import { IClinicMember } from 'app/shared/model/clinic-member.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { ShiftStatus } from 'app/shared/model/enumerations/shift-status.model';
import { IShiftTemplate } from 'app/shared/model/shift-template.model';

export interface IShiftInstance {
  id?: number;
  date?: dayjs.Dayjs;
  startTime?: string;
  endTime?: string;
  capacity?: number;
  status?: keyof typeof ShiftStatus;
  nextQueueNumber?: number;
  clinic?: IClinic;
  template?: IShiftTemplate | null;
  doctorMember?: IClinicMember;
  substituteMember?: IClinicMember | null;
}

export const defaultValue: Readonly<IShiftInstance> = {};

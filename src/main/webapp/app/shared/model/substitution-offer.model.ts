import dayjs from 'dayjs';

import { IBooking } from 'app/shared/model/booking.model';
import { IClinicMember } from 'app/shared/model/clinic-member.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { SubstitutionResponse } from 'app/shared/model/enumerations/substitution-response.model';
import { IShiftInstance } from 'app/shared/model/shift-instance.model';

export interface ISubstitutionOffer {
  id?: number;
  priceDelta?: number | null;
  response?: keyof typeof SubstitutionResponse;
  respondedAt?: dayjs.Dayjs | null;
  clinic?: IClinic;
  booking?: IBooking;
  shiftInstance?: IShiftInstance;
  substituteMember?: IClinicMember;
}

export const defaultValue: Readonly<ISubstitutionOffer> = {};

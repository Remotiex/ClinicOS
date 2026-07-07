import { IClinicMember } from 'app/shared/model/clinic-member.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { BookingMode } from 'app/shared/model/enumerations/booking-mode.model';

export interface IShiftTemplate {
  id?: number;
  weekday?: number;
  startTime?: string;
  endTime?: string;
  capacity?: number;
  bookingMode?: keyof typeof BookingMode;
  active?: boolean;
  clinic?: IClinic;
  doctorMember?: IClinicMember;
}

export const defaultValue: Readonly<IShiftTemplate> = {
  active: false,
};

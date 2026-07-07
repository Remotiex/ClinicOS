import dayjs from 'dayjs';

import { IBooking } from 'app/shared/model/booking.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { ActorKind } from 'app/shared/model/enumerations/actor-kind.model';
import { BookingState } from 'app/shared/model/enumerations/booking-state.model';
import { IUserProfile } from 'app/shared/model/user-profile.model';

export interface IBookingEvent {
  id?: number;
  fromState?: keyof typeof BookingState | null;
  toState?: keyof typeof BookingState;
  actorKind?: keyof typeof ActorKind;
  reason?: string | null;
  meta?: string | null;
  at?: dayjs.Dayjs;
  clinic?: IClinic;
  booking?: IBooking;
  actorUser?: IUserProfile | null;
}

export const defaultValue: Readonly<IBookingEvent> = {};

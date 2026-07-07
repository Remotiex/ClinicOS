import { IBooking } from 'app/shared/model/booking.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { IServiceItem } from 'app/shared/model/service-item.model';
import { IUserProfile } from 'app/shared/model/user-profile.model';

export interface IBookingLine {
  id?: number;
  priceAtTime?: number;
  discount?: number | null;
  discountReason?: string | null;
  clientId?: string | null;
  clinic?: IClinic;
  booking?: IBooking;
  serviceItem?: IServiceItem;
  addedBy?: IUserProfile | null;
}

export const defaultValue: Readonly<IBookingLine> = {};

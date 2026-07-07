import { IClinicMember } from 'app/shared/model/clinic-member.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { ServiceKind } from 'app/shared/model/enumerations/service-kind.model';

export interface IServiceItem {
  id?: number;
  kind?: keyof typeof ServiceKind;
  nameAr?: string;
  price?: number;
  followupWindowDays?: number | null;
  followupPrice?: number | null;
  active?: boolean;
  clinic?: IClinic;
  doctorMember?: IClinicMember | null;
}

export const defaultValue: Readonly<IServiceItem> = {
  active: false,
};

/** Mirrors the backend AdminClinicOverviewDtoEx and its parts (GET /api/admin/ex/clinics/{id}/overview). */

export interface IClinicSettingsEx {
  clinicId: number;
  name: string;
  slug: string;
  specialty?: string | null;
  address?: string | null;
  phone?: string | null;
  whatsappNumber?: string | null;
  confirmationMode?: string | null;
  queuePolicy?: string | null;
  firstVisitFeeScope?: string | null;
  pendingTtlMinutes?: number | null;
  noShowAutoHours?: number | null;
}

export interface IClinicPolicyEx {
  id: number;
  version: number;
  contentJson: string;
  active: boolean;
}

export interface IStaffEx {
  memberId: number;
  role: string;
  status: string;
  userProfileId?: number | null;
  fullName?: string | null;
  phone?: string | null;
}

export interface IServiceItemEx {
  id: number;
  kind: string;
  nameAr: string;
  price: number;
  followupWindowDays?: number | null;
  followupPrice?: number | null;
  active?: boolean | null;
  doctorMemberId?: number | null;
  doctorName?: string | null;
}

export interface IShiftTemplateEx {
  id: number;
  doctorMemberId?: number | null;
  doctorName?: string | null;
  weekday: number;
  startTime: string;
  endTime: string;
  capacity: number;
  bookingMode?: string | null;
  active?: boolean | null;
}

export interface ICompensationEx {
  id: number;
  doctorMemberId?: number | null;
  model: string;
  paramsJson: string;
  collectionBy?: string | null;
  effectiveFrom: string;
  effectiveTo?: string | null;
}

export interface IAdminClinicOverviewEx {
  settings: IClinicSettingsEx;
  activePolicy?: IClinicPolicyEx | null;
  staff: IStaffEx[];
  services: IServiceItemEx[];
  shifts: IShiftTemplateEx[];
  compensation: ICompensationEx[];
}

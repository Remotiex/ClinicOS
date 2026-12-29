/** What the server sends to the console: see AdminClinicResourceEx and the DTOs it returns. */

/** The setup steps, in the order a clinic goes through them. */
export const SETUP_STEPS = ['doctor', 'services', 'shifts', 'pay', 'policy'] as const;
export type SetupStep = (typeof SETUP_STEPS)[number];

export interface IClinicRowEx {
  clinicId: number;
  name: string;
  specialty?: string | null;
  createdAt: string;
  lastActivityAt?: string | null;
  ownerFullName?: string | null;
  ownerPhone?: string | null;
  setup: Record<SetupStep, boolean>;
}

export interface IActivityDayEx {
  date: string;
  bookings: number;
  visits: number;
  noShows: number;
  payments: number;
  cashDifference?: number | null;
}

export interface IAuditEntryEx {
  id: number;
  at: string;
  actor: string;
  byTeam: boolean;
  entityName: string;
  entityId?: string | null;
  action: string;
  reason?: string | null;
}

export const ATTENTION_KINDS = ['OPEN_COMPLAINTS', 'CASH_DIFFERENCE', 'IDLE', 'SETUP_UNFINISHED'] as const;

export interface IAttentionEx {
  kind: (typeof ATTENTION_KINDS)[number];
  clinicId: number;
  clinicName: string;
  count: number;
  since?: string | null;
}

export interface IMessageCountsEx {
  clinicId: number;
  clinicName: string;
  waiting: number;
  sent: number;
  delivered: number;
  failed: number;
}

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

export interface IClinicOverviewEx {
  summary: IClinicRowEx;
  settings: IClinicSettingsEx;
  activePolicy?: IClinicPolicyEx | null;
  staff: IStaffEx[];
  services: IServiceItemEx[];
  shifts: IShiftTemplateEx[];
  compensation: ICompensationEx[];
}

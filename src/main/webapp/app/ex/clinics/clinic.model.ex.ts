import { IPlanValueEx } from '../plans/plan.model.ex';

/** What the server sends to the console: see AdminClinicResourceEx and the DTOs it returns. */

/** What a clinic needs before its first booking and payment. */
export const SETUP_STEPS = ['doctor', 'services', 'shifts', 'pay'] as const;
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
  subscription?: SubscriptionStatus | null;
  coveredUntil?: string | null;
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

export const ATTENTION_KINDS = [
  'REFUND_NEEDED',
  'CHARGE_UNCONFIRMED',
  'SUBSCRIPTION_UNPAID',
  'OPEN_COMPLAINTS',
  'CASH_DIFFERENCE',
  'IDLE',
  'SETUP_UNFINISHED',
] as const;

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

export type SubscriptionStatus = 'TRIALING' | 'ACTIVE' | 'COMPED' | 'PAST_DUE' | 'READ_ONLY';

/** One version of a plan. Prices are before VAT, totals include it. A missing maximum means no limit. */
export interface ISubscriptionPlanEx {
  id: number;
  code: string;
  nameAr: string;
  nameEn: string;
  billingInterval: 'MONTHLY' | 'YEARLY';
  price: number;
  total: number;
  maxDoctors?: number | null;
}

export interface ISubscriptionInvoiceEx {
  id: number;
  number: string;
  kind: 'RENEWAL' | 'UPGRADE';
  status: 'OPEN' | 'PAID' | 'VOIDED';
  plan: ISubscriptionPlanEx;
  firstDay: string;
  lastDay: string;
  netAmount: number;
  vatRate: number;
  vatAmount: number;
  totalAmount: number;
  issuedAt: string;
  paidAt?: string | null;
  paymentMethod?: string | null;
  paymentReference?: string | null;
}

/** A payment through Paymob, whatever came of it. `unconfirmed`: Paymob never said whether the card was charged. */
export interface IOnlinePaymentEx {
  id: number;
  purpose: 'CHECKOUT' | 'SAVE_CARD' | 'CARD_CHARGE';
  status: 'PENDING' | 'SUCCEEDED' | 'DECLINED' | 'NOT_SENT' | 'REFUNDED';
  amount: number;
  invoiceNumber?: string | null;
  cardLastFour?: string | null;
  transactionId?: string | null;
  reference: string;
  error?: string | null;
  startedAt: string;
  needsRefund: boolean;
  unconfirmed: boolean;
}

/** What the clinic pays Clinic OS, never what its patients pay. */
export interface IClinicSubscriptionEx {
  subscription: {
    status: SubscriptionStatus;
    /** Missing until the owner has chosen one. */
    plan?: ISubscriptionPlanEx | null;
    price?: number | null;
    coveredUntil: string;
    daysLeft: number;
    graceUntil?: string | null;
    cancelAtPeriodEnd: boolean;
    nextPlan?: ISubscriptionPlanEx | null;
    nextPlanFrom?: string | null;
    doctors: number;
    plans: ISubscriptionPlanEx[];
    /** Ids of plans: the cheapest that has room, and the one they clicked before signing up. */
    suggested?: number | null;
    wanted?: number | null;
    invoices: ISubscriptionInvoiceEx[];
  };
  neverPaid: boolean;
  history: { id: number; type: string; detail?: string | null; at: string; actor: string }[];
  onlinePayments: IOnlinePaymentEx[];
  features: IClinicFeatureEx[];
}

/** What the clinic has of one feature, and why. */
export interface IClinicFeatureEx extends IPlanValueEx {
  inUse?: number | null;
  source: 'PACKAGE' | 'TRIAL' | 'EXCEPTION' | 'SWITCHED_OFF';
  exception?: { id: number; lastDay?: string | null; reason: string; createdBy: string } | null;
}

/** `readers` = how many people pressed "Got it". */
export interface INoticeEx {
  id: number;
  kind: 'INFO' | 'TERMS';
  audience: 'OWNERS' | 'EVERYONE';
  titleAr: string;
  titleEn: string;
  bodyAr: string;
  bodyEn: string;
  publishedAt: string;
  publishedBy: string;
  lastDay: string | null;
  state: 'SHOWN' | 'ENDED' | 'WITHDRAWN';
  readers: number;
}

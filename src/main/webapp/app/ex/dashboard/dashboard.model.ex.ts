/** What the server's AdminDashboardEx sends. Each field is explained there. */
export interface IDashboardEx {
  from: string;
  to: string;
  at: string;
  growth: { total: number; created: number; ready: number; booked: number; active: number };
  weeks: { from: string; to: string; activeClinics: number }[];
  usage: { bookings: number; visits: number; noShows: number; paidVisits: number; recorded?: number | null };
  revenue: {
    received: number;
    unpaid: number;
    unpaidClinics: number;
    trialsStarted: number;
    converted: number;
    failedPayments: number;
    failedClinics: number;
    cancelled: number;
    plans: IPlanRowEx[];
  };
  recurring: {
    monthly: number;
    annual: number;
    customers: number;
    average?: number | null;
    period: IChangeEx;
    months: IChangeEx[];
  };
}

/** Amounts are a month's income. */
export interface IChangeEx {
  from: string;
  to: string;
  startCustomers: number;
  lostCustomers: number;
  start: number;
  added: number;
  upgraded: number;
  downgraded: number;
  lost: number;
  end: number;
}

export const PLAN_STATUSES = ['trialing', 'active', 'comped', 'pastDue', 'readOnly'] as const;

export type IPlanRowEx = Record<(typeof PLAN_STATUSES)[number], number> & {
  kind: 'PUBLIC' | 'CUSTOM' | 'NOT_CHOSEN';
  /** Only for a public plan. */
  nameAr?: string | null;
  nameEn?: string | null;
  monthly: number;
};

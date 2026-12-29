/** What the server's AdminDashboardEx sends. Each field is explained there. */
export interface IDashboardEx {
  from: string;
  to: string;
  at: string;
  growth: { total: number; created: number; ready: number; booked: number; active: number };
  weeks: { from: string; to: string; activeClinics: number }[];
  usage: { bookings: number; visits: number; noShows: number; paidVisits: number; recorded?: number | null };
  revenue: {
    monthly: number;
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
}

export const PLAN_STATUSES = ['trialing', 'active', 'comped', 'pastDue', 'readOnly'] as const;

export type IPlanRowEx = Record<(typeof PLAN_STATUSES)[number], number> & {
  /** Missing for all custom plans together. */
  nameAr?: string | null;
  nameEn?: string | null;
  monthly: number;
};

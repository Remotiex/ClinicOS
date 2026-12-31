/** What the server's AdminPackageResourceEx and AdminFeatureResourceEx send. Each field is explained in their DTOs. */

export const PLAN_FEATURES = ['DOCTORS', 'BRANCHES', 'ALL_BRANCHES_DASHBOARD', 'BRANCH_MANAGER'] as const;
export type PlanFeature = (typeof PLAN_FEATURES)[number];

/** A counted feature has a maximum, where missing means no limit. The others are only on or off. */
export interface IPlanValueEx {
  feature: PlanFeature;
  counted: boolean;
  /** False while the app can't do it yet. */
  built: boolean;
  enabled: boolean;
  maximum?: number | null;
}

export interface IPlanVersionEx {
  id: number;
  versionNo: number;
  status: 'DRAFT' | 'SCHEDULED' | 'CURRENT' | 'OLD';
  nameAr: string;
  nameEn: string;
  billingInterval: 'MONTHLY' | 'YEARLY';
  price: number;
  onSaleFrom?: string | null;
  revision: number;
  updatedAt: string;
  updatedBy: string;
  publishedAt?: string | null;
  publishedBy?: string | null;
  clinics: number;
  values: IPlanValueEx[];
}

export interface IPlanEx {
  id: number;
  code: string;
  onSale: boolean;
  clinics: number;
  monthly: number;
  /** Newest first. */
  versions: IPlanVersionEx[];
}

export interface IPlanMoveEx {
  clinicId: number;
  clinicName: string;
  status: string;
  versionNo: number;
  price: number;
  from?: string | null;
  atOnce: boolean;
  over: PlanFeature[];
  waiting?: 'MOVE' | 'OTHER' | null;
}

export const SWITCH_MODES = ['ON', 'CHOSEN', 'OFF'] as const;

export interface IFeatureEx {
  feature: PlanFeature;
  counted: boolean;
  built: boolean;
  included: number;
  mode: (typeof SWITCH_MODES)[number];
  clinics: { id: number; name: string }[];
  reason?: string | null;
  updatedAt?: string | null;
  updatedBy?: string | null;
}

export interface IAppReleaseEx {
  platform: 'ANDROID' | 'IOS' | 'WEB';
  oldestVersion?: string | null;
  newestVersion?: string | null;
}

export interface ISubscriptionSettingsEx {
  trialDays: number;
  graceDays: number;
  updatedAt: string;
  updatedBy: string;
}

/** The version that names a plan in lists: the one on sale, or the newest while there is none. */
export const shownVersion = (plan: IPlanEx) => plan.versions.find(v => v.status === 'CURRENT') ?? plan.versions[0];

/** What makes two versions different, for the comparison. */
export const sameValue = (a?: IPlanValueEx, b?: IPlanValueEx) => a?.enabled === b?.enabled && (a?.maximum ?? null) === (b?.maximum ?? null);

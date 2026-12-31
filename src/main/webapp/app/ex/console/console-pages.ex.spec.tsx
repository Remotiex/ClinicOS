import { beforeEach, describe, expect, it, vi } from 'vitest';
import React from 'react';
import { MemoryRouter } from 'react-router';

import { configureStore } from '@reduxjs/toolkit';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import axios from 'axios';
import { TranslatorContext } from 'react-jhipster';
import { Provider } from 'react-redux';

import AppRoutes from 'app/routes';
import sharedReducers from 'app/shared/reducers';
import { initialState } from 'app/shared/reducers/authentication';
import en from '../../../i18n/en/ex-console.json';

import ConsoleLayoutEx from './console-layout.ex';

const SETUP = { doctor: true, services: true, shifts: false, pay: true };
const CLINIC = {
  clinicId: 7,
  name: 'Smile Clinic',
  createdAt: '2026-12-01T10:00:00Z',
  lastActivityAt: null,
  ownerFullName: 'Mona Owner',
  ownerPhone: '201055500901',
  setup: SETUP,
};
const OVERVIEW = {
  summary: CLINIC,
  settings: { clinicId: 7, name: 'Smile Clinic', slug: 'smile', confirmationMode: 'AUTO' },
  activePolicy: { id: 1, version: 1, contentJson: 'not json', active: true },
  staff: [
    { memberId: 1, role: 'OWNER', status: 'ACTIVE', fullName: 'Mona Owner', phone: '201055500901' },
    { memberId: 2, role: 'DOCTOR', status: 'ACTIVE', fullName: 'Dr Ali', phone: '201055500902' },
  ],
  services: [{ id: 1, kind: 'KASHF', nameAr: 'كشف', price: 300, active: true }],
  shifts: [],
  compensation: [
    {
      id: 1,
      doctorMemberId: 2,
      model: 'PERCENTAGE',
      paramsJson: '{"doctor_pct":60,"by_kind":{"procedure":70}}',
      effectiveFrom: '2026-12-01',
    },
  ],
};

const plan = (id: number, code: string, nameEn: string, price: number) => ({
  id,
  code,
  nameEn,
  nameAr: nameEn,
  billingInterval: 'MONTHLY',
  price,
  total: price * 1.14,
  maxDoctors: 1,
});
const invoice = (id: number, kind: string, status: string) => ({
  id,
  number: `SUB-${id}`,
  kind,
  status,
  plan: plan(2, 'CLINIC', 'Clinic', 999),
  firstDay: '2027-01-31',
  lastDay: '2027-02-27',
  netAmount: 499,
  vatRate: 14,
  vatAmount: 69.86,
  totalAmount: 568.86,
  issuedAt: '2027-01-24T10:00:00Z',
});
const online = (id: number, more: object) => ({
  id,
  purpose: 'CARD_CHARGE',
  status: 'SUCCEEDED',
  amount: 568.86,
  invoiceNumber: 'SUB-8',
  cardLastFour: '2346',
  reference: `clinicos-${id}`,
  startedAt: '2027-02-01T10:00:00Z',
  needsRefund: false,
  unconfirmed: false,
  ...more,
});
const SUBSCRIPTION = {
  subscription: {
    status: 'READ_ONLY',
    plan: plan(1, 'SOLO', 'Solo', 499),
    price: 499,
    coveredUntil: '2027-01-31',
    daysLeft: 0,
    cancelAtPeriodEnd: false,
    doctors: 1,
    plans: [plan(1, 'SOLO', 'Solo', 499), plan(2, 'CLINIC', 'Clinic', 999)],
    invoices: [invoice(9, 'UPGRADE', 'OPEN'), invoice(8, 'RENEWAL', 'PAID')],
  },
  neverPaid: false,
  history: [{ id: 1, type: 'READ_ONLY', at: '2027-02-07T00:05:00Z', actor: 'system' }],
  features: [
    { feature: 'DOCTORS', counted: true, built: true, enabled: true, maximum: 1, inUse: 1, source: 'PACKAGE' },
    {
      ...{ feature: 'BRANCH_MANAGER', counted: false, built: false, enabled: true, source: 'EXCEPTION' },
      exception: { id: 4, lastDay: '2027-03-01', reason: 'pilot', createdBy: 'ops.one' },
    },
  ],
  onlinePayments: [
    online(3, { status: 'PENDING', unconfirmed: true }),
    online(2, { transactionId: '777', needsRefund: true }),
    online(1, { status: 'DECLINED', error: 'Insufficient funds' }),
  ],
};

const NOTICE = {
  kind: 'TERMS',
  audience: 'OWNERS',
  titleAr: 'شروط جديدة',
  titleEn: 'New terms',
  bodyAr: 'نص',
  bodyEn: 'Body',
  publishedAt: '2026-12-29T10:00:00Z',
  publishedBy: 'ops.one',
  lastDay: null,
  readers: 3,
};

const planRow = { trialing: 0, active: 0, comped: 0, pastDue: 0, readOnly: 0, monthly: 0 };
const CHANGE = {
  from: '2026-11-01',
  to: '2026-11-30',
  startCustomers: 0,
  lostCustomers: 0,
  start: 0,
  added: 0,
  upgraded: 0,
  downgraded: 0,
  lost: 0,
  end: 0,
};

const DASHBOARD = {
  from: '2026-11-30',
  to: '2026-12-29',
  at: '2026-12-29T10:00:00Z',
  growth: { total: 12, created: 5, ready: 3, booked: 2, active: 9 },
  weeks: [
    { from: '2026-12-16', to: '2026-12-22', activeClinics: 4 },
    { from: '2026-12-23', to: '2026-12-29', activeClinics: 8 },
  ],
  usage: { bookings: 100, visits: 70, noShows: 10, paidVisits: 63, recorded: null },
  recurring: {
    monthly: 2498,
    annual: 29976,
    customers: 4,
    average: 624.5,
    period: { ...CHANGE, startCustomers: 5, lostCustomers: 1, lost: 499 },
    months: [
      { ...CHANGE, added: 300 },
      { ...CHANGE, from: '2026-12-01', to: '2026-12-29', startCustomers: 5, lostCustomers: 2, added: 100, upgraded: 100, lost: 100 },
    ],
  },
  revenue: {
    received: 568.86,
    unpaid: 1138.86,
    unpaidClinics: 1,
    trialsStarted: 5,
    converted: 2,
    failedPayments: 3,
    failedClinics: 1,
    cancelled: 0,
    plans: [
      { ...planRow, kind: 'PUBLIC', nameEn: 'Solo', nameAr: 'باقة', active: 3, monthly: 1497 },
      { ...planRow, kind: 'CUSTOM', active: 1, monthly: 1001 },
      { ...planRow, kind: 'NOT_CHOSEN', trialing: 4 },
    ],
  },
};

const values = (doctors: number | null) => [
  { feature: 'DOCTORS', counted: true, built: true, enabled: true, maximum: doctors },
  { feature: 'BRANCHES', counted: true, built: false, enabled: true, maximum: 2 },
  { feature: 'ALL_BRANCHES_DASHBOARD', counted: false, built: false, enabled: true },
  { feature: 'BRANCH_MANAGER', counted: false, built: false, enabled: false },
];
const version = (versionNo: number, status: string, price: number, more: object = {}) => ({
  ...{ id: 100 + versionNo, versionNo, status, price, nameAr: 'سولو', nameEn: 'Solo', billingInterval: 'MONTHLY', revision: 3 },
  ...{ onSaleFrom: status === 'DRAFT' ? null : '2027-01-01', updatedAt: '2027-01-01T10:00:00Z', updatedBy: 'admin.one', clinics: 0 },
  values: values(1),
  ...more,
});
const PLAN = {
  ...{ id: 1, code: 'SOLO', onSale: true, clinics: 5, monthly: 2495 },
  versions: [
    version(3, 'DRAFT', 649, { values: values(2) }),
    version(2, 'CURRENT', 599, { clinics: 2 }),
    version(1, 'OLD', 499, { clinics: 3 }),
  ],
};
const move = (clinicId: number, clinicName: string, more: object) => ({
  ...{ clinicId, clinicName, status: 'ACTIVE', versionNo: 1, price: 499, from: '2027-03-31', atOnce: false, over: [] },
  ...more,
});

const answers: Record<string, unknown> = {
  'api/admin/ex/packages/1/moves': [
    move(7, 'Smile Clinic', { over: ['DOCTORS'] }),
    move(8, 'Moving Clinic', { waiting: 'MOVE' }),
    move(9, 'Busy Clinic', { waiting: 'OTHER', from: null }),
  ],
  'api/admin/ex/packages/1': PLAN,
  'api/admin/ex/packages': [PLAN],
  'api/admin/ex/features': [
    { feature: 'DOCTORS', counted: true, built: true, included: 9, mode: 'ON', clinics: [] },
    { feature: 'BRANCH_MANAGER', counted: false, built: false, included: 2, mode: 'CHOSEN', clinics: [{ id: 3, name: 'Pilot Clinic' }] },
  ],
  'api/admin/ex/app-releases': [{ platform: 'ANDROID', oldestVersion: null, newestVersion: '1.3.0' }],
  'api/admin/ex/subscription-settings': { trialDays: 14, graceDays: 7, updatedAt: '2027-01-01T10:00:00Z', updatedBy: 'system' },
  'api/admin/ex/dashboard': DASHBOARD,
  'api/admin/ex/clinics?': [CLINIC],
  'api/admin/ex/clinics/7/overview': OVERVIEW,
  'api/admin/ex/clinics/7/activity': [
    { date: '2026-12-29', bookings: 3, visits: 2, noShows: 1, payments: 2, cashDifference: -50 },
    { date: '2026-12-28', bookings: 1, visits: 1, noShows: 0, payments: 1, cashDifference: null },
  ],
  'api/admin/ex/clinics/7/audit': [
    { id: 2, at: '2026-12-29T10:00:00Z', actor: 'ops.one', byTeam: true, entityName: 'ClinicMember', action: 'DEACTIVATE', reason: 'left' },
    { id: 1, at: '2026-12-29T09:00:00Z', actor: 'Mona Owner', byTeam: false, entityName: 'New', action: 'UNKNOWN' },
  ],
  'api/admin/ex/clinics/7/subscription': SUBSCRIPTION,
  'api/admin/ex/attention': [{ kind: 'IDLE', clinicId: 7, clinicName: 'Smile Clinic', count: 1, since: null }],
  'api/admin/ex/messages': [{ clinicId: 7, clinicName: 'Smile Clinic', waiting: 4, sent: 0, delivered: 0, failed: 0 }],
  'api/admin/ex/notices': [
    { ...NOTICE, id: 5, state: 'SHOWN', lastDay: '2027-01-31' },
    { ...NOTICE, id: 4, state: 'WITHDRAWN', titleEn: 'Old terms' },
  ],
};

const open = (role: string, entry: string) => {
  const store = configureStore({
    reducer: sharedReducers,
    middleware: getDefault => getDefault({ serializableCheck: false }),
    preloadedState: {
      authentication: {
        ...initialState,
        sessionHasBeenFetched: true,
        isAuthenticated: true,
        account: { login: 'someone', authorities: [role] },
      },
      locale: { currentLocale: 'en', sourcePrefixes: [], lastChange: 0, loadedKeys: [], loadedLocales: [] },
    } as any,
  });
  return render(
    <Provider store={store}>
      <MemoryRouter initialEntries={[entry]}>
        <ConsoleLayoutEx>
          <AppRoutes />
        </ConsoleLayoutEx>
      </MemoryRouter>
    </Provider>,
  );
};

describe('The console', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    TranslatorContext.registerTranslations('en', en);
    TranslatorContext.setLocale('en');
    vi.spyOn(axios, 'get').mockImplementation(async url => {
      const address = Object.keys(answers).find(known => url.startsWith(known));
      return address ? { data: answers[address], headers: { 'x-total-count': '45' } } : Promise.reject(new Error(url));
    });
  });

  it.each([
    ['ROLE_ADMIN', true, true, true],
    ['ROLE_OPS', true, false, false],
    ['ROLE_MANAGEMENT', false, false, true],
  ])('shows %s only its own menu', async (role, support, admin, figures) => {
    const { container } = open(role, '/ex/admin/clinics');
    await screen.findByText('Smile Clinic');
    const menu = [...container.querySelectorAll('[data-cy="consoleMenu"] a')].map(link => link.getAttribute('href'));
    expect(menu).toContain('/ex/admin/clinics');
    expect(menu).toContain('/logout');
    expect(menu.includes('/ex/admin/dashboard')).toBe(figures);
    expect(menu.includes('/ex/admin/attention')).toBe(support);
    expect(menu.includes('/ex/admin/messages')).toBe(support);
    expect(menu.includes('/ex/admin/notices')).toBe(support);
    expect(menu.includes('/ex/admin/staff-accounts/new')).toBe(admin);
    expect(menu.includes('/admin/user-management')).toBe(admin);
    expect(menu.includes('/admin/logs')).toBe(admin);
  });

  it('names the missing setup step, and searches, filters and pages through the address', async () => {
    const get = vi.mocked(axios.get);
    open('ROLE_ADMIN', '/ex/admin/clinics?query=smile&page=1');
    expect(await screen.findByText('Missing: Shifts')).not.toBeNull();
    expect(get.mock.lastCall![0]).toBe('api/admin/ex/clinics?query=smile&filter=ALL&page=1');

    fireEvent.click(screen.getByText('Next'));
    await waitFor(() => expect(get.mock.lastCall![0]).toContain('page=2'));
    fireEvent.click(screen.getByText('Setup not finished'));
    await waitFor(() => expect(get.mock.lastCall![0]).toBe('api/admin/ex/clinics?query=smile&filter=SETUP_UNFINISHED&page=0'));
  });

  it('works out the rates, and hides a total that would give a clinic away', async () => {
    const { container } = open('ROLE_MANAGEMENT', '/ex/admin/dashboard');
    expect(await screen.findByText('12.5%')).not.toBeNull();
    expect(screen.queryByText('90%')).not.toBeNull();
    expect(screen.queryByText('Custom plans')).not.toBeNull();
    expect(container.querySelector('[data-cy="recordedHidden"] dd')!.textContent).toContain('at least 3 clinics');
    const bars = [...container.querySelectorAll<HTMLElement>('.bars-ex li div div')].map(bar => bar.style.inlineSize);
    expect(bars).toEqual(['50%', '100%']);
    expect(container.querySelector('main')!.innerHTML).not.toContain('translation-not-found');

    expect(container.querySelector('[data-cy="annual"] dd')!.textContent).toContain('29,976');
    expect(container.querySelector('[data-cy="churn"] dd')!.textContent).toContain('20%');
    expect(screen.queryByText('40%')).not.toBeNull();
    const chart = container.querySelector('[data-cy="incomeChart"]')!;
    const gains = [...chart.querySelectorAll<HTMLElement>('.income-ex-gains')];
    expect(gains[0].style.blockSize).toBe('75%');
    expect([...gains[1].children].map(part => (part as HTMLElement).style.flexGrow)).toEqual(['100', '100', '100']);
    expect(chart.querySelectorAll('.income-ex-column .income-ex-lost')).toHaveLength(1);

    fireEvent.click(screen.getByText('Last 7 days'));
    await waitFor(() => expect(vi.mocked(axios.get).mock.lastCall![0]).toBe('api/admin/ex/dashboard?days=7'));
  });

  it('keeps operations from the figures', () => {
    const { container } = open('ROLE_OPS', '/ex/admin/dashboard');
    expect(container.querySelector('.tiles-ex')).toBeNull();
    expect(vi.mocked(axios.get)).not.toHaveBeenCalledWith(expect.stringContaining('dashboard'), expect.anything());
  });

  it('explains a doctor’s pay and survives a policy it cannot read', async () => {
    open('ROLE_MANAGEMENT', '/ex/admin/clinics/7');
    expect(await screen.findByText('60% to the doctor')).not.toBeNull();
    expect(screen.queryByText('Procedure: 70%')).not.toBeNull();
    expect(screen.queryByText('300 EGP')).not.toBeNull();
  });

  it('keeps support actions and the audit log from management', async () => {
    open('ROLE_MANAGEMENT', '/ex/admin/clinics/7/staff');
    await screen.findByText('Dr Ali');
    expect(screen.queryByText('Reset password')).toBeNull();
    expect(screen.queryByText('Audit log')).toBeNull();
    expect(screen.queryByText('WhatsApp the owner')).toBeNull();
  });

  it('adds up the activity and spells out a cash difference', async () => {
    const { container } = open('ROLE_OPS', '/ex/admin/clinics/7/activity');
    expect(await screen.findByText('Short by 50 EGP')).not.toBeNull();
    expect(screen.queryByText('Not closed')).not.toBeNull();
    expect([...container.querySelectorAll('.tiles-ex dd')].map(tile => tile.textContent)).toEqual(['4', '3', '1', '3']);
  });

  it('translates the audit log, and shows an action it does not know as it is', async () => {
    open('ROLE_OPS', '/ex/admin/clinics/7/audit');
    expect(await screen.findByText('Deactivated a staff member')).not.toBeNull();
    expect(screen.queryByText('left')).not.toBeNull();
    expect(screen.queryByText('UNKNOWN')).not.toBeNull();
  });

  it('resets a password only with a reason, and shows the new one once', async () => {
    const post = vi.spyOn(axios, 'post').mockResolvedValue({ data: { phone: '201055500902', temporaryPassword: 'Temp123' } });
    open('ROLE_OPS', '/ex/admin/clinics/7/staff');
    await screen.findByText('Dr Ali');
    fireEvent.click(screen.getAllByText('Reset password')[1]);

    const form = document.querySelector('[data-cy="reasonDialog"]')!;
    fireEvent.change(form.querySelector('input')!, { target: { value: '  ' } });
    fireEvent.submit(form);
    expect(post).not.toHaveBeenCalled();
    fireEvent.change(form.querySelector('input')!, { target: { value: ' forgot it ' } });
    fireEvent.submit(form);
    expect(await screen.findByText('Temp123')).not.toBeNull();
    expect(post).toHaveBeenCalledWith('api/admin/ex/clinics/7/staff/2/password-reset', { reason: 'forgot it' });

    fireEvent.click(screen.getByText('Done'));
    await waitFor(() => expect(screen.queryByText('Temp123')).toBeNull());
  });

  it('offers to deactivate anyone but the owner, and says why the server refused', async () => {
    const put = vi.spyOn(axios, 'put').mockRejectedValue(
      Object.assign(new Error('refused'), {
        isAxiosError: true,
        response: { status: 400, data: { message: 'error.cannotchangeowner' } },
      }),
    );
    open('ROLE_ADMIN', '/ex/admin/clinics/7/staff');
    await screen.findByText('Dr Ali');
    expect(screen.getAllByText('Deactivate')).toHaveLength(1);
    fireEvent.click(screen.getByText('Deactivate'));
    const form = document.querySelector('[data-cy="reasonDialog"]')!;
    fireEvent.change(form.querySelector('input')!, { target: { value: 'left' } });
    fireEvent.submit(form);
    expect(await screen.findByText("The owner can't be deactivated.")).not.toBeNull();
    expect(put).toHaveBeenCalledWith('api/admin/ex/clinics/7/staff/2/status', { status: 'DEACTIVATED', reason: 'left' });
  });

  it('shows management the subscription without any action', async () => {
    open('ROLE_MANAGEMENT', '/ex/admin/clinics/7/subscription');
    expect(await screen.findByText('SUB-9')).not.toBeNull();
    expect(screen.queryByText('An exception')).not.toBeNull();
    expect(screen.queryByText('Add exception')).toBeNull();
    expect(screen.queryByText('End it')).toBeNull();
    expect(screen.queryByText(/can't change it until its subscription is paid/)).not.toBeNull();
    expect(screen.queryByText('Automatic')).not.toBeNull();
    ['Record payment', 'Void', 'Settle', 'Mark as refunded', 'Change plan', 'Give free period'].forEach(action =>
      expect(screen.queryByText(action)).toBeNull(),
    );
  });

  it('records a payment, asking for a reference unless it was cash', async () => {
    const post = vi.spyOn(axios, 'post').mockResolvedValue({ data: SUBSCRIPTION });
    open('ROLE_OPS', '/ex/admin/clinics/7/subscription');
    fireEvent.click(await screen.findByText('Record payment'));
    expect((screen.getByLabelText('Transfer reference') as HTMLInputElement).required).toBe(true);
    fireEvent.click(screen.getByText('Cash'));
    expect((screen.getByLabelText('Reference (optional)') as HTMLInputElement).required).toBe(false);
    expect(document.querySelector('#support-reason')).toBeNull();
    fireEvent.change(screen.getByLabelText('Amount received, in EGP'), { target: { value: '568.86' } });
    fireEvent.submit(document.querySelector('[data-cy="reasonDialog"]')!);
    await waitFor(() =>
      expect(post).toHaveBeenCalledWith('api/admin/ex/clinics/7/subscription/invoices/9/payment', {
        method: 'CASH',
        amount: 568.86,
        reference: null,
      }),
    );
    await waitFor(() => expect(document.querySelector('[data-cy="reasonDialog"]')).toBeNull());
  });

  it('settles a card charge that Paymob never answered', async () => {
    const post = vi.spyOn(axios, 'post').mockResolvedValue({ data: SUBSCRIPTION });
    open('ROLE_OPS', '/ex/admin/clinics/7/subscription');
    expect(await screen.findByText('Insufficient funds')).not.toBeNull();
    expect(screen.queryByText('Mark as refunded')).not.toBeNull();
    fireEvent.click(screen.getByText('Settle'));
    fireEvent.click(screen.getByLabelText('Yes, the money was taken'));
    fireEvent.change(screen.getByLabelText('Paymob transaction number'), { target: { value: ' 888 ' } });
    fireEvent.change(document.querySelector('#support-reason')!, { target: { value: 'seen in Paymob' } });
    fireEvent.submit(document.querySelector('[data-cy="reasonDialog"]')!);
    await waitFor(() =>
      expect(post).toHaveBeenCalledWith('api/admin/ex/clinics/7/subscription/online-payments/3/resolve', {
        charged: true,
        transactionId: '888',
        reason: 'seen in Paymob',
      }),
    );
  });

  it('makes a custom plan, where an empty maximum means none', async () => {
    const put = vi.spyOn(axios, 'put').mockResolvedValue({ data: SUBSCRIPTION });
    open('ROLE_ADMIN', '/ex/admin/clinics/7/subscription');
    fireEvent.click(await screen.findByText('Change plan'));
    fireEvent.click(screen.getByLabelText('Custom plan for this clinic'));
    fireEvent.change(screen.getByLabelText('Price before VAT, in EGP'), { target: { value: '2500' } });
    fireEvent.change(screen.getByLabelText('Most doctors'), { target: { value: '8' } });
    fireEvent.change(document.querySelector('#support-reason')!, { target: { value: 'big clinic' } });
    fireEvent.submit(document.querySelector('[data-cy="reasonDialog"]')!);
    await waitFor(() =>
      expect(put).toHaveBeenCalledWith('api/admin/ex/clinics/7/subscription/plan', {
        custom: { billingInterval: 'MONTHLY', price: 2500, maxDoctors: 8 },
        reason: 'big clinic',
      }),
    );
  });

  const submit = (cy: string) => fireEvent.submit(document.querySelector(`[data-cy="${cy}"]`)!);
  const because = (text: string) => fireEvent.change(document.querySelector('#support-reason')!, { target: { value: text } });

  it.each([
    ['ROLE_ADMIN', true],
    ['ROLE_OPS', false],
    ['ROLE_MANAGEMENT', false],
  ])('lets %s see the plans, and only an admin change them', async (role, changes) => {
    open(role, '/ex/admin/plans/1');
    expect((await screen.findAllByText('What changes')).length).toBeGreaterThan(0);
    expect(screen.queryAllByText('Publish')).toHaveLength(changes ? 1 : 0);
    expect(screen.queryAllByText('Edit the draft')).toHaveLength(changes ? 1 : 0);
  });

  it('saves the whole draft with the revision it started from, and publishes it', async () => {
    const put = vi.spyOn(axios, 'put').mockResolvedValue({ data: PLAN });
    const post = vi.spyOn(axios, 'post').mockResolvedValue({ data: PLAN });
    open('ROLE_ADMIN', '/ex/admin/plans/1');
    fireEvent.click(await screen.findByText('Edit the draft'));
    fireEvent.change(screen.getByLabelText('Most doctors'), { target: { value: '' } });
    submit('planForm');
    await waitFor(() => expect(put).toHaveBeenCalled());
    expect(put.mock.lastCall![1]).toMatchObject({
      revision: 3,
      price: 649,
      values: [
        { feature: 'DOCTORS', enabled: true, maximum: null },
        { feature: 'BRANCHES', enabled: true, maximum: 2 },
        { feature: 'ALL_BRANCHES_DASHBOARD', enabled: true, maximum: null },
        { feature: 'BRANCH_MANAGER', enabled: false, maximum: null },
      ],
    });
    fireEvent.click(await screen.findByText('Publish'));
    submit('reasonDialog');
    await waitFor(() => expect(post).toHaveBeenCalledWith('api/admin/ex/packages/1/publish', { revision: 3, from: null }));
  });

  it('moves only the chosen clinics, never one with another change waiting', async () => {
    const post = vi.spyOn(axios, 'post').mockResolvedValue({ data: [] });
    open('ROLE_ADMIN', '/ex/admin/plans/1/clinics');
    await screen.findByText('Busy Clinic');
    expect(screen.queryByLabelText('Choose Busy Clinic')).toBeNull();
    fireEvent.click(await screen.findByText('Choose all'));
    fireEvent.click(screen.getByText('Move (1)'));
    because('new price');
    submit('reasonDialog');
    await waitFor(() =>
      expect(post).toHaveBeenCalledWith('api/admin/ex/packages/1/moves', { versionId: 102, clinicIds: [7], reason: 'new price' }),
    );
  });

  it('switches a feature for chosen clinics', async () => {
    const put = vi.spyOn(axios, 'put').mockResolvedValue({ data: [] });
    open('ROLE_ADMIN', '/ex/admin/features');
    expect(await screen.findByText('Pilot Clinic')).not.toBeNull();
    fireEvent.click(screen.getAllByText('Change')[0]);
    fireEvent.click(await screen.findByLabelText(/Smile Clinic/));
    because('second pilot');
    submit('reasonDialog');
    await waitFor(() =>
      expect(put).toHaveBeenCalledWith('api/admin/ex/features/BRANCH_MANAGER', {
        mode: 'CHOSEN',
        clinicIds: [3, 7],
        reason: 'second pilot',
      }),
    );
  });

  it('changes the trial and grace', async () => {
    const put = vi.spyOn(axios, 'put').mockResolvedValue({ data: {} });
    open('ROLE_ADMIN', '/ex/admin/trial');
    fireEvent.click(await screen.findByText('Change'));
    fireEvent.change(screen.getByLabelText('Days of trial'), { target: { value: '30' } });
    because('campaign');
    submit('reasonDialog');
    await waitFor(() =>
      expect(put).toHaveBeenCalledWith('api/admin/ex/subscription-settings', { trialDays: 30, graceDays: 7, reason: 'campaign' }),
    );
  });

  it('gives one clinic an exception, which operations must end', async () => {
    const post = vi.spyOn(axios, 'post').mockResolvedValue({ data: SUBSCRIPTION });
    open('ROLE_OPS', '/ex/admin/clinics/7/subscription');
    expect(await screen.findByText('pilot')).not.toBeNull();
    fireEvent.click(screen.getByText('Add exception'));
    expect((screen.getByLabelText('Last day') as HTMLInputElement).required).toBe(true);
    fireEvent.change(screen.getByLabelText('Most doctors'), { target: { value: '3' } });
    fireEvent.change(screen.getByLabelText('Last day'), { target: { value: '2027-02-20' } });
    because('locum');
    submit('reasonDialog');
    await waitFor(() =>
      expect(post).toHaveBeenCalledWith('api/admin/ex/clinics/7/subscription/exceptions', {
        ...{ feature: 'DOCTORS', enabled: true, maximum: 3 },
        ...{ lastDay: '2027-02-20', reason: 'locum' },
      }),
    );
  });

  it('publishes a notice only after asking, and withdraws one', async () => {
    const post = vi.spyOn(axios, 'post').mockResolvedValue({ data: [] });
    open('ROLE_OPS', '/ex/admin/notices');
    expect((await screen.findAllByText('New terms')).length).toBeGreaterThan(0);
    expect(screen.queryAllByText('Withdraw')).toHaveLength(1);

    fireEvent.click(screen.getByText('New notice'));
    const type = (name: string, value: string) => fireEvent.change(screen.getByLabelText(name), { target: { value } });
    type('Title in Arabic', 'عنوان');
    type('Title in English', 'Title');
    type('Text in Arabic', 'نص');
    type('Text in English', 'Text');
    fireEvent.submit(document.querySelector('[data-cy="noticeForm"]')!);
    expect(post).not.toHaveBeenCalled();
    fireEvent.submit(document.querySelector('[data-cy="reasonDialog"]')!);
    await waitFor(() =>
      expect(post).toHaveBeenCalledWith('api/admin/ex/notices', {
        kind: 'INFO',
        audience: 'OWNERS',
        titleAr: 'عنوان',
        titleEn: 'Title',
        bodyAr: 'نص',
        bodyEn: 'Text',
        lastDay: null,
      }),
    );
    await waitFor(() => expect(document.querySelector('[data-cy="reasonDialog"]')).toBeNull());

    fireEvent.click(screen.getByText('Withdraw'));
    fireEvent.submit(document.querySelector('[data-cy="reasonDialog"]')!);
    await waitFor(() => expect(post).toHaveBeenLastCalledWith('api/admin/ex/notices/5/withdraw'));
  });

  it('lists problems and message counts with a way to the clinic', async () => {
    const problems = open('ROLE_OPS', '/ex/admin/attention');
    expect((await screen.findByText('Smile Clinic')).getAttribute('href')).toBe('/ex/admin/clinics/7/activity');
    expect(problems.container.querySelector('[data-cy="IDLE"]')!.textContent).toContain('Never');
    problems.unmount();

    open('ROLE_OPS', '/ex/admin/messages');
    expect((await screen.findByText('Smile Clinic')).getAttribute('href')).toBe('/ex/admin/clinics/7');
    expect(screen.queryByText('4')).not.toBeNull();
  });

  it.each(['/ex/admin/attention', '/ex/admin/messages', '/ex/admin/notices', '/ex/admin/staff-accounts/new', '/admin/logs'])(
    'refuses management %s',
    async page => {
      const { container } = open('ROLE_MANAGEMENT', page);
      await waitFor(() => expect(container.querySelector('.insufficient-authority')).not.toBeNull());
    },
  );

  it('offers to try again after an error', async () => {
    vi.mocked(axios.get).mockRejectedValueOnce(Object.assign(new Error('down'), { isAxiosError: true }));
    open('ROLE_ADMIN', '/ex/admin/clinics');
    fireEvent.click(await screen.findByText('Try again'));
    expect(await screen.findByText('Smile Clinic')).not.toBeNull();
  });
});

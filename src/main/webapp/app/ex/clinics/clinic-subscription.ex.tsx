import React, { useState } from 'react';
import { Badge, Button } from 'react-bootstrap';
import { translate } from 'react-jhipster';

import axios from 'axios';

import { useAppSelector } from 'app/config/store';
import { ChoicesEx } from 'app/ex/ui/choices.ex';
import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { ReasonDialogEx } from 'app/ex/ui/reason-dialog.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';
import { useFormatEx } from 'app/ex/ui/use-format.ex';

import { IClinicSubscriptionEx, IOnlinePaymentEx, ISubscriptionInvoiceEx, ISubscriptionPlanEx } from './clinic.model.ex';

const METHODS = ['INSTAPAY', 'BANK_TRANSFER', 'CASH'] as const;
const CUSTOM = 'CUSTOM';

const ERRORS = [
  'planlimit',
  'invoiceopen',
  'sameplan',
  'stafftoomany',
  'nextplanpaid',
  'notintrial',
  'invaliddate',
  'subscriptioncancelled',
  'notcancelled',
  'renewalinvoice',
  'wrongamount',
  'referencerequired',
  'invoiceclosed',
  'notunconfirmed',
  'norefund',
].map(key => `error.${key}`);

/** Each opens a dialog. 'payment' and 'void' are about one invoice, 'resolve' and 'refunded' about one online payment. */
type Action = 'plan' | 'trial' | 'comp' | 'invoice' | 'cancel' | 'resume' | 'payment' | 'void' | 'resolve' | 'refunded';

interface IProps {
  clinicId: string;
  /** Whether to offer the actions. The server checks the role again. */
  support: boolean;
}

/** The server notes the facts of an event as words such as "SUB-7 SOLO 568.86 EGP". */
const EventDetail = ({ text, plans }: { text: string; plans: ISubscriptionPlanEx[] }) => {
  const { arabic, day, money } = useFormatEx();
  const show = (word: string) => {
    const plan = plans.find(({ code }) => code === word);
    if (plan) {
      return arabic ? plan.nameAr : plan.nameEn;
    }
    if (/^\d{4}-\d{2}-\d{2}$/.test(word)) {
      return day(word);
    }
    return /^[\d.]+EGP$/.test(word) ? money(parseFloat(word)) : word;
  };
  return (
    <small>
      {text
        .replace(/([\d.]+) EGP/, '$1EGP')
        .split(' ')
        .map((word, index) => (
          <React.Fragment key={word}>
            {index > 0 && translate('exConsole.common.separator')}
            <bdi>{show(word)}</bdi>
          </React.Fragment>
        ))}
    </small>
  );
};

const EventActor = ({ login }: { login: string }) => {
  if (login === 'system') {
    return translate('exConsole.subscription.system');
  }
  // The owner had no account yet.
  return login === 'anonymousUser' ? translate('exConsole.subscription.signUp') : <bdi>{login}</bdi>;
};

/** What the clinic pays Clinic OS, and everything the team can do about it. */
export const ClinicSubscriptionEx = ({ clinicId, support }: IProps) => {
  const { date, dateTime, day, label, money, number } = useFormatEx();
  const arabic = useAppSelector(state => state.locale.currentLocale) !== 'en';
  const url = `api/admin/ex/clinics/${encodeURIComponent(clinicId)}/subscription`;
  const { data, reload, ...state } = useFetchEx<IClinicSubscriptionEx>(url);
  const [asking, setAsking] = useState<{ action: Action; invoice?: ISubscriptionInvoiceEx; payment?: IOnlinePaymentEx } | null>(null);
  const t = (key: string, values?: Record<string, unknown>) => translate(`exConsole.subscription.${key}`, values);
  const planName = (plan: ISubscriptionPlanEx) => (arabic ? plan.nameAr : plan.nameEn);

  if (!data) {
    return (
      <LoadingEx {...state} reload={reload} hasData={false}>
        {null}
      </LoadingEx>
    );
  }

  const { subscription, neverPaid, history, onlinePayments } = data;
  const { status, plan, invoices } = subscription;
  const usage = (used: number, max?: number | null) =>
    max === null || max === undefined ? t('usedUnlimited', { used: number(used) }) : t('used', { used: number(used), max: number(max) });
  const renewalOpen = invoices.some(invoice => invoice.status === 'OPEN' && invoice.kind === 'RENEWAL');
  const canExtendTrial = status === 'TRIALING' || (neverPaid && (status === 'PAST_DUE' || status === 'READ_ONLY'));

  const facts: [string, React.ReactNode][] = [
    [
      t('statusTitle'),
      <Badge key="status" className={status === 'PAST_DUE' || status === 'READ_ONLY' ? 'badge-ex-off' : 'badge-ex-good'}>
        {label('subscription.status', status)}
      </Badge>,
    ],
    [t('planTitle'), planName(plan)],
    [t('price'), t(`per.${plan.billingInterval}`, { amount: money(subscription.price) })],
    [t(`covered.${status}`), day(subscription.coveredUntil)],
    [t('doctors'), usage(subscription.doctors, plan.maxDoctors)],
    [t('receptionists'), usage(subscription.receptionists, plan.maxReceptionists)],
  ];

  const close = () => setAsking(null);
  const done = () => {
    close();
    reload();
  };

  return (
    <LoadingEx {...state} reload={reload} hasData>
      <section className="section-ex">
        <dl className="facts-ex">
          {facts.map(([title, value]) => (
            <div key={title}>
              <dt>{title}</dt>
              <dd>{value}</dd>
            </div>
          ))}
        </dl>
        {subscription.graceUntil && <p className="note-ex">{t('grace', { day: day(subscription.graceUntil) })}</p>}
        {status === 'READ_ONLY' && <p className="note-ex">{t('readOnlyNow')}</p>}
        {subscription.nextPlan && subscription.nextPlanFrom && (
          <p className="note-ex">{t('next', { plan: planName(subscription.nextPlan), day: day(subscription.nextPlanFrom) })}</p>
        )}
        {subscription.cancelAtPeriodEnd && status !== 'READ_ONLY' && (
          <p className="note-ex">{t('cancelled', { day: day(subscription.coveredUntil) })}</p>
        )}
      </section>

      {support && (
        <section className="section-ex">
          <div className="row-actions-ex">
            <Button variant="outline-primary" onClick={() => setAsking({ action: 'plan' })}>
              {t('plan.do')}
            </Button>
            {canExtendTrial && (
              <Button variant="outline-primary" onClick={() => setAsking({ action: 'trial' })}>
                {t('trial.do')}
              </Button>
            )}
            <Button variant="outline-primary" onClick={() => setAsking({ action: 'comp' })}>
              {t('comp.do')}
            </Button>
            {!renewalOpen && !subscription.cancelAtPeriodEnd && (
              <Button variant="outline-primary" onClick={() => setAsking({ action: 'invoice' })}>
                {t('invoice.do')}
              </Button>
            )}
            {subscription.cancelAtPeriodEnd && (
              <Button variant="outline-primary" onClick={() => setAsking({ action: 'resume' })}>
                {t('resume.do')}
              </Button>
            )}
            {!subscription.cancelAtPeriodEnd && status !== 'READ_ONLY' && (
              <Button variant="outline-danger" onClick={() => setAsking({ action: 'cancel' })}>
                {t('cancel.do')}
              </Button>
            )}
          </div>
        </section>
      )}

      <section className="section-ex">
        <h2>{t('invoices')}</h2>
        <DataTableEx
          caption={t('invoices')}
          empty={t('noInvoices')}
          rows={invoices}
          rowKey={invoice => invoice.id}
          columns={[
            {
              key: 'number',
              header: t('number'),
              render: invoice => (
                <>
                  <bdi className="text-nowrap">{invoice.number}</bdi>
                  <small>{date(invoice.issuedAt)}</small>
                </>
              ),
            },
            {
              key: 'for',
              header: t('for'),
              render: invoice => (
                <>
                  {t(`kind.${invoice.kind}`, { plan: planName(invoice.plan) })}
                  <small>{t('period', { from: day(invoice.firstDay), to: day(invoice.lastDay) })}</small>
                </>
              ),
            },
            {
              key: 'total',
              header: t('total'),
              numeric: true,
              render: invoice => (
                <>
                  {money(invoice.totalAmount)}
                  <small>{t('vat', { net: money(invoice.netAmount), vat: money(invoice.vatAmount) })}</small>
                </>
              ),
            },
            {
              key: 'status',
              header: t('statusTitle'),
              render: invoice => (
                <>
                  <Badge className={invoice.status === 'PAID' ? 'badge-ex-good' : 'badge-ex-off'}>
                    {label('subscription.invoiceStatus', invoice.status)}
                  </Badge>
                  {invoice.paidAt && (
                    <small>
                      {label('subscription.method', invoice.paymentMethod)}
                      {translate('exConsole.common.separator')}
                      {date(invoice.paidAt)}
                      {invoice.paymentReference && (
                        <>
                          {translate('exConsole.common.separator')}
                          <bdi>{invoice.paymentReference}</bdi>
                        </>
                      )}
                    </small>
                  )}
                </>
              ),
            },
            ...(support && invoices.some(invoice => invoice.status === 'OPEN')
              ? [
                  {
                    key: 'actions',
                    header: translate('exConsole.staff.actions'),
                    render: (invoice: ISubscriptionInvoiceEx) =>
                      invoice.status === 'OPEN' && (
                        <div className="row-actions-ex">
                          <Button onClick={() => setAsking({ action: 'payment', invoice })}>{t('payment.do')}</Button>
                          {invoice.kind === 'UPGRADE' && (
                            <Button variant="outline-danger" onClick={() => setAsking({ action: 'void', invoice })}>
                              {t('void.do')}
                            </Button>
                          )}
                        </div>
                      ),
                  },
                ]
              : []),
          ]}
        />
      </section>

      {onlinePayments.length > 0 && (
        <section className="section-ex">
          <h2>{t('online.title')}</h2>
          <DataTableEx
            caption={t('online.title')}
            empty=""
            rows={onlinePayments}
            rowKey={payment => payment.id}
            columns={[
              {
                key: 'what',
                header: t('for'),
                render: payment => (
                  <>
                    {t(`online.purpose.${payment.purpose}`)}
                    {payment.invoiceNumber && (
                      <small>
                        <bdi>{payment.invoiceNumber}</bdi>
                      </small>
                    )}
                    {payment.cardLastFour && <small>{t('online.card', { lastFour: payment.cardLastFour })}</small>}
                  </>
                ),
              },
              { key: 'amount', header: t('total'), numeric: true, render: payment => money(payment.amount) },
              {
                key: 'status',
                header: t('statusTitle'),
                render: payment => (
                  <>
                    <Badge className={payment.status === 'SUCCEEDED' && !payment.needsRefund ? 'badge-ex-good' : 'badge-ex-off'}>
                      {payment.needsRefund
                        ? t('online.needsRefund')
                        : payment.unconfirmed
                          ? t('online.unconfirmed')
                          : label('subscription.online.status', payment.status)}
                    </Badge>
                    {payment.error && <small dir="ltr">{payment.error}</small>}
                    <small>
                      {t('online.inPaymob')} <bdi>{payment.transactionId ?? payment.reference}</bdi>
                    </small>
                  </>
                ),
              },
              { key: 'when', header: translate('exConsole.audit.when'), render: payment => dateTime(payment.startedAt) },
              ...(support && onlinePayments.some(payment => payment.needsRefund || payment.unconfirmed)
                ? [
                    {
                      key: 'actions',
                      header: translate('exConsole.staff.actions'),
                      render: (payment: IOnlinePaymentEx) =>
                        (payment.needsRefund || payment.unconfirmed) && (
                          <div className="row-actions-ex">
                            <Button onClick={() => setAsking({ action: payment.needsRefund ? 'refunded' : 'resolve', payment })}>
                              {t(payment.needsRefund ? 'refunded.do' : 'resolve.do')}
                            </Button>
                          </div>
                        ),
                    },
                  ]
                : []),
            ]}
          />
        </section>
      )}

      <section className="section-ex">
        <h2>{t('history')}</h2>
        <DataTableEx
          caption={t('history')}
          empty=""
          rows={history}
          rowKey={event => event.id}
          columns={[
            {
              key: 'what',
              header: translate('exConsole.audit.what'),
              render: event => (
                <>
                  {label('subscription.event', event.type)}
                  {event.detail && <EventDetail text={event.detail} plans={[plan, ...subscription.plans]} />}
                </>
              ),
            },
            { key: 'when', header: translate('exConsole.audit.when'), render: event => dateTime(event.at) },
            {
              key: 'who',
              header: translate('exConsole.audit.who'),
              render: event => <EventActor login={event.actor} />,
            },
          ]}
        />
      </section>

      {asking?.action === 'plan' && (
        <PlanDialog url={url} plans={subscription.plans} planName={planName} current={plan.id} onDone={done} onClose={close} />
      )}
      {(asking?.action === 'trial' || asking?.action === 'comp') && (
        <DateDialog url={url} action={asking.action} onDone={done} onClose={close} />
      )}
      {asking?.action === 'payment' && asking.invoice && <PaymentDialog url={url} invoice={asking.invoice} onDone={done} onClose={close} />}
      {asking?.action === 'resolve' && asking.payment && <ResolveDialog url={url} payment={asking.payment} onDone={done} onClose={close} />}
      {asking?.action === 'refunded' && (
        <ReasonDialogEx
          title={t('refunded.title')}
          body={t('refunded.body')}
          confirm={t('refunded.do')}
          knownErrors={ERRORS}
          onClose={close}
          onConfirm={async reason => {
            await axios.post(`${url}/online-payments/${asking.payment?.id}/refunded`, { reason });
            done();
          }}
        />
      )}
      {asking && ['invoice', 'cancel', 'resume', 'void'].includes(asking.action) && (
        <ReasonDialogEx
          title={t(`${asking.action}.title`)}
          body={t(`${asking.action}.body`, { day: day(subscription.coveredUntil) })}
          confirm={t(`${asking.action}.do`)}
          destructive={asking.action === 'cancel' || asking.action === 'void'}
          knownErrors={ERRORS}
          onClose={close}
          onConfirm={async reason => {
            const path = { invoice: 'invoices', void: `invoices/${asking.invoice?.id}/void` }[asking.action as string] ?? asking.action;
            await axios.post(`${url}/${path}`, { reason });
            done();
          }}
        />
      )}
    </LoadingEx>
  );
};

interface IDialogProps {
  url: string;
  onDone: () => void;
  onClose: () => void;
}

const Field = ({ id, title, hint, children }: { id: string; title: string; hint?: string; children: React.ReactNode }) => (
  <div className="entry-ex-field">
    <label htmlFor={id}>{title}</label>
    {children}
    {hint && <small id={`${id}-hint`}>{hint}</small>}
  </div>
);

const PlanDialog = ({
  url,
  plans,
  planName,
  current,
  onDone,
  onClose,
}: IDialogProps & { plans: ISubscriptionPlanEx[]; planName: (plan: ISubscriptionPlanEx) => string; current: number }) => {
  const { money } = useFormatEx();
  const t = (key: string, values?: Record<string, unknown>) => translate(`exConsole.subscription.${key}`, values);
  const [choice, setChoice] = useState(String(plans.find(plan => plan.id !== current)?.id ?? CUSTOM));
  const [billingInterval, setBillingInterval] = useState<'MONTHLY' | 'YEARLY'>('MONTHLY');
  const [price, setPrice] = useState('');
  const [maxDoctors, setMaxDoctors] = useState('');
  const [maxReceptionists, setMaxReceptionists] = useState('');
  const limit = (typed: string) => (typed === '' ? null : Number(typed));

  return (
    <ReasonDialogEx
      title={t('plan.title')}
      body={t('plan.body')}
      confirm={t('plan.do')}
      knownErrors={ERRORS}
      onClose={onClose}
      onConfirm={async reason => {
        const custom = {
          billingInterval,
          price: Number(price),
          maxDoctors: limit(maxDoctors),
          maxReceptionists: limit(maxReceptionists),
        };
        await axios.put(`${url}/plan`, choice === CUSTOM ? { custom, reason } : { planId: Number(choice), reason });
        onDone();
      }}
    >
      <fieldset className="entry-ex-field">
        <legend>{t('planTitle')}</legend>
        {[
          ...plans.map(plan => ({ value: String(plan.id), text: `${planName(plan)} (${money(plan.price)})` })),
          { value: CUSTOM, text: t('plan.custom') },
        ].map(option => (
          <label key={option.value} className="entry-ex-check">
            <input
              type="radio"
              name="plan"
              value={option.value}
              checked={choice === option.value}
              onChange={() => setChoice(option.value)}
            />
            <span>{option.text}</span>
          </label>
        ))}
      </fieldset>
      {choice === CUSTOM && (
        <>
          <div className="entry-ex-field">
            <ChoicesEx
              label={t('plan.interval')}
              options={(['MONTHLY', 'YEARLY'] as const).map(value => ({ value, text: t(`interval.${value}`) }))}
              value={billingInterval}
              onChange={setBillingInterval}
            />
          </div>
          <Field id="plan-price" title={t('plan.price')}>
            <input
              id="plan-price"
              className="form-control"
              type="number"
              min="1"
              step="0.01"
              required
              value={price}
              onChange={event => setPrice(event.target.value)}
            />
          </Field>
          <Field id="plan-doctors" title={t('plan.maxDoctors')} hint={t('plan.emptyUnlimited')}>
            <input
              id="plan-doctors"
              className="form-control"
              type="number"
              min="1"
              max="1000"
              aria-describedby="plan-doctors-hint"
              value={maxDoctors}
              onChange={event => setMaxDoctors(event.target.value)}
            />
          </Field>
          <Field id="plan-receptionists" title={t('plan.maxReceptionists')} hint={t('plan.emptyUnlimited')}>
            <input
              id="plan-receptionists"
              className="form-control"
              type="number"
              min="0"
              max="1000"
              aria-describedby="plan-receptionists-hint"
              value={maxReceptionists}
              onChange={event => setMaxReceptionists(event.target.value)}
            />
          </Field>
        </>
      )}
    </ReasonDialogEx>
  );
};

const DateDialog = ({ url, action, onDone, onClose }: IDialogProps & { action: 'trial' | 'comp' }) => {
  const t = (key: string) => translate(`exConsole.subscription.${key}`);
  const [until, setUntil] = useState('');
  return (
    <ReasonDialogEx
      title={t(`${action}.title`)}
      body={t(`${action}.body`)}
      confirm={t(`${action}.do`)}
      knownErrors={ERRORS}
      onClose={onClose}
      onConfirm={async reason => {
        await axios.post(`${url}/${action}`, { until, reason });
        onDone();
      }}
    >
      <Field id="free-until" title={t('freeUntil')} hint={t('freeUntilHint')}>
        <input
          id="free-until"
          className="form-control"
          type="date"
          required
          aria-describedby="free-until-hint"
          value={until}
          onChange={event => setUntil(event.target.value)}
        />
      </Field>
    </ReasonDialogEx>
  );
};

const PaymentDialog = ({ url, invoice, onDone, onClose }: IDialogProps & { invoice: ISubscriptionInvoiceEx }) => {
  const { label, money } = useFormatEx();
  const t = (key: string, values?: Record<string, unknown>) => translate(`exConsole.subscription.${key}`, values);
  const [method, setMethod] = useState<(typeof METHODS)[number]>('INSTAPAY');
  const [amount, setAmount] = useState('');
  const [reference, setReference] = useState('');
  return (
    <ReasonDialogEx
      title={t('payment.title')}
      body={t('payment.body', { number: invoice.number, total: money(invoice.totalAmount) })}
      confirm={t('payment.do')}
      askReason={false}
      knownErrors={ERRORS}
      onClose={onClose}
      onConfirm={async () => {
        await axios.post(`${url}/invoices/${invoice.id}/payment`, { method, amount: Number(amount), reference: reference.trim() || null });
        onDone();
      }}
    >
      <div className="entry-ex-field">
        <ChoicesEx
          label={t('payment.method')}
          options={METHODS.map(value => ({ value, text: label('subscription.method', value) }))}
          value={method}
          onChange={setMethod}
        />
      </div>
      <Field id="payment-amount" title={t('payment.amount')}>
        <input
          id="payment-amount"
          className="form-control"
          type="number"
          min="0.01"
          step="0.01"
          required
          value={amount}
          onChange={event => setAmount(event.target.value)}
        />
      </Field>
      <Field id="payment-reference" title={t(method === 'CASH' ? 'payment.referenceOptional' : 'payment.reference')}>
        <input
          id="payment-reference"
          className="form-control"
          dir="auto"
          maxLength={100}
          required={method !== 'CASH'}
          autoComplete="off"
          value={reference}
          onChange={event => setReference(event.target.value)}
        />
      </Field>
    </ReasonDialogEx>
  );
};

/** Paymob never answered a charge of a saved card, so somebody looks it up in Paymob's dashboard. */
const ResolveDialog = ({ url, payment, onDone, onClose }: IDialogProps & { payment: IOnlinePaymentEx }) => {
  const t = (key: string, values?: Record<string, unknown>) => translate(`exConsole.subscription.${key}`, values);
  const [charged, setCharged] = useState<'yes' | 'no' | null>(null);
  const [transactionId, setTransactionId] = useState('');
  return (
    <ReasonDialogEx
      title={t('resolve.title')}
      body={t('resolve.body', { reference: payment.reference })}
      confirm={t('resolve.do')}
      knownErrors={ERRORS}
      onClose={onClose}
      onConfirm={async reason => {
        await axios.post(`${url}/online-payments/${payment.id}/resolve`, {
          charged: charged === 'yes',
          transactionId: charged === 'yes' ? transactionId.trim() : null,
          reason,
        });
        onDone();
      }}
    >
      <fieldset className="entry-ex-field">
        <legend>{t('resolve.question')}</legend>
        {(['yes', 'no'] as const).map(value => (
          <label key={value} className="entry-ex-check">
            <input type="radio" name="charged" required checked={charged === value} onChange={() => setCharged(value)} />
            <span>{t(`resolve.${value}`)}</span>
          </label>
        ))}
      </fieldset>
      {charged === 'yes' && (
        <Field id="paymob-transaction" title={t('resolve.transaction')}>
          <input
            id="paymob-transaction"
            className="form-control"
            dir="ltr"
            maxLength={40}
            required
            autoComplete="off"
            value={transactionId}
            onChange={event => setTransactionId(event.target.value)}
          />
        </Field>
      )}
    </ReasonDialogEx>
  );
};

export default ClinicSubscriptionEx;

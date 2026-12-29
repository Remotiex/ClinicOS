import React, { useState } from 'react';
import { Translate, translate } from 'react-jhipster';

import { BarsEx } from 'app/ex/ui/bars.ex';
import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PageHeaderEx } from 'app/ex/ui/page-header.ex';
import { PeriodEx } from 'app/ex/ui/period.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';
import { useFormatEx } from 'app/ex/ui/use-format.ex';

import { IDashboardEx, IPlanRowEx, PLAN_STATUSES } from './dashboard.model.ex';

const text = (key: string, values?: object) => translate(`exConsole.dashboard.${key}`, values);

/** A group of figures. Each says in a line what exactly it counts. */
const Figures = ({ group, values }: { group: string; values: Record<string, [value: string, details?: object]> }) => (
  <dl className="tiles-ex tiles-ex-wide">
    {Object.entries(values).map(([key, [value, details]]) => (
      <div key={key} data-cy={key}>
        <dt>{text(`${group}.${key}`)}</dt>
        <dd>
          {value}
          <small>{text(`${group}.${key}Hint`, details)}</small>
        </dd>
      </div>
    ))}
  </dl>
);

/** Management starts here. Totals over all clinics. Route: /ex/admin/dashboard */
export const DashboardEx = () => {
  const { arabic, dateTime, day, money, number, percent, shortDay } = useFormatEx();
  const [days, setDays] = useState(30);
  const { data, ...state } = useFetchEx<IDashboardEx>(`api/admin/ex/dashboard?days=${days}`);

  const share = (part: number, whole: number) => (whole > 0 ? percent(part / whole) : '—');
  const planName = (plan: IPlanRowEx) => (arabic ? plan.nameAr : plan.nameEn) ?? text('plans.custom');

  return (
    <>
      <PageHeaderEx
        title={<Translate contentKey="exConsole.dashboard.title">Dashboard</Translate>}
        subtitle={<Translate contentKey="exConsole.dashboard.subtitle">All clinics together.</Translate>}
      />
      <PeriodEx days={days} onChange={setDays} />
      <LoadingEx {...state} hasData={!!data}>
        {data && (
          <>
            <p>{text('period', { from: day(data.from), to: day(data.to), at: dateTime(data.at) })}</p>

            <section className="section-ex">
              <h2>{text('revenue.title')}</h2>
              <p>{text('revenue.subtitle')}</p>
              <Figures
                group="revenue"
                values={{
                  monthly: [money(data.revenue.monthly)],
                  received: [money(data.revenue.received)],
                  unpaid: [money(data.revenue.unpaid), { clinics: number(data.revenue.unpaidClinics) }],
                  trialsStarted: [number(data.revenue.trialsStarted)],
                  converted: [number(data.revenue.converted)],
                  failedPayments: [number(data.revenue.failedPayments), { clinics: number(data.revenue.failedClinics) }],
                  cancelled: [number(data.revenue.cancelled)],
                }}
              />
            </section>

            <section className="section-ex">
              <h2>{text('plans.title')}</h2>
              <DataTableEx
                caption={text('plans.title')}
                empty={text('plans.empty')}
                rows={data.revenue.plans}
                rowKey={plan => plan.nameEn ?? 'custom'}
                columns={[
                  { key: 'plan', header: text('plans.plan'), render: planName },
                  ...PLAN_STATUSES.map(status => ({
                    key: status,
                    header: text(`plans.${status}`),
                    numeric: true,
                    render: (plan: IPlanRowEx) => number(plan[status]),
                  })),
                  { key: 'monthly', header: text('revenue.monthly'), numeric: true, render: plan => money(plan.monthly) },
                ]}
              />
            </section>

            <section className="section-ex">
              <h2>{text('growth.title')}</h2>
              <Figures
                group="growth"
                values={{
                  total: [number(data.growth.total)],
                  created: [number(data.growth.created)],
                  ready: [number(data.growth.ready), { created: number(data.growth.created) }],
                  booked: [number(data.growth.booked), { created: number(data.growth.created) }],
                  active: [number(data.growth.active)],
                }}
              />
              <h3>{text('weeks.title')}</h3>
              <p>{text('weeks.hint')}</p>
              <BarsEx
                label={text('weeks.title')}
                bars={data.weeks.map(week => ({
                  key: week.from,
                  label: text('weeks.range', { from: shortDay(week.from), to: shortDay(week.to) }),
                  value: week.activeClinics,
                }))}
              />
            </section>

            <section className="section-ex">
              <h2>{text('usage.title')}</h2>
              <Figures
                group="usage"
                values={{
                  bookings: [number(data.usage.bookings)],
                  visits: [number(data.usage.visits)],
                  noShowRate: [
                    share(data.usage.noShows, data.usage.noShows + data.usage.visits),
                    { noShows: number(data.usage.noShows), all: number(data.usage.noShows + data.usage.visits) },
                  ],
                  paidShare: [
                    share(data.usage.paidVisits, data.usage.visits),
                    { paid: number(data.usage.paidVisits), visits: number(data.usage.visits) },
                  ],
                  [data.usage.recorded == null ? 'recordedHidden' : 'recorded']: [
                    data.usage.recorded == null ? '—' : money(data.usage.recorded),
                  ],
                }}
              />
            </section>
          </>
        )}
      </LoadingEx>
    </>
  );
};

export default DashboardEx;

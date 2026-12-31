import React from 'react';
import { Badge } from 'react-bootstrap';
import { Link } from 'react-router';

import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PageHeaderEx } from 'app/ex/ui/page-header.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';

import { IPlanEx, PLAN_FEATURES, shownVersion } from './plan.model.ex';
import { usePlanTextEx } from './use-plan-text.ex';

export const PLANS_ADDRESS = 'api/admin/ex/packages';

/** What clinics can subscribe to. Custom plans are on their clinic's page. Route: /ex/admin/plans */
export const PlansEx = () => {
  const { admin, label, money, name, number, priced, t, value } = usePlanTextEx();
  const { data, ...state } = useFetchEx<IPlanEx[]>(PLANS_ADDRESS);

  const status = (plan: IPlanEx) => {
    if (!plan.onSale) {
      return <Badge className="badge-ex-off">{t('notSold')}</Badge>;
    }
    const current = plan.versions.some(v => v.status === 'CURRENT');
    return <Badge className={current ? 'badge-ex-good' : 'badge-ex-off'}>{t(current ? 'sold' : 'neverPublished')}</Badge>;
  };

  return (
    <>
      <PageHeaderEx
        title={t('title')}
        subtitle={t('subtitle')}
        actions={
          admin && (
            <Link className="btn btn-primary" to="/ex/admin/plans/new">
              {t('new')}
            </Link>
          )
        }
      />
      <LoadingEx {...state} hasData={!!data}>
        <DataTableEx
          caption={t('title')}
          empty={t('empty')}
          rows={data ?? []}
          rowKey={plan => plan.id}
          columns={[
            {
              key: 'plan',
              header: t('plan'),
              render: plan => (
                <>
                  <Link to={`/ex/admin/plans/${plan.id}`} dir="auto">
                    {name(shownVersion(plan))}
                  </Link>
                  <small dir="ltr">{plan.code}</small>
                </>
              ),
            },
            { key: 'price', header: t('price'), render: plan => priced(shownVersion(plan)) },
            ...PLAN_FEATURES.map(feature => ({
              key: feature,
              header: label('plans.feature', feature),
              render: (plan: IPlanEx) => value(shownVersion(plan).values.find(v => v.feature === feature)),
            })),
            { key: 'clinics', header: t('clinics'), numeric: true, render: plan => number(plan.clinics) },
            { key: 'monthly', header: t('monthly'), numeric: true, render: plan => money(plan.monthly) },
            {
              key: 'status',
              header: t('statusTitle'),
              render: plan => (
                <>
                  {status(plan)}
                  {plan.versions.some(v => v.status === 'DRAFT') && <small>{t('hasDraft')}</small>}
                </>
              ),
            },
          ]}
        />
      </LoadingEx>
    </>
  );
};

export default PlansEx;

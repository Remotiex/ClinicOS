import React, { useState } from 'react';
import { Badge, Button } from 'react-bootstrap';
import { translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import axios from 'axios';

import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { FieldEx } from 'app/ex/ui/field.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PageHeaderEx } from 'app/ex/ui/page-header.ex';
import { ReasonDialogEx } from 'app/ex/ui/reason-dialog.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';

import { PlanFormEx } from './plan-form.ex';
import { IPlanEx, IPlanVersionEx, PLAN_FEATURES, sameValue, shownVersion } from './plan.model.ex';
import { PLANS_ADDRESS } from './plans.ex';
import { usePlanTextEx } from './use-plan-text.ex';

const ERRORS = ['error.draftchanged', 'error.invalidday', 'error.notscheduled', 'error.lastpackage'];

type Asking = 'publish' | 'deleteDraft' | 'withdraw' | 'stopSelling' | 'sell';

const BackEx = () => {
  const { t } = usePlanTextEx();
  return (
    <Link className="back-ex" to="/ex/admin/plans">
      {t('title')}
    </Link>
  );
};

/** Route: /ex/admin/plans/new */
export const NewPlanEx = () => {
  const { t } = usePlanTextEx();
  const navigate = useNavigate();
  return (
    <>
      <BackEx />
      <PageHeaderEx title={t('new')} subtitle={t('newSubtitle')} />
      <PlanFormEx onSaved={plan => navigate(`/ex/admin/plans/${plan.id}`)} onClose={() => navigate('/ex/admin/plans')} />
    </>
  );
};

/** One plan: its next version beside the one on sale, and every version it ever had. Route: /ex/admin/plans/:planId */
export const PlanEx = () => {
  const { planId = '' } = useParams();
  const { admin, date, day, label, money, name, number, priced, t, value } = usePlanTextEx();
  const url = `${PLANS_ADDRESS}/${encodeURIComponent(planId)}`;
  const { data: plan, reload, ...state } = useFetchEx<IPlanEx>(url);
  const [editing, setEditing] = useState(false);
  const [asking, setAsking] = useState<Asking | null>(null);
  const [startDay, setStartDay] = useState('');

  if (!plan) {
    return (
      <>
        <BackEx />
        <LoadingEx {...state} reload={reload} hasData={false}>
          {null}
        </LoadingEx>
      </>
    );
  }

  const current = plan.versions.find(v => v.status === 'CURRENT');
  const next = plan.versions.find(v => v.status === 'DRAFT' || v.status === 'SCHEDULED');
  const older = plan.versions.filter(v => v.status === 'OLD').reduce((sum, v) => sum + v.clinics, 0);

  const done = () => {
    setAsking(null);
    setEditing(false);
    reload();
  };
  const confirm = async (reason: string) => {
    if (asking === 'publish') {
      await axios.post(`${url}/publish`, { revision: next?.revision, from: startDay || null });
    } else if (asking === 'deleteDraft') {
      await axios.delete(`${url}/draft?revision=${next?.revision}`);
    } else if (asking === 'withdraw') {
      await axios.post(`${url}/withdraw`);
    } else {
      await axios.put(`${url}/sale`, { onSale: asking === 'sell', reason });
    }
    done();
  };

  const lines: { key: string; title: string; show: (v: IPlanVersionEx) => React.ReactNode; same: boolean; built: boolean }[] = [
    { key: 'nameAr', title: t('form.nameAr'), show: v => <bdi>{v.nameAr}</bdi>, same: current?.nameAr === next?.nameAr, built: true },
    { key: 'nameEn', title: t('form.nameEn'), show: v => <bdi>{v.nameEn}</bdi>, same: current?.nameEn === next?.nameEn, built: true },
    {
      key: 'price',
      title: t('price'),
      show: v => priced(v),
      same: current?.price === next?.price && current?.billingInterval === next?.billingInterval,
      built: true,
    },
    ...PLAN_FEATURES.map(feature => {
      const of = (v?: IPlanVersionEx) => v?.values.find(item => item.feature === feature);
      return {
        key: feature,
        title: label('plans.feature', feature),
        show: (v: IPlanVersionEx) => value(of(v)),
        same: sameValue(of(current), of(next)),
        built: of(next ?? current)?.built ?? false,
      };
    }),
  ];

  return (
    <LoadingEx {...state} reload={reload} hasData>
      <BackEx />
      <PageHeaderEx
        title={name(shownVersion(plan))}
        subtitle={t('summary', { clinics: number(plan.clinics), monthly: money(plan.monthly) })}
      />
      {!plan.onSale && <p className="note-ex">{t('notSoldNote')}</p>}

      {editing ? (
        <PlanFormEx plan={plan} onSaved={done} onClose={() => setEditing(false)} />
      ) : (
        <section className="section-ex">
          <h2>{t(next ? 'compare' : 'includes')}</h2>
          <DataTableEx
            caption={t(next ? 'compare' : 'includes')}
            empty=""
            rows={lines}
            rowKey={line => line.key}
            columns={[
              {
                key: 'what',
                header: t('what'),
                render: line => (
                  <>
                    {line.title}
                    {!line.built && <small>{t('notBuilt')}</small>}
                  </>
                ),
              },
              ...(current ? [{ key: 'now', header: t('now'), render: (line: (typeof lines)[number]) => line.show(current) }] : []),
              ...(next
                ? [
                    {
                      key: 'next',
                      header: next.onSaleFrom ? t('from', { day: day(next.onSaleFrom) }) : t('draft'),
                      render: (line: (typeof lines)[number]) =>
                        line.same || !current ? line.show(next) : <strong className="changed-ex">{line.show(next)}</strong>,
                    },
                  ]
                : []),
            ]}
          />
          {next && <p className="note-ex">{t('savedBy', { who: next.updatedBy, day: date(next.updatedAt) })}</p>}
          {admin && (
            <div className="row-actions-ex">
              {next?.status === 'SCHEDULED' ? (
                <Button variant="outline-primary" onClick={() => setAsking('withdraw')}>
                  {t('withdraw.do')}
                </Button>
              ) : (
                <>
                  {next && <Button onClick={() => setAsking('publish')}>{t('publish.do')}</Button>}
                  <Button variant="outline-primary" onClick={() => setEditing(true)}>
                    {t(next ? 'editDraft' : 'edit')}
                  </Button>
                  {next && current && (
                    <Button variant="outline-danger" onClick={() => setAsking('deleteDraft')}>
                      {t('deleteDraft.do')}
                    </Button>
                  )}
                </>
              )}
              {current && (
                <Button variant="outline-primary" onClick={() => setAsking(plan.onSale ? 'stopSelling' : 'sell')}>
                  {t(plan.onSale ? 'stopSelling.do' : 'sell.do')}
                </Button>
              )}
            </div>
          )}
        </section>
      )}

      {older > 0 && (
        <section className="section-ex">
          <h2>{t('older')}</h2>
          <p>{t('olderNote', { clinics: number(older) })}</p>
          <Link className="btn btn-outline-primary" to={`/ex/admin/plans/${plan.id}/clinics`}>
            {t('seeOlder')}
          </Link>
        </section>
      )}

      <section className="section-ex">
        <h2>{t('history')}</h2>
        <DataTableEx
          caption={t('history')}
          empty=""
          rows={plan.versions}
          rowKey={v => v.id}
          columns={[
            {
              key: 'version',
              header: t('version'),
              render: v => (
                <>
                  {number(v.versionNo)}{' '}
                  <Badge className={v.status === 'CURRENT' ? 'badge-ex-good' : 'badge-ex-off'}>{label('plans.status', v.status)}</Badge>
                </>
              ),
            },
            { key: 'price', header: t('price'), render: v => priced(v) },
            {
              key: 'values',
              header: t('includes'),
              render: v => (
                <ul className="plain-ex">
                  {v.values.map(item => (
                    <li key={item.feature}>
                      {label('plans.feature', item.feature)}: {value(item)}
                    </li>
                  ))}
                </ul>
              ),
            },
            { key: 'from', header: t('onSaleFrom'), render: v => (v.onSaleFrom ? day(v.onSaleFrom) : '—') },
            {
              key: 'by',
              header: translate('exConsole.audit.who'),
              render: v => (
                <bdi>
                  {(v.publishedBy ?? v.updatedBy) === 'system'
                    ? translate('exConsole.subscription.system')
                    : (v.publishedBy ?? v.updatedBy)}
                </bdi>
              ),
            },
            { key: 'clinics', header: t('clinics'), numeric: true, render: v => number(v.clinics) },
          ]}
        />
      </section>

      {asking && (
        <ReasonDialogEx
          title={t(`${asking}.title`)}
          body={t(`${asking}.body`)}
          confirm={t(`${asking}.do`)}
          destructive={asking === 'deleteDraft'}
          askReason={asking === 'sell' || asking === 'stopSelling'}
          knownErrors={ERRORS}
          onConfirm={confirm}
          onClose={() => setAsking(null)}
        >
          {asking === 'publish' && (
            <FieldEx id="publish-from" title={t('publish.from')} hint={t('publish.fromHint')}>
              <input
                id="publish-from"
                className="form-control"
                type="date"
                aria-describedby="publish-from-hint"
                value={startDay}
                onChange={event => setStartDay(event.target.value)}
              />
            </FieldEx>
          )}
        </ReasonDialogEx>
      )}
    </LoadingEx>
  );
};

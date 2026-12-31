import React, { useState } from 'react';
import { Button } from 'react-bootstrap';
import { Link, useParams } from 'react-router';

import axios from 'axios';

import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PageHeaderEx } from 'app/ex/ui/page-header.ex';
import { ReasonDialogEx } from 'app/ex/ui/reason-dialog.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';

import { IPlanEx, IPlanMoveEx, shownVersion } from './plan.model.ex';
import { PLANS_ADDRESS } from './plans.ex';
import { usePlanTextEx } from './use-plan-text.ex';

const ERRORS = [
  'error.versionchanged',
  'error.changewaiting',
  'error.moveinvoiced',
  'error.nomove',
  'error.sameplan',
  'error.nextplanpaid',
];

/** Clinics that still have an older version of a plan. Route: /ex/admin/plans/:planId/clinics */
export const PlanClinicsEx = () => {
  const { planId = '' } = useParams();
  const { admin, day, label, money, name, number, priced, t } = usePlanTextEx();
  const url = `${PLANS_ADDRESS}/${encodeURIComponent(planId)}`;
  const { data: plan } = useFetchEx<IPlanEx>(url);
  const { data: clinics, reload, ...state } = useFetchEx<IPlanMoveEx[]>(`${url}/moves`);
  const [chosen, setChosen] = useState<number[]>([]);
  const [asking, setAsking] = useState<'move' | IPlanMoveEx | null>(null);
  const current = plan && shownVersion(plan);
  const movable = clinics?.filter(c => !c.waiting) ?? [];

  const toggle = (id: number) => setChosen(old => (old.includes(id) ? old.filter(c => c !== id) : [...old, id]));
  const confirm = async (reason: string) => {
    if (asking === 'move') {
      await axios.post(`${url}/moves`, { versionId: current?.id, clinicIds: chosen, reason });
    } else {
      await axios.delete(`${url}/moves/${asking?.clinicId}`);
    }
    setAsking(null);
    setChosen([]);
    reload();
  };

  const when = (c: IPlanMoveEx) => {
    if (c.waiting === 'OTHER') {
      return t('moves.other');
    }
    if (c.atOnce) {
      return t('moves.atOnce');
    }
    return (
      <>
        {c.from ? day(c.from) : '—'}
        {c.waiting === 'MOVE' && <small>{t('moves.waiting')}</small>}
      </>
    );
  };

  return (
    <>
      <Link className="back-ex" to={`/ex/admin/plans/${planId}`}>
        {current ? name(current) : t('title')}
      </Link>
      <PageHeaderEx title={t('older')} subtitle={current && t('moves.subtitle', { price: priced(current) })} />
      <LoadingEx {...state} reload={reload} hasData={!!clinics}>
        {admin && movable.length > 0 && (
          <div className="row-actions-ex moves-ex-actions">
            <Button disabled={chosen.length === 0} onClick={() => setAsking('move')}>
              {t('moves.do', { clinics: number(chosen.length) })}
            </Button>
            <Button
              variant="outline-primary"
              onClick={() => setChosen(chosen.length === movable.length ? [] : movable.map(c => c.clinicId))}
            >
              {t(chosen.length === movable.length ? 'moves.none' : 'moves.all')}
            </Button>
          </div>
        )}
        <DataTableEx
          caption={t('older')}
          empty={t('moves.empty')}
          rows={clinics ?? []}
          rowKey={c => c.clinicId}
          columns={[
            {
              key: 'clinic',
              header: t('moves.clinic'),
              render: c => (
                <div className="moves-ex-clinic">
                  {admin && !c.waiting && (
                    <input
                      type="checkbox"
                      aria-label={t('moves.choose', { clinic: c.clinicName })}
                      checked={chosen.includes(c.clinicId)}
                      onChange={() => toggle(c.clinicId)}
                    />
                  )}
                  <Link to={`/ex/admin/clinics/${c.clinicId}/subscription`} dir="auto">
                    {c.clinicName}
                  </Link>
                </div>
              ),
            },
            { key: 'status', header: t('statusTitle'), render: c => label('subscription.status', c.status) },
            { key: 'version', header: t('version'), numeric: true, render: c => number(c.versionNo) },
            { key: 'old', header: t('moves.pays'), numeric: true, render: c => money(c.price) },
            { key: 'new', header: t('moves.willPay'), numeric: true, render: () => (current ? money(current.price) : '—') },
            { key: 'from', header: t('moves.from'), render: when },
            {
              key: 'over',
              header: t('moves.over'),
              render: c => (c.over.length === 0 ? '—' : c.over.map(feature => <div key={feature}>{label('plans.feature', feature)}</div>)),
            },
            ...(admin && clinics?.some(c => c.waiting === 'MOVE')
              ? [
                  {
                    key: 'actions',
                    header: t('moves.actions'),
                    render: (c: IPlanMoveEx) =>
                      c.waiting === 'MOVE' ? (
                        <Button variant="outline-primary" onClick={() => setAsking(c)}>
                          {t('moves.cancel.do')}
                        </Button>
                      ) : (
                        '—'
                      ),
                  },
                ]
              : []),
          ]}
        />
        {clinics?.some(c => c.over.length > 0) && <p className="note-ex">{t('moves.overNote')}</p>}
      </LoadingEx>

      {asking && (
        <ReasonDialogEx
          title={t(asking === 'move' ? 'moves.title' : 'moves.cancel.title')}
          body={asking === 'move' ? t('moves.body') : t('moves.cancel.body', { clinic: asking.clinicName })}
          confirm={asking === 'move' ? t('moves.do', { clinics: number(chosen.length) }) : t('moves.cancel.do')}
          askReason={asking === 'move'}
          knownErrors={ERRORS}
          onConfirm={confirm}
          onClose={() => setAsking(null)}
        />
      )}
    </>
  );
};

export default PlanClinicsEx;

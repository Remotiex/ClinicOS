import React, { useState } from 'react';
import { Button } from 'react-bootstrap';
import { translate } from 'react-jhipster';

import axios from 'axios';

import { FieldEx } from 'app/ex/ui/field.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PageHeaderEx } from 'app/ex/ui/page-header.ex';
import { ReasonDialogEx } from 'app/ex/ui/reason-dialog.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';

import { ISubscriptionSettingsEx } from './plan.model.ex';
import { usePlanTextEx } from './use-plan-text.ex';

const ADDRESS = 'api/admin/ex/subscription-settings';

/** How long new clinics can try Clinic OS, and how long an unpaid one can still work. Route: /ex/admin/trial */
export const TrialSettingsEx = () => {
  const { admin, date, number, t } = usePlanTextEx();
  const { data, reload, ...state } = useFetchEx<ISubscriptionSettingsEx>(ADDRESS);
  const [editing, setEditing] = useState(false);
  return (
    <>
      <PageHeaderEx title={t('trial.title')} subtitle={t('trial.subtitle')} />
      <LoadingEx {...state} reload={reload} hasData={!!data}>
        {data && (
          <section className="section-ex">
            <dl className="facts-ex">
              <div>
                <dt>{t('trial.trialDays')}</dt>
                <dd>{number(data.trialDays)}</dd>
              </div>
              <div>
                <dt>{t('trial.graceDays')}</dt>
                <dd>{number(data.graceDays)}</dd>
              </div>
              <div>
                <dt>{t('switches.last')}</dt>
                <dd>
                  <bdi>{data.updatedBy === 'system' ? translate('exConsole.subscription.system') : data.updatedBy}</bdi>{' '}
                  {date(data.updatedAt)}
                </dd>
              </div>
            </dl>
            <ul>
              <li>{t('trial.newOnly')}</li>
              <li>{t('trial.longerGrace')}</li>
              <li>{t('trial.shorterGrace')}</li>
              <li>{t('trial.landing')}</li>
            </ul>
            {admin && <Button onClick={() => setEditing(true)}>{t('trial.do')}</Button>}
          </section>
        )}
      </LoadingEx>
      {editing && data && (
        <TrialDialog
          settings={data}
          onClose={() => setEditing(false)}
          onDone={() => {
            setEditing(false);
            reload();
          }}
        />
      )}
    </>
  );
};

const TrialDialog = ({ settings, onDone, onClose }: { settings: ISubscriptionSettingsEx; onDone: () => void; onClose: () => void }) => {
  const { t } = usePlanTextEx();
  const [trialDays, setTrialDays] = useState(String(settings.trialDays));
  const [graceDays, setGraceDays] = useState(String(settings.graceDays));
  const fields = [
    { id: 'trialDays', value: trialDays, set: setTrialDays, min: 1, max: 90 },
    { id: 'graceDays', value: graceDays, set: setGraceDays, min: 0, max: 30 },
  ];
  return (
    <ReasonDialogEx
      title={t('trial.title')}
      body={t('trial.body')}
      confirm={t('trial.save')}
      knownErrors={[]}
      onClose={onClose}
      onConfirm={async reason => {
        await axios.put(ADDRESS, { trialDays: Number(trialDays), graceDays: Number(graceDays), reason });
        onDone();
      }}
    >
      {fields.map(({ id, value, set, min, max }) => (
        <FieldEx key={id} id={id} title={t(`trial.${id}`)}>
          <input
            id={id}
            className="form-control"
            type="number"
            min={min}
            max={max}
            required
            value={value}
            onChange={event => set(event.target.value)}
          />
        </FieldEx>
      ))}
    </ReasonDialogEx>
  );
};

export default TrialSettingsEx;

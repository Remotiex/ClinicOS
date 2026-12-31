import React, { useState } from 'react';
import { Badge, Button } from 'react-bootstrap';

import axios from 'axios';

import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { FieldEx } from 'app/ex/ui/field.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PageHeaderEx } from 'app/ex/ui/page-header.ex';
import { ReasonDialogEx } from 'app/ex/ui/reason-dialog.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';

import { IClinicRowEx } from '../clinics/clinic.model.ex';

import { IAppReleaseEx, IFeatureEx, SWITCH_MODES } from './plan.model.ex';
import { usePlanTextEx } from './use-plan-text.ex';

const FEATURES = 'api/admin/ex/features';
const RELEASES = 'api/admin/ex/app-releases';

/** Turning a feature off for a fault or a gradual start, apart from who paid for it. Route: /ex/admin/features */
export const FeaturesEx = () => {
  const { admin, date, label, number, t } = usePlanTextEx();
  const { data: all, reload, ...state } = useFetchEx<IFeatureEx[]>(FEATURES);
  const { data: releases, reload: reloadReleases, ...releaseState } = useFetchEx<IAppReleaseEx[]>(RELEASES);
  const [switching, setSwitching] = useState<IFeatureEx | null>(null);
  const [release, setRelease] = useState<IAppReleaseEx | null>(null);

  return (
    <>
      <PageHeaderEx title={t('switches.title')} subtitle={t('switches.subtitle')} />
      <section className="section-ex">
        <LoadingEx {...state} reload={reload} hasData={!!all}>
          <DataTableEx
            caption={t('switches.title')}
            empty=""
            rows={all?.filter(f => !f.counted) ?? []}
            rowKey={f => f.feature}
            columns={[
              {
                key: 'feature',
                header: t('what'),
                render: f => (
                  <>
                    {label('plans.feature', f.feature)}
                    {!f.built && <small>{t('notBuilt')}</small>}
                  </>
                ),
              },
              { key: 'included', header: t('switches.included'), numeric: true, render: f => number(f.included) },
              {
                key: 'mode',
                header: t('switches.for'),
                render: f => (
                  <>
                    <Badge className={f.mode === 'ON' ? 'badge-ex-good' : 'badge-ex-off'}>{t(`switches.mode.${f.mode}`)}</Badge>
                    {f.clinics.map(clinic => (
                      <small key={clinic.id}>
                        <bdi>{clinic.name}</bdi>
                      </small>
                    ))}
                  </>
                ),
              },
              {
                key: 'why',
                header: t('switches.last'),
                render: f =>
                  f.updatedAt ? (
                    <>
                      <bdi>{f.reason}</bdi>
                      <small>
                        <bdi>{f.updatedBy}</bdi> {date(f.updatedAt)}
                      </small>
                    </>
                  ) : (
                    '—'
                  ),
              },
              ...(admin
                ? [
                    {
                      key: 'actions',
                      header: t('moves.actions'),
                      render: (f: IFeatureEx) => (
                        <Button variant="outline-primary" onClick={() => setSwitching(f)}>
                          {t('switches.do')}
                        </Button>
                      ),
                    },
                  ]
                : []),
            ]}
          />
        </LoadingEx>
      </section>

      <section className="section-ex">
        <h2>{t('releases.title')}</h2>
        <p>{t('releases.subtitle')}</p>
        <LoadingEx {...releaseState} reload={reloadReleases} hasData={!!releases}>
          <DataTableEx
            caption={t('releases.title')}
            empty=""
            rows={releases ?? []}
            rowKey={r => r.platform}
            columns={[
              { key: 'platform', header: t('releases.platform'), render: r => label('plans.releases.name', r.platform) },
              { key: 'newest', header: t('releases.newest'), render: r => <bdi dir="ltr">{r.newestVersion ?? '—'}</bdi> },
              { key: 'oldest', header: t('releases.oldest'), render: r => <bdi dir="ltr">{r.oldestVersion ?? '—'}</bdi> },
              ...(admin
                ? [
                    {
                      key: 'actions',
                      header: t('moves.actions'),
                      render: (r: IAppReleaseEx) => (
                        <Button variant="outline-primary" onClick={() => setRelease(r)}>
                          {t('releases.do')}
                        </Button>
                      ),
                    },
                  ]
                : []),
            ]}
          />
        </LoadingEx>
      </section>

      {switching && (
        <SwitchDialog
          feature={switching}
          onClose={() => setSwitching(null)}
          onDone={() => {
            setSwitching(null);
            reload();
          }}
        />
      )}
      {release && (
        <ReleaseDialog
          release={release}
          onClose={() => setRelease(null)}
          onDone={() => {
            setRelease(null);
            reloadReleases();
          }}
        />
      )}
    </>
  );
};

interface IDialogProps {
  onDone: () => void;
  onClose: () => void;
}

const SwitchDialog = ({ feature, onDone, onClose }: IDialogProps & { feature: IFeatureEx }) => {
  const { label, t } = usePlanTextEx();
  const [mode, setMode] = useState(feature.mode);
  const [clinics, setClinics] = useState(feature.clinics);
  return (
    <ReasonDialogEx
      title={label('plans.feature', feature.feature)}
      body={t('switches.body')}
      confirm={t('switches.save')}
      knownErrors={['error.noclinics']}
      onClose={onClose}
      onConfirm={async reason => {
        await axios.put(`${FEATURES}/${feature.feature}`, { mode, clinicIds: mode === 'CHOSEN' ? clinics.map(c => c.id) : null, reason });
        onDone();
      }}
    >
      <fieldset className="entry-ex-field">
        <legend>{t('switches.for')}</legend>
        {SWITCH_MODES.map(value => (
          <label key={value} className="entry-ex-check">
            <input type="radio" name="mode" checked={mode === value} onChange={() => setMode(value)} />
            <span>{t(`switches.mode.${value}`)}</span>
          </label>
        ))}
      </fieldset>
      {mode === 'CHOSEN' && <ClinicPicker chosen={clinics} onChange={setClinics} />}
    </ReasonDialogEx>
  );
};

type Chosen = IFeatureEx['clinics'];

const ClinicPicker = ({ chosen, onChange }: { chosen: Chosen; onChange: (clinics: Chosen) => void }) => {
  const { t } = usePlanTextEx();
  const [typed, setTyped] = useState('');
  const { data } = useFetchEx<IClinicRowEx[]>(
    `api/admin/ex/clinics?${new URLSearchParams({ query: typed.trim(), filter: 'ALL', page: '0' })}`,
  );
  const found = (data ?? []).filter(row => !chosen.some(c => c.id === row.clinicId)).slice(0, 5);
  return (
    <div className="clinic-picker-ex">
      {chosen.map(clinic => (
        <label key={clinic.id} className="entry-ex-check">
          <input type="checkbox" checked onChange={() => onChange(chosen.filter(c => c.id !== clinic.id))} />
          <span dir="auto">{clinic.name}</span>
        </label>
      ))}
      <FieldEx id="clinic-search" title={t('switches.find')}>
        <input
          id="clinic-search"
          type="search"
          className="form-control"
          dir="auto"
          autoComplete="off"
          value={typed}
          onChange={event => setTyped(event.target.value)}
        />
      </FieldEx>
      {found.map(row => (
        <label key={row.clinicId} className="entry-ex-check">
          <input type="checkbox" checked={false} onChange={() => onChange([...chosen, { id: row.clinicId, name: row.name }])} />
          <span dir="auto">
            {row.name}
            {row.ownerFullName && <small> {row.ownerFullName}</small>}
          </span>
        </label>
      ))}
    </div>
  );
};

const ReleaseDialog = ({ release, onDone, onClose }: IDialogProps & { release: IAppReleaseEx }) => {
  const { label, t } = usePlanTextEx();
  const [newest, setNewest] = useState(release.newestVersion ?? '');
  const [oldest, setOldest] = useState(release.oldestVersion ?? '');
  const fields = [
    { id: 'newest', value: newest, set: setNewest },
    { id: 'oldest', value: oldest, set: setOldest },
  ];
  return (
    <ReasonDialogEx
      title={label('plans.releases.name', release.platform)}
      body={t('releases.body')}
      confirm={t('releases.save')}
      askReason={false}
      knownErrors={['error.invalidversions']}
      onClose={onClose}
      onConfirm={async () => {
        await axios.put(`${RELEASES}/${release.platform}`, { newestVersion: newest || null, oldestVersion: oldest || null });
        onDone();
      }}
    >
      {fields.map(({ id, value, set }) => (
        <FieldEx key={id} id={id} title={t(`releases.${id}`)} hint={t(`releases.${id}Hint`)}>
          <input
            id={id}
            className="form-control"
            dir="ltr"
            placeholder="1.3.0"
            pattern="\d{1,4}\.\d{1,4}\.\d{1,4}"
            autoComplete="off"
            aria-describedby={`${id}-hint`}
            value={value}
            onChange={event => set(event.target.value)}
          />
        </FieldEx>
      ))}
    </ReasonDialogEx>
  );
};

export default FeaturesEx;

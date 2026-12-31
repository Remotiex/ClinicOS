import React, { useState } from 'react';
import { Button } from 'react-bootstrap';
import { translate } from 'react-jhipster';

import axios from 'axios';

import { usePlanTextEx } from 'app/ex/plans/use-plan-text.ex';
import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { FieldEx } from 'app/ex/ui/field.ex';
import { ReasonDialogEx } from 'app/ex/ui/reason-dialog.ex';

import { IClinicFeatureEx } from './clinic.model.ex';

interface IProps {
  /** The clinic's subscription on the server. */
  url: string;
  features: IClinicFeatureEx[];
  support: boolean;
  onChanged: () => void;
}

/** What the clinic has, how much of it it uses, and why it has it. */
export const ClinicFeaturesEx = ({ url, features, support, onChanged }: IProps) => {
  const { day, label, number, t, value } = usePlanTextEx();
  const [adding, setAdding] = useState(false);
  const [ending, setEnding] = useState<IClinicFeatureEx | null>(null);
  const done = () => {
    setAdding(false);
    setEnding(null);
    onChanged();
  };
  return (
    <section className="section-ex">
      <h2>{t('clinic.title')}</h2>
      <DataTableEx
        caption={t('clinic.title')}
        empty=""
        rows={features}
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
          { key: 'allowed', header: t('clinic.allowed'), render: f => value(f) },
          {
            key: 'used',
            header: t('clinic.used'),
            numeric: true,
            render: f => (f.inUse === null || f.inUse === undefined ? '—' : number(f.inUse)),
          },
          {
            key: 'source',
            header: t('clinic.source'),
            render: f => (
              <>
                {t(`clinic.from.${f.source}`)}
                {f.exception && (
                  <>
                    <small>{f.exception.lastDay ? t('clinic.until', { day: day(f.exception.lastDay) }) : t('clinic.noEnd')}</small>
                    <small>
                      <bdi>{f.exception.reason}</bdi>
                    </small>
                    <small>
                      <bdi>{f.exception.createdBy}</bdi>
                    </small>
                  </>
                )}
              </>
            ),
          },
          ...(support && features.some(f => f.exception)
            ? [
                {
                  key: 'actions',
                  header: translate('exConsole.staff.actions'),
                  render: (f: IClinicFeatureEx) =>
                    f.exception ? (
                      <Button variant="outline-danger" onClick={() => setEnding(f)}>
                        {t('clinic.end.do')}
                      </Button>
                    ) : (
                      '—'
                    ),
                },
              ]
            : []),
        ]}
      />
      {support && (
        <div className="row-actions-ex">
          <Button variant="outline-primary" onClick={() => setAdding(true)}>
            {t('clinic.add.do')}
          </Button>
        </div>
      )}
      {adding && <ExceptionDialog url={url} features={features} onDone={done} onClose={() => setAdding(false)} />}
      {ending && (
        <ReasonDialogEx
          title={t('clinic.end.title')}
          body={t('clinic.end.body')}
          confirm={t('clinic.end.do')}
          destructive
          knownErrors={[]}
          onClose={() => setEnding(null)}
          onConfirm={async reason => {
            await axios.post(`${url}/exceptions/${ending.exception?.id}/end`, { reason });
            done();
          }}
        />
      )}
    </section>
  );
};

const ExceptionDialog = ({
  url,
  features,
  onDone,
  onClose,
}: {
  url: string;
  features: IClinicFeatureEx[];
  onDone: () => void;
  onClose: () => void;
}) => {
  const { admin, label, t } = usePlanTextEx();
  const [chosen, setChosen] = useState(features[0]);
  const [enabled, setEnabled] = useState(true);
  const [maximum, setMaximum] = useState('');
  const [lastDay, setLastDay] = useState('');
  return (
    <ReasonDialogEx
      title={t('clinic.add.title')}
      body={t(admin ? 'clinic.add.body' : 'clinic.add.bodyOps')}
      confirm={t('clinic.add.do')}
      knownErrors={['error.exceptiontoolong', 'error.invalidday']}
      onClose={onClose}
      onConfirm={async reason => {
        await axios.post(`${url}/exceptions`, {
          feature: chosen.feature,
          enabled: chosen.counted || enabled,
          maximum: chosen.counted && maximum ? Number(maximum) : null,
          lastDay: lastDay || null,
          reason,
        });
        onDone();
      }}
    >
      <fieldset className="entry-ex-field">
        <legend>{t('what')}</legend>
        {features.map(f => (
          <label key={f.feature} className="entry-ex-check">
            <input type="radio" name="feature" checked={chosen.feature === f.feature} onChange={() => setChosen(f)} />
            <span>
              {label('plans.feature', f.feature)}
              {!f.built && <small> {t('notBuilt')}</small>}
            </span>
          </label>
        ))}
      </fieldset>
      {chosen.counted ? (
        <FieldEx id="exception-maximum" title={t(`form.most.${chosen.feature}`)} hint={t('form.emptyHint')}>
          <input
            id="exception-maximum"
            className="form-control"
            type="number"
            min="1"
            max="10000"
            aria-describedby="exception-maximum-hint"
            value={maximum}
            onChange={event => setMaximum(event.target.value)}
          />
        </FieldEx>
      ) : (
        <fieldset className="entry-ex-field">
          <legend>{t('clinic.allowed')}</legend>
          {[true, false].map(option => (
            <label key={String(option)} className="entry-ex-check">
              <input type="radio" name="enabled" checked={enabled === option} onChange={() => setEnabled(option)} />
              <span>{t(option ? 'on' : 'off')}</span>
            </label>
          ))}
        </fieldset>
      )}
      <FieldEx id="exception-last-day" title={t('clinic.lastDay')} hint={admin ? t('clinic.lastDayHint') : undefined}>
        <input
          id="exception-last-day"
          className="form-control"
          type="date"
          required={!admin}
          aria-describedby={admin ? 'exception-last-day-hint' : undefined}
          value={lastDay}
          onChange={event => setLastDay(event.target.value)}
        />
      </FieldEx>
    </ReasonDialogEx>
  );
};

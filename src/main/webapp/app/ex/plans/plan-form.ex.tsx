import React, { useState } from 'react';
import { Alert, Button } from 'react-bootstrap';

import axios from 'axios';

import { serverErrorEx } from 'app/ex/console/server-error.ex';
import { FieldEx } from 'app/ex/ui/field.ex';

import { IPlanEx, IPlanVersionEx, PLAN_FEATURES, PlanFeature } from './plan.model.ex';
import { PLANS_ADDRESS } from './plans.ex';
import { usePlanTextEx } from './use-plan-text.ex';

const ERRORS = ['error.draftchanged', 'error.versionscheduled', 'error.codeexists', 'error.invalidvalues'];
const COUNTED: PlanFeature[] = ['DOCTORS', 'BRANCHES'];
const BUILT: PlanFeature[] = ['DOCTORS'];

interface IProps {
  /** The plan whose next version this is, or nothing for a new plan. */
  plan?: IPlanEx;
  onSaved: (plan: IPlanEx) => void;
  onClose: () => void;
}

/** The whole next version of a plan. Saving makes a draft, which nobody can buy before it is published. */
export const PlanFormEx = ({ plan, onSaved, onClose }: IProps) => {
  const { label, t } = usePlanTextEx();
  const draft = plan?.versions.find(v => v.status === 'DRAFT');
  const from: IPlanVersionEx | undefined = draft ?? plan?.versions[0];
  const [code, setCode] = useState('');
  const [nameAr, setNameAr] = useState(from?.nameAr ?? '');
  const [nameEn, setNameEn] = useState(from?.nameEn ?? '');
  const [billingInterval, setBillingInterval] = useState(from?.billingInterval ?? 'MONTHLY');
  const [price, setPrice] = useState(from ? String(from.price) : '');
  const [on, setOn] = useState<PlanFeature[]>(from?.values.filter(v => v.enabled).map(v => v.feature) ?? []);
  const [limits, setLimits] = useState<Partial<Record<PlanFeature, string>>>(
    Object.fromEntries(from?.values.map(v => [v.feature, v.maximum ? String(v.maximum) : '']) ?? []),
  );
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    setSaving(true);
    setError('');
    const body = {
      revision: draft?.revision ?? null,
      nameAr,
      nameEn,
      billingInterval,
      price: Number(price),
      values: PLAN_FEATURES.map(feature => ({
        feature,
        enabled: COUNTED.includes(feature) || on.includes(feature),
        maximum: COUNTED.includes(feature) && limits[feature] ? Number(limits[feature]) : null,
      })),
    };
    try {
      const { data } = plan
        ? await axios.put<IPlanEx>(`${PLANS_ADDRESS}/${plan.id}/draft`, body)
        : await axios.post<IPlanEx>(PLANS_ADDRESS, { code, draft: body });
      onSaved(data);
    } catch (e) {
      setError(serverErrorEx(e, ERRORS));
      setSaving(false);
    }
  };

  return (
    <form className="section-ex notice-form-ex" data-cy="planForm" onSubmit={submit}>
      <h2>{t(plan ? 'form.edit' : 'new')}</h2>
      {error && <Alert variant="danger">{error}</Alert>}
      {!plan && (
        <FieldEx id="plan-code" title={t('form.code')} hint={t('form.codeHint')}>
          <input
            id="plan-code"
            className="form-control"
            dir="ltr"
            required
            maxLength={30}
            pattern="[A-Z][A-Z0-9_]+"
            autoComplete="off"
            aria-describedby="plan-code-hint"
            value={code}
            onChange={event => setCode(event.target.value.toUpperCase())}
          />
        </FieldEx>
      )}
      <FieldEx id="plan-name-ar" title={t('form.nameAr')}>
        <input
          id="plan-name-ar"
          className="form-control"
          dir="rtl"
          required
          maxLength={80}
          pattern=".*\S.*"
          value={nameAr}
          onChange={event => setNameAr(event.target.value)}
        />
      </FieldEx>
      <FieldEx id="plan-name-en" title={t('form.nameEn')}>
        <input
          id="plan-name-en"
          className="form-control"
          dir="ltr"
          required
          maxLength={80}
          pattern=".*\S.*"
          value={nameEn}
          onChange={event => setNameEn(event.target.value)}
        />
      </FieldEx>
      <fieldset className="entry-ex-field">
        <legend>{t('form.interval')}</legend>
        {(['MONTHLY', 'YEARLY'] as const).map(value => (
          <label key={value} className="entry-ex-check">
            <input type="radio" name="interval" checked={billingInterval === value} onChange={() => setBillingInterval(value)} />
            <span>{label('subscription.interval', value)}</span>
          </label>
        ))}
      </fieldset>
      <FieldEx id="plan-price" title={t('form.price')}>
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
      </FieldEx>
      {PLAN_FEATURES.map(feature => {
        const later = BUILT.includes(feature) ? '' : t('notBuilt');
        return COUNTED.includes(feature) ? (
          <FieldEx
            key={feature}
            id={feature}
            title={t(`form.most.${feature}`)}
            hint={[t('form.emptyHint'), later].filter(Boolean).join(' ')}
          >
            <input
              id={feature}
              className="form-control"
              type="number"
              min="1"
              max="10000"
              aria-describedby={`${feature}-hint`}
              value={limits[feature] ?? ''}
              onChange={event => setLimits(old => ({ ...old, [feature]: event.target.value }))}
            />
          </FieldEx>
        ) : (
          <div key={feature} className="entry-ex-field">
            <label className="entry-ex-check">
              <input
                type="checkbox"
                aria-describedby={later ? `${feature}-hint` : undefined}
                checked={on.includes(feature)}
                onChange={() => setOn(old => (old.includes(feature) ? old.filter(f => f !== feature) : [...old, feature]))}
              />
              <span>{label('plans.feature', feature)}</span>
            </label>
            {later && <small id={`${feature}-hint`}>{later}</small>}
          </div>
        );
      })}
      <div className="row-actions-ex">
        <Button type="submit" disabled={saving}>
          {t('form.save')}
        </Button>
        <Button variant="outline-primary" onClick={onClose} disabled={saving}>
          {t('form.cancel')}
        </Button>
      </div>
    </form>
  );
};

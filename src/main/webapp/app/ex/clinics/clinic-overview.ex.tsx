import React from 'react';
import { Translate, translate } from 'react-jhipster';

import { faCheck, faXmark } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { useFormatEx } from 'app/ex/ui/use-format.ex';

import { IClinicOverviewEx, ICompensationEx, SETUP_STEPS } from './clinic.model.ex';

/** The app stores these as JSON text. One that doesn't parse shows as empty instead of breaking the page. */
const parse = (json?: string | null): Record<string, any> => {
  try {
    return JSON.parse(json ?? '{}') ?? {};
  } catch {
    return {};
  }
};

const Section = ({ title, children }: { title: string; children: React.ReactNode }) => (
  <section className="section-ex">
    <h2>{title}</h2>
    {children}
  </section>
);

const Facts = ({ facts }: { facts: [title: string, value: React.ReactNode][] }) => (
  <dl className="facts-ex">
    {facts.map(([title, value]) => (
      <div key={title}>
        <dt>{title}</dt>
        <dd>
          <bdi>{value || '—'}</bdi>
        </dd>
      </div>
    ))}
  </dl>
);

export const ClinicOverviewEx = ({ overview }: { overview: IClinicOverviewEx }) => {
  const { day, label, money, number, time, weekday } = useFormatEx();
  const { summary, settings, activePolicy, staff, services, shifts, compensation } = overview;
  const t = (key: string, values?: Record<string, unknown>) => translate(`exConsole.clinic.${key}`, values);
  const status = (active?: boolean | null) => label('value.status', active ? 'ACTIVE' : 'DEACTIVATED');
  const policy = parse(activePolicy?.contentJson);

  const terms = (agreement: ICompensationEx) => {
    const params = parse(agreement.paramsJson);
    const parts: string[] = [];
    if (params.doctor_pct !== undefined) {
      parts.push(t('percentage', { percent: number(Number(params.doctor_pct)) }));
    }
    Object.entries(params.by_kind ?? {}).forEach(([kind, percent]) =>
      parts.push(t('percentageKind', { kind: label('value.kind', kind.toUpperCase()), percent: number(Number(percent)) })),
    );
    if (params.rent_per_shift !== undefined) {
      parts.push(t('rent', { amount: money(Number(params.rent_per_shift)) }));
    }
    return parts.map(part => <small key={part}>{part}</small>);
  };

  return (
    <>
      <Section title={t('setup')}>
        <ul className="steps-ex">
          {SETUP_STEPS.map(step => (
            <li key={step} className={summary.setup[step] ? 'steps-ex-done' : undefined}>
              <FontAwesomeIcon icon={summary.setup[step] ? faCheck : faXmark} fixedWidth aria-hidden />
              <span>{label('step', step)}</span>
              <small>{summary.setup[step] ? t('stepDone') : t('stepMissing')}</small>
            </li>
          ))}
        </ul>
      </Section>

      <Section title={t('details')}>
        <Facts
          facts={[
            [t('specialty'), settings.specialty],
            [t('address'), settings.address],
            [t('phone'), settings.phone && <bdi dir="ltr">{settings.phone}</bdi>],
            [t('whatsapp'), settings.whatsappNumber && <bdi dir="ltr">{settings.whatsappNumber}</bdi>],
            [t('confirmation'), label('value.confirmation', settings.confirmationMode)],
            [t('queue'), label('value.queue', settings.queuePolicy)],
          ]}
        />
      </Section>

      <Section title={label('step', 'services')}>
        <DataTableEx
          caption={label('step', 'services')}
          empty={t('noServices')}
          rows={services}
          rowKey={service => service.id}
          columns={[
            {
              key: 'name',
              header: t('service'),
              render: service => (
                <>
                  <span dir="auto">{service.nameAr}</span>
                  <small>{label('value.kind', service.kind)}</small>
                </>
              ),
            },
            { key: 'price', header: t('price'), render: service => money(service.price) },
            {
              key: 'followup',
              header: t('followup'),
              render: service =>
                service.followupWindowDays
                  ? t('followupValue', { price: money(service.followupPrice ?? 0), days: number(service.followupWindowDays) })
                  : '—',
            },
            {
              key: 'doctor',
              header: t('doctor'),
              render: service => (service.doctorMemberId ? <bdi>{service.doctorName ?? '—'}</bdi> : t('wholeClinic')),
            },
            { key: 'status', header: t('status'), render: service => status(service.active) },
          ]}
        />
      </Section>

      <Section title={label('step', 'shifts')}>
        <DataTableEx
          caption={label('step', 'shifts')}
          empty={t('noShifts')}
          rows={shifts}
          rowKey={shift => shift.id}
          columns={[
            { key: 'doctor', header: t('doctor'), render: shift => <bdi>{shift.doctorName ?? '—'}</bdi> },
            { key: 'day', header: t('day'), render: shift => weekday(shift.weekday) },
            {
              key: 'time',
              header: t('time'),
              render: shift => (
                <span className="text-nowrap">
                  {time(shift.startTime)} – {time(shift.endTime)}
                </span>
              ),
            },
            { key: 'capacity', header: t('capacity'), render: shift => number(shift.capacity) },
            { key: 'booking', header: t('booking'), render: shift => label('value.booking', shift.bookingMode) },
            { key: 'status', header: t('status'), render: shift => status(shift.active) },
          ]}
        />
      </Section>

      <Section title={label('step', 'pay')}>
        <DataTableEx
          caption={label('step', 'pay')}
          empty={t('noPay')}
          rows={compensation}
          rowKey={agreement => agreement.id}
          columns={[
            {
              key: 'doctor',
              header: t('doctor'),
              render: agreement => <bdi>{staff.find(member => member.memberId === agreement.doctorMemberId)?.fullName ?? '—'}</bdi>,
            },
            {
              key: 'model',
              header: t('model'),
              render: agreement => (
                <>
                  {label('value.model', agreement.model)}
                  {terms(agreement)}
                </>
              ),
            },
            { key: 'collects', header: t('collects'), render: agreement => label('value.collects', agreement.collectionBy) },
            { key: 'from', header: t('from'), render: agreement => day(agreement.effectiveFrom) },
            { key: 'until', header: t('until'), render: agreement => (agreement.effectiveTo ? day(agreement.effectiveTo) : t('now')) },
          ]}
        />
      </Section>

      <Section title={label('step', 'policy')}>
        {activePolicy ? (
          <Facts
            facts={[
              [t('policyWindow'), policy.cancellationWindowHours && t('policyHours', { hours: number(policy.cancellationWindowHours) })],
              [t('policyDeposit'), translate(`exConsole.common.${policy.depositRequired ? 'yes' : 'no'}`)],
              [t('policyNotes'), policy.notes],
            ]}
          />
        ) : (
          <p className="table-ex-empty">
            <Translate contentKey="exConsole.clinic.noPolicy">No booking policy yet.</Translate>
          </p>
        )}
      </Section>
    </>
  );
};

export default ClinicOverviewEx;

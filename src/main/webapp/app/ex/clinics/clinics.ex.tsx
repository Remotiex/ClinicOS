import React, { useState } from 'react';
import { Badge, Button } from 'react-bootstrap';
import { Translate, translate } from 'react-jhipster';
import { Link, useSearchParams } from 'react-router';

import { ChoicesEx } from 'app/ex/ui/choices.ex';
import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PageHeaderEx } from 'app/ex/ui/page-header.ex';
import { PagerEx } from 'app/ex/ui/pager.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';
import { useFormatEx } from 'app/ex/ui/use-format.ex';

import { IClinicRowEx, SETUP_STEPS } from './clinic.model.ex';

const FILTERS = ['ALL', 'READY', 'SETUP_UNFINISHED', 'IDLE'] as const;
type Filter = (typeof FILTERS)[number];

const UNPAID = ['PAST_DUE', 'READ_ONLY'];

/** The search, filter and page live in the address, so "back" from a clinic returns to the same list. */
export const ClinicsEx = () => {
  const { date, day, label } = useFormatEx();
  const [params, setParams] = useSearchParams();
  const query = params.get('query') ?? '';
  const filter = FILTERS.find(f => f === params.get('filter')) ?? 'ALL';
  const page = Math.max(0, Math.trunc(Number(params.get('page'))) || 0);
  const [typed, setTyped] = useState(query);
  const { data, total, ...state } = useFetchEx<IClinicRowEx[]>(
    `api/admin/ex/clinics?${new URLSearchParams({ query, filter, page: String(page) })}`,
  );

  const show = (next: { query?: string; filter?: Filter; page?: number }) => {
    const wanted = { query, filter, page: 0, ...next };
    const address: Record<string, string> = {};
    if (wanted.query) {
      address.query = wanted.query;
    }
    if (wanted.filter !== 'ALL') {
      address.filter = wanted.filter;
    }
    if (wanted.page > 0) {
      address.page = String(wanted.page);
    }
    setParams(address);
  };

  const search = (event: React.FormEvent) => {
    event.preventDefault();
    show({ query: typed.trim() });
  };

  const setup = (row: IClinicRowEx) => {
    const missing = SETUP_STEPS.filter(step => !row.setup[step]);
    if (missing.length === 0) {
      return (
        <Badge className="badge-ex-good">
          <Translate contentKey="exConsole.clinics.ready">Ready</Translate>
        </Badge>
      );
    }
    const steps = missing.map(step => label('step', step)).join(translate('exConsole.common.separator'));
    return translate('exConsole.clinics.missing', { steps });
  };

  return (
    <>
      <PageHeaderEx title={<Translate contentKey="exConsole.clinics.title">Clinics</Translate>} />
      <div className="toolbar-ex">
        <form role="search" onSubmit={search}>
          <input
            type="search"
            className="form-control"
            dir="auto"
            aria-label={translate('exConsole.clinics.search')}
            placeholder={translate('exConsole.clinics.search')}
            value={typed}
            onChange={event => setTyped(event.target.value)}
          />
          <Button type="submit">
            <Translate contentKey="exConsole.clinics.submitSearch">Search</Translate>
          </Button>
        </form>
        <ChoicesEx
          label={translate('exConsole.clinics.filter.label')}
          options={FILTERS.map(value => ({ value, text: label('clinics.filter', value) }))}
          value={filter}
          onChange={value => show({ filter: value })}
        />
      </div>
      <LoadingEx {...state} hasData={!!data}>
        <DataTableEx
          caption={translate('exConsole.clinics.title')}
          empty={translate('exConsole.clinics.empty')}
          rows={data ?? []}
          rowKey={row => row.clinicId}
          columns={[
            {
              key: 'clinic',
              header: translate('exConsole.common.clinic'),
              render: row => (
                <>
                  <Link to={`/ex/admin/clinics/${row.clinicId}`} dir="auto">
                    {row.name}
                  </Link>
                  {row.specialty && <small dir="auto">{row.specialty}</small>}
                </>
              ),
            },
            {
              key: 'owner',
              header: translate('exConsole.clinics.owner'),
              render: row => (
                <>
                  <span dir="auto">{row.ownerFullName ?? '—'}</span>
                  {row.ownerPhone && <small dir="ltr">{row.ownerPhone}</small>}
                </>
              ),
            },
            {
              key: 'setup',
              header: translate('exConsole.clinics.setup'),
              render: row => <div className="clinics-ex-setup">{setup(row)}</div>,
            },
            {
              key: 'subscription',
              header: label('clinic.tab', 'subscription'),
              render: row => (
                <>
                  {label('subscription.status', row.subscription)}
                  {row.coveredUntil && (
                    <small>
                      {translate(`exConsole.subscription.${UNPAID.includes(row.subscription ?? '') ? 'since' : 'until'}`, {
                        day: day(row.coveredUntil),
                      })}
                    </small>
                  )}
                </>
              ),
            },
            {
              key: 'activity',
              header: translate('exConsole.clinics.lastActivity'),
              render: row => (row.lastActivityAt ? date(row.lastActivityAt) : translate('exConsole.common.never')),
            },
            {
              key: 'created',
              header: translate('exConsole.clinics.created'),
              render: row => <span className="text-nowrap">{date(row.createdAt)}</span>,
            },
          ]}
        />
        <PagerEx page={page} total={total} onChange={next => show({ page: next })} />
      </LoadingEx>
    </>
  );
};

export default ClinicsEx;

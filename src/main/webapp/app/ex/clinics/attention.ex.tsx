import React from 'react';
import { Translate, translate } from 'react-jhipster';
import { Link } from 'react-router';

import { DataTableEx, IColumnEx } from 'app/ex/ui/data-table.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PageHeaderEx } from 'app/ex/ui/page-header.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';
import { useFormatEx } from 'app/ex/ui/use-format.ex';

import { ATTENTION_KINDS, IAttentionEx } from './clinic.model.ex';

/** Where to look in the clinic for each problem. The others start on the overview. */
const TAB: Partial<Record<IAttentionEx['kind'], string>> = {
  REFUND_NEEDED: '/subscription',
  CHARGE_UNCONFIRMED: '/subscription',
  SUBSCRIPTION_UNPAID: '/subscription',
  CASH_DIFFERENCE: '/activity',
  IDLE: '/activity',
};

/** Operations start here. The most urgent kind comes first. Route: /ex/admin/attention */
export const AttentionEx = () => {
  const { day, label, number } = useFormatEx();
  const { data, ...state } = useFetchEx<IAttentionEx[]>('api/admin/ex/attention');

  const columns = (kind: IAttentionEx['kind']): IColumnEx<IAttentionEx>[] => {
    const all: IColumnEx<IAttentionEx>[] = [
      {
        key: 'clinic',
        header: translate('exConsole.common.clinic'),
        render: item => (
          <Link to={`/ex/admin/clinics/${item.clinicId}${TAB[kind] ?? ''}`} dir="auto">
            {item.clinicName}
          </Link>
        ),
      },
      {
        key: 'since',
        header: label(`attention.${kind}`, 'since'),
        render: item => (item.since ? day(item.since) : translate('exConsole.common.never')),
      },
    ];
    // The other kinds are true or not, there is nothing to count.
    if (kind !== 'SUBSCRIPTION_UNPAID' && kind !== 'IDLE' && kind !== 'SETUP_UNFINISHED') {
      all.push({ key: 'count', header: translate('exConsole.attention.count'), numeric: true, render: item => number(item.count) });
    }
    return all;
  };

  return (
    <>
      <PageHeaderEx
        title={<Translate contentKey="exConsole.attention.title">Needs attention</Translate>}
        subtitle={<Translate contentKey="exConsole.attention.subtitle">Clinics that may need a call.</Translate>}
      />
      <LoadingEx {...state} hasData={!!data}>
        {data?.length === 0 && (
          <p className="table-ex-empty">
            <Translate contentKey="exConsole.attention.allGood">Nothing needs attention right now.</Translate>
          </p>
        )}
        {ATTENTION_KINDS.map(kind => {
          const items = (data ?? []).filter(item => item.kind === kind);
          return (
            items.length > 0 && (
              <section key={kind} className="section-ex" data-cy={kind}>
                <h2>
                  {label(`attention.${kind}`, 'title')} <span>({number(items.length)})</span>
                </h2>
                <DataTableEx
                  caption={label(`attention.${kind}`, 'title')}
                  empty=""
                  rows={items}
                  rowKey={item => item.clinicId}
                  columns={columns(kind)}
                />
              </section>
            )
          );
        })}
      </LoadingEx>
    </>
  );
};

export default AttentionEx;

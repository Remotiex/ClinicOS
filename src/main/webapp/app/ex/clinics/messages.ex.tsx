import React, { useState } from 'react';
import { Translate, translate } from 'react-jhipster';
import { Link } from 'react-router';

import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PageHeaderEx } from 'app/ex/ui/page-header.ex';
import { PeriodEx } from 'app/ex/ui/period.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';
import { useFormatEx } from 'app/ex/ui/use-format.ex';

import { IMessageCountsEx } from './clinic.model.ex';

const COUNTS = ['waiting', 'sent', 'delivered', 'failed'] as const;

/** Route: /ex/admin/messages */
export const MessagesEx = () => {
  const { label, number } = useFormatEx();
  const [days, setDays] = useState(30);
  const { data, ...state } = useFetchEx<IMessageCountsEx[]>(`api/admin/ex/messages?days=${days}`);

  return (
    <>
      <PageHeaderEx
        title={<Translate contentKey="exConsole.messages.title">Messages</Translate>}
        subtitle={<Translate contentKey="exConsole.messages.subtitle">How many messages each clinic has.</Translate>}
      />
      <PeriodEx days={days} onChange={setDays} />
      <LoadingEx {...state} hasData={!!data}>
        <DataTableEx
          caption={translate('exConsole.messages.title')}
          empty={translate('exConsole.messages.empty')}
          rows={data ?? []}
          rowKey={row => row.clinicId}
          columns={[
            {
              key: 'clinic',
              header: translate('exConsole.common.clinic'),
              render: row => (
                <Link to={`/ex/admin/clinics/${row.clinicId}`} dir="auto">
                  {row.clinicName}
                </Link>
              ),
            },
            ...COUNTS.map(count => ({
              key: count,
              header: label('messages', count),
              numeric: true,
              render: (row: IMessageCountsEx) => number(row[count]),
            })),
          ]}
        />
      </LoadingEx>
    </>
  );
};

export default MessagesEx;

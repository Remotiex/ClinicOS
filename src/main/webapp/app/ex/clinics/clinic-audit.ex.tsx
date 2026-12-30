import React, { useState } from 'react';
import { Translate, translate } from 'react-jhipster';

import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PagerEx } from 'app/ex/ui/pager.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';
import { useFormatEx } from 'app/ex/ui/use-format.ex';

import { IAuditEntryEx } from './clinic.model.ex';

export const ClinicAuditEx = ({ clinicId }: { clinicId: string }) => {
  const { dateTime, label } = useFormatEx();
  const [page, setPage] = useState(0);
  const { data, total, ...state } = useFetchEx<IAuditEntryEx[]>(`api/admin/ex/clinics/${encodeURIComponent(clinicId)}/audit?page=${page}`);

  return (
    <LoadingEx {...state} hasData={!!data}>
      <p>
        <Translate contentKey="exConsole.audit.note">Amounts are not shown here.</Translate>
      </p>
      <DataTableEx
        caption={label('clinic.tab', 'audit')}
        empty={translate('exConsole.audit.empty')}
        rows={data ?? []}
        rowKey={entry => entry.id}
        columns={[
          {
            key: 'what',
            header: translate('exConsole.audit.what'),
            render: entry => (
              <>
                {label(`audit.${entry.entityName}`, entry.action)}
                {entry.entityId && <small dir="ltr">#{entry.entityId}</small>}
              </>
            ),
          },
          {
            key: 'who',
            header: translate('exConsole.audit.who'),
            render: entry => (
              <>
                <span dir="auto">{entry.actor}</span>
                {entry.byTeam && <small>{translate('exConsole.audit.team')}</small>}
              </>
            ),
          },
          { key: 'when', header: translate('exConsole.audit.when'), render: entry => dateTime(entry.at) },
          {
            key: 'reason',
            header: translate('exConsole.audit.reason'),
            render: entry => <span dir="auto">{entry.reason ?? '—'}</span>,
          },
        ]}
      />
      <PagerEx page={page} total={total} onChange={setPage} />
    </LoadingEx>
  );
};

export default ClinicAuditEx;

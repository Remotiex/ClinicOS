import React, { useState } from 'react';
import { Translate, translate } from 'react-jhipster';

import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PeriodEx } from 'app/ex/ui/period.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';
import { useFormatEx } from 'app/ex/ui/use-format.ex';

import { IActivityDayEx } from './clinic.model.ex';

const COUNTS = ['bookings', 'visits', 'noShows', 'payments'] as const;

export const ClinicActivityEx = ({ clinicId }: { clinicId: string }) => {
  const { day, label, money, number } = useFormatEx();
  const [days, setDays] = useState(30);
  const { data, ...state } = useFetchEx<IActivityDayEx[]>(`api/admin/ex/clinics/${encodeURIComponent(clinicId)}/activity?days=${days}`);
  const rows = data ?? [];

  const dayClose = ({ cashDifference }: IActivityDayEx) => {
    if (cashDifference === null || cashDifference === undefined) {
      return translate('exConsole.activity.notClosed');
    }
    if (cashDifference === 0) {
      return translate('exConsole.activity.exact');
    }
    const text = cashDifference < 0 ? 'short' : 'over';
    return <strong>{translate(`exConsole.activity.${text}`, { amount: money(Math.abs(cashDifference)) })}</strong>;
  };

  return (
    <>
      <PeriodEx days={days} onChange={setDays} />
      <LoadingEx {...state} hasData={!!data}>
        <dl className="tiles-ex">
          {COUNTS.map(count => (
            <div key={count}>
              <dt>{label('activity', count)}</dt>
              <dd>{number(rows.reduce((sum, row) => sum + row[count], 0))}</dd>
            </div>
          ))}
        </dl>
        <p>
          <Translate contentKey="exConsole.activity.note">Bookings count on the day of the visit.</Translate>
        </p>
        <DataTableEx
          caption={label('clinic.tab', 'activity')}
          empty=""
          rows={rows}
          rowKey={row => row.date}
          columns={[
            { key: 'date', header: translate('exConsole.activity.date'), render: row => day(row.date) },
            ...COUNTS.map(count => ({
              key: count,
              header: label('activity', count),
              numeric: true,
              render: (row: IActivityDayEx) => number(row[count]),
            })),
            { key: 'dayClose', header: translate('exConsole.activity.dayClose'), render: dayClose },
          ]}
        />
      </LoadingEx>
    </>
  );
};

export default ClinicActivityEx;

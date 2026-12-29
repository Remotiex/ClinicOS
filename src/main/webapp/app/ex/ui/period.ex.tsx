import React from 'react';
import { translate } from 'react-jhipster';

import { ChoicesEx } from './choices.ex';
import { useFormatEx } from './use-format.ex';

/** The server allows up to 92 days. */
const PERIODS = [7, 30, 90];

export const PeriodEx = ({ days, onChange }: { days: number; onChange: (days: number) => void }) => {
  const { label } = useFormatEx();
  return (
    <ChoicesEx
      label={translate('exConsole.activity.period')}
      options={PERIODS.map(value => ({ value, text: label('lastDays', String(value)) }))}
      value={days}
      onChange={onChange}
    />
  );
};

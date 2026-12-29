import React from 'react';
import { translate } from 'react-jhipster';

import { useFormatEx } from 'app/ex/ui/use-format.ex';

import { IChangeEx } from './dashboard.model.ex';

const text = (key: string) => translate(`exConsole.dashboard.recurring.${key}`);

/** From the zero line outwards. */
const GAINS = ['added', 'upgraded'] as const;
const LOSSES = ['downgraded', 'lost'] as const;

const sum = (month: IChangeEx, keys: readonly (keyof IChangeEx)[]) => keys.reduce((total, key) => total + Number(month[key]), 0);

/**
 * What each month added to the monthly income, above the line, and took from it, below. Pointing at a month shows its
 * amounts. Screen readers get the table under it instead.
 */
export const IncomeChartEx = ({ months }: { months: IChangeEx[] }) => {
  const { money, month: monthName } = useFormatEx();
  const up = Math.max(0, ...months.map(month => sum(month, GAINS)));
  const down = Math.max(0, ...months.map(month => sum(month, LOSSES)));
  const range = up + down;
  if (range === 0) {
    return <p className="table-ex-empty">{text('noChanges')}</p>;
  }
  const height = (value: number) => ({ blockSize: `${(value / range) * 100}%` });

  return (
    <figure className="income-ex" aria-hidden data-cy="incomeChart">
      <figcaption>
        {[...GAINS, ...LOSSES].map(key => (
          <span key={key}>
            <i className={`income-ex-${key}`} />
            {text(key)}
          </span>
        ))}
      </figcaption>
      <div className="income-ex-plot">
        <div className="income-ex-scale">
          {up > 0 && <span style={{ insetBlockStart: 0 }}>{money(up)}</span>}
          <span style={{ insetBlockStart: `${(up / range) * 100}%` }}>{money(0)}</span>
          {down > 0 && <span style={{ insetBlockStart: '100%' }}>{money(-down)}</span>}
        </div>
        <ol>
          {months.map(month => (
            <li key={month.from}>
              <div className="income-ex-column">
                <div className="income-ex-gains" style={height(up)}>
                  {[...GAINS]
                    .reverse()
                    .map(key => month[key] > 0 && <i key={key} className={`income-ex-${key}`} style={{ flexGrow: month[key] }} />)}
                  <i style={{ flexGrow: up - sum(month, GAINS), order: -1 }} />
                </div>
                <div className="income-ex-losses" style={height(down)}>
                  {LOSSES.map(key => month[key] > 0 && <i key={key} className={`income-ex-${key}`} style={{ flexGrow: month[key] }} />)}
                  <i style={{ flexGrow: down - sum(month, LOSSES) }} />
                </div>
              </div>
              <span className="income-ex-month">{monthName(month.from, 'short')}</span>
              <div className="income-ex-tip">
                <strong>{monthName(month.from)}</strong>
                {[...GAINS, ...LOSSES].map(key => (
                  <span key={key}>
                    <i className={`income-ex-${key}`} />
                    {text(key)}
                    <b>{money(month[key])}</b>
                  </span>
                ))}
              </div>
            </li>
          ))}
        </ol>
      </div>
    </figure>
  );
};

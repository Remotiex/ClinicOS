import React from 'react';

import { useFormatEx } from './use-format.ex';

interface IBarEx {
  key: string;
  label: string;
  value: number;
}

/** Amounts to compare, one bar each with its number beside it. The numbers are the text; the bars are only drawn. */
export const BarsEx = ({ label, bars }: { label: string; bars: IBarEx[] }) => {
  const { number } = useFormatEx();
  const highest = Math.max(1, ...bars.map(bar => bar.value));
  return (
    <ol className="bars-ex" aria-label={label}>
      {bars.map(bar => (
        <li key={bar.key}>
          <span>{bar.label}</span>
          <strong>{number(bar.value)}</strong>
          <div aria-hidden>
            <div style={{ inlineSize: `${(bar.value / highest) * 100}%` }} />
          </div>
        </li>
      ))}
    </ol>
  );
};

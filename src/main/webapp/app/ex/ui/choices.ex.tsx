import React from 'react';

interface IProps<T> {
  label: string;
  options: readonly { value: T; text: string }[];
  value: T;
  onChange: (value: T) => void;
}

/** A row of buttons of which one is on: list filters and periods. */
export const ChoicesEx = <T extends string | number>({ label, options, value, onChange }: IProps<T>) => (
  <div className="choices-ex" role="group" aria-label={label}>
    {options.map(option => (
      <button key={option.value} type="button" aria-pressed={option.value === value} onClick={() => onChange(option.value)}>
        {option.text}
      </button>
    ))}
  </div>
);

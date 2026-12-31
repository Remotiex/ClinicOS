import React from 'react';

interface IProps {
  /** Of the control inside. Its hint gets the id with "-hint". */
  id: string;
  title: string;
  hint?: string;
  children: React.ReactNode;
}

export const FieldEx = ({ id, title, hint, children }: IProps) => (
  <div className="entry-ex-field">
    <label htmlFor={id}>{title}</label>
    {children}
    {hint && <small id={`${id}-hint`}>{hint}</small>}
  </div>
);

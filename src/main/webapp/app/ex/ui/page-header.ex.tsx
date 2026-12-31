import React from 'react';

interface IProps {
  title: React.ReactNode;
  subtitle?: React.ReactNode;
  actions?: React.ReactNode;
}

/** Every console page starts with one: its only h1, and the actions for the whole page. */
export const PageHeaderEx = ({ title, subtitle, actions }: IProps) => (
  <header className="page-header-ex">
    <div>
      <h1>
        <bdi>{title}</bdi>
      </h1>
      {subtitle ? <p>{subtitle}</p> : null}
    </div>
    {actions}
  </header>
);

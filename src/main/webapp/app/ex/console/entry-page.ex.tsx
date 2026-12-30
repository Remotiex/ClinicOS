import React from 'react';
import { Translate } from 'react-jhipster';
import { Link } from 'react-router';

import { useAppSelector } from 'app/config/store';

import { EntryLayoutEx } from './entry-layout.ex';
import { isStaff } from './staff-roles.ex';

/** For a page that opens with or without signing in: the console is already around it, or it gets the sign-in layout. */
export const EntryPageEx = ({ children }: { children: React.ReactNode }) => {
  const inConsole = useAppSelector(state => state.authentication.isAuthenticated && isStaff(state.authentication.account.authorities));
  return inConsole ? children : <EntryLayoutEx>{children}</EntryLayoutEx>;
};

export const NotFoundEx = () => (
  <EntryPageEx>
    <h1>
      <Translate contentKey="exConsole.notFound.title">Page not found</Translate>
    </h1>
    <p>
      <Translate contentKey="exConsole.notFound.body">The address may be wrong, or the page was removed.</Translate>
    </p>
    <Link className="btn btn-primary" to="/">
      <Translate contentKey="exConsole.notFound.home">Go to the start page</Translate>
    </Link>
  </EntryPageEx>
);

export default EntryPageEx;

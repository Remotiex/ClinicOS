import React from 'react';
import { Navigate, useLocation } from 'react-router';

import { useAppSelector } from 'app/config/store';

import ClinicAccountEx from './clinic-account.ex';
import EntryLayoutEx from './entry-layout.ex';
import FirstPasswordEx from './first-password.ex';
import SignInEx from './sign-in.ex';
import { isStaff, mustChoosePassword, startPage } from './staff-roles.ex';

/** "/" and "/login": the sign-in page, or the right place for whoever is signed in. */
export const ConsoleHomeEx = () => {
  const { isAuthenticated, sessionHasBeenFetched, loginError, account } = useAppSelector(state => state.authentication);
  const from = useLocation().state?.from;

  // A failed sign-in resets sessionHasBeenFetched. Keep the form then, or what was typed is lost.
  if (!sessionHasBeenFetched && !loginError) {
    return null;
  }
  if (isAuthenticated && isStaff(account.authorities)) {
    return <Navigate to={from ?? startPage(account.authorities)} replace />;
  }

  let content = <SignInEx />;
  if (isAuthenticated) {
    content = mustChoosePassword(account.authorities) ? <FirstPasswordEx /> : <ClinicAccountEx />;
  }
  return <EntryLayoutEx>{content}</EntryLayoutEx>;
};

export default ConsoleHomeEx;

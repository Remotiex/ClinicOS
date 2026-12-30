import 'react-toastify/dist/ReactToastify.css';
import './app.scss';
import 'app/ex/console/console.ex.scss';
import 'app/config/dayjs';

import React, { useEffect } from 'react';
import { BrowserRouter } from 'react-router';

import { ToastContainer } from 'react-toastify';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import ConsoleLayoutEx from 'app/ex/console/console-layout.ex';
import { isStaff } from 'app/ex/console/staff-roles.ex';
import AppRoutes from 'app/routes';
import ErrorBoundary from 'app/shared/error/error-boundary';
import { getProfile } from 'app/shared/reducers/application-profile';
import { getSession } from 'app/shared/reducers/authentication';

import { setTextDirection } from './config/translation';

const baseHref = document.querySelector('base')!.getAttribute('href')!.replace(/\/$/, '');

export const App = () => {
  const dispatch = useAppDispatch();

  useEffect(() => {
    dispatch(getSession());
    dispatch(getProfile());
  }, []);

  const currentLocale = useAppSelector(state => state.locale.currentLocale);
  // Before staff sign in, and for clinic accounts, there is nothing to navigate: no menu.
  const inConsole = useAppSelector(state => state.authentication.isAuthenticated && isStaff(state.authentication.account.authorities));

  useEffect(() => {
    setTextDirection(currentLocale);
    document.documentElement.lang = currentLocale;
  }, [currentLocale]);

  return (
    <BrowserRouter basename={baseHref}>
      <ToastContainer position="top-left" className="toastify-container" toastClassName="toastify-toast" />
      <ErrorBoundary>
        {inConsole ? (
          <ConsoleLayoutEx>
            <AppRoutes />
          </ConsoleLayoutEx>
        ) : (
          <AppRoutes />
        )}
      </ErrorBoundary>
    </BrowserRouter>
  );
};

export default App;

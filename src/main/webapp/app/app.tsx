import 'react-toastify/dist/ReactToastify.css';
import './app.scss';
import 'app/ex/console/console.ex.scss';
import 'app/config/dayjs';

import React, { useEffect } from 'react';
import { Card } from 'react-bootstrap';
import { BrowserRouter } from 'react-router';

import { ToastContainer } from 'react-toastify';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { isStaff } from 'app/ex/console/staff-roles.ex';
import AppRoutes from 'app/routes';
import { hasAnyAuthority } from 'app/shared/auth/private-route';
import ErrorBoundary from 'app/shared/error/error-boundary';
import { Authority } from 'app/shared/jhipster/constants';
import Header from 'app/shared/layout/header/header';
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
  const isAuthenticated = useAppSelector(state => state.authentication.isAuthenticated);
  const isAdmin = useAppSelector(state => hasAnyAuthority(state.authentication.account.authorities, [Authority.ADMIN]));
  // Before staff sign in, and for clinic accounts, there is nothing to navigate: no header, no menu.
  const inConsole = useAppSelector(state => state.authentication.isAuthenticated && isStaff(state.authentication.account.authorities));
  const ribbonEnv = useAppSelector(state => state.applicationProfile.ribbonEnv);
  const isInProduction = useAppSelector(state => state.applicationProfile.inProduction);
  const isOpenAPIEnabled = useAppSelector(state => state.applicationProfile.isOpenAPIEnabled);

  useEffect(() => {
    setTextDirection(currentLocale);
    document.documentElement.lang = currentLocale;
  }, [currentLocale]);

  return (
    <BrowserRouter basename={baseHref}>
      <div className={inConsole ? 'app-container' : 'app-container console-bare-ex'} style={{ paddingTop: inConsole ? '60px' : 0 }}>
        <ToastContainer position="top-left" className="toastify-container" toastClassName="toastify-toast" />
        {inConsole && (
          <ErrorBoundary>
            <Header
              isAuthenticated={isAuthenticated}
              isAdmin={isAdmin}
              currentLocale={currentLocale}
              ribbonEnv={ribbonEnv}
              isInProduction={isInProduction}
              isOpenAPIEnabled={isOpenAPIEnabled}
            />
          </ErrorBoundary>
        )}
        <div className="container-fluid view-container" id="app-view-container">
          <Card className="jh-card">
            <ErrorBoundary>
              <AppRoutes />
            </ErrorBoundary>
          </Card>
        </div>
      </div>
    </BrowserRouter>
  );
};

export default App;

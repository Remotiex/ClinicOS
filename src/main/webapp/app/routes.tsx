import React, { Suspense } from 'react';
import { Navigate, Outlet, Route } from 'react-router';

import ConsoleHomeEx from 'app/ex/console/console-home.ex';
import { STAFF_AUTHORITIES } from 'app/ex/console/staff-roles.ex';
import { EntryPageEx, NotFoundEx } from 'app/ex/console/entry-page.ex';
import ExRoutes from 'app/ex/routes'; // Ex: custom (non-generated) routes
import PasswordResetFinish from 'app/modules/account/password-reset/finish/password-reset-finish';
import PasswordResetInit from 'app/modules/account/password-reset/init/password-reset-init';
import Logout from 'app/modules/login/logout';
import PrivateRoute from 'app/shared/auth/private-route';
import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';
import { Authority } from 'app/shared/jhipster/constants';

const loading = <div>loading ...</div>;

const Account = React.lazy(() => import(/* webpackChunkName: "account" */ 'app/modules/account'));

const Admin = React.lazy(() => import(/* webpackChunkName: "administration" */ 'app/modules/administration'));
const AppRoutes = () => {
  return (
    <div className="view-routes">
      <Suspense fallback={loading}>
        <ErrorBoundaryRoutes>
          <Route index element={<ConsoleHomeEx />} />
          <Route path="login" element={<ConsoleHomeEx />} />
          <Route path="logout" element={<Logout />} />
          <Route path="account">
            <Route
              path="*"
              element={
                <PrivateRoute hasAnyAuthorities={[...STAFF_AUTHORITIES, Authority.USER]}>
                  <Account />
                </PrivateRoute>
              }
            />
            <Route
              path="reset"
              element={
                <EntryPageEx>
                  <Outlet />
                </EntryPageEx>
              }
            >
              <Route path="request" element={<PasswordResetInit />} />
              <Route path="finish" element={<PasswordResetFinish />} />
            </Route>
          </Route>
          {/* The generated form emails a link to set the password. Ours shows a temporary one. */}
          <Route path="admin/user-management/new" element={<Navigate to="/ex/admin/staff-accounts/new" replace />} />
          <Route
            path="admin/*"
            element={
              <PrivateRoute hasAnyAuthorities={[Authority.ADMIN]}>
                <Admin />
              </PrivateRoute>
            }
          />
          <Route
            path="ex/*"
            element={
              <PrivateRoute hasAnyAuthorities={STAFF_AUTHORITIES}>
                <ExRoutes />
              </PrivateRoute>
            }
          />
          <Route path="*" element={<NotFoundEx />} />
        </ErrorBoundaryRoutes>
      </Suspense>
    </div>
  );
};

export default AppRoutes;

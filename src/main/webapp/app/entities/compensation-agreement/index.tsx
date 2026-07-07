import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import CompensationAgreement from './compensation-agreement';
import CompensationAgreementDeleteDialog from './compensation-agreement-delete-dialog';
import CompensationAgreementDetail from './compensation-agreement-detail';
import CompensationAgreementUpdate from './compensation-agreement-update';

const CompensationAgreementRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<CompensationAgreement />} />
    <Route path="new" element={<CompensationAgreementUpdate />} />
    <Route path=":id">
      <Route index element={<CompensationAgreementDetail />} />
      <Route path="edit" element={<CompensationAgreementUpdate />} />
      <Route path="delete" element={<CompensationAgreementDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default CompensationAgreementRoutes;

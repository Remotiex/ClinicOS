import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import SubstitutionOffer from './substitution-offer';
import SubstitutionOfferDeleteDialog from './substitution-offer-delete-dialog';
import SubstitutionOfferDetail from './substitution-offer-detail';
import SubstitutionOfferUpdate from './substitution-offer-update';

const SubstitutionOfferRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<SubstitutionOffer />} />
    <Route path="new" element={<SubstitutionOfferUpdate />} />
    <Route path=":id">
      <Route index element={<SubstitutionOfferDetail />} />
      <Route path="edit" element={<SubstitutionOfferUpdate />} />
      <Route path="delete" element={<SubstitutionOfferDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default SubstitutionOfferRoutes;

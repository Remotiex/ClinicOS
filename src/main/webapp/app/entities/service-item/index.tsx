import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import ServiceItem from './service-item';
import ServiceItemDeleteDialog from './service-item-delete-dialog';
import ServiceItemDetail from './service-item-detail';
import ServiceItemUpdate from './service-item-update';

const ServiceItemRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<ServiceItem />} />
    <Route path="new" element={<ServiceItemUpdate />} />
    <Route path=":id">
      <Route index element={<ServiceItemDetail />} />
      <Route path="edit" element={<ServiceItemUpdate />} />
      <Route path="delete" element={<ServiceItemDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ServiceItemRoutes;

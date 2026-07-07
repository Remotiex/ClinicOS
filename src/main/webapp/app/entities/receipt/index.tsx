import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Receipt from './receipt';
import ReceiptDeleteDialog from './receipt-delete-dialog';
import ReceiptDetail from './receipt-detail';
import ReceiptUpdate from './receipt-update';

const ReceiptRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<Receipt />} />
    <Route path="new" element={<ReceiptUpdate />} />
    <Route path=":id">
      <Route index element={<ReceiptDetail />} />
      <Route path="edit" element={<ReceiptUpdate />} />
      <Route path="delete" element={<ReceiptDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ReceiptRoutes;

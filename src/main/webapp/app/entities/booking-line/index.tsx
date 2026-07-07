import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import BookingLine from './booking-line';
import BookingLineDeleteDialog from './booking-line-delete-dialog';
import BookingLineDetail from './booking-line-detail';
import BookingLineUpdate from './booking-line-update';

const BookingLineRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<BookingLine />} />
    <Route path="new" element={<BookingLineUpdate />} />
    <Route path=":id">
      <Route index element={<BookingLineDetail />} />
      <Route path="edit" element={<BookingLineUpdate />} />
      <Route path="delete" element={<BookingLineDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default BookingLineRoutes;

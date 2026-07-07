import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import BookingEvent from './booking-event';
import BookingEventDeleteDialog from './booking-event-delete-dialog';
import BookingEventDetail from './booking-event-detail';
import BookingEventUpdate from './booking-event-update';

const BookingEventRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<BookingEvent />} />
    <Route path="new" element={<BookingEventUpdate />} />
    <Route path=":id">
      <Route index element={<BookingEventDetail />} />
      <Route path="edit" element={<BookingEventUpdate />} />
      <Route path="delete" element={<BookingEventDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default BookingEventRoutes;

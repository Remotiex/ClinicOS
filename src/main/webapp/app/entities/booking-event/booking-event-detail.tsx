import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './booking-event.reducer';

export const BookingEventDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const bookingEventEntity = useAppSelector(state => state.bookingEvent.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="bookingEventDetailsHeading">
          <Translate contentKey="clinicosApp.bookingEvent.detail.title">BookingEvent</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{bookingEventEntity.id}</dd>
          <dt>
            <span id="fromState">
              <Translate contentKey="clinicosApp.bookingEvent.fromState">From State</Translate>
            </span>
          </dt>
          <dd>{bookingEventEntity.fromState}</dd>
          <dt>
            <span id="toState">
              <Translate contentKey="clinicosApp.bookingEvent.toState">To State</Translate>
            </span>
          </dt>
          <dd>{bookingEventEntity.toState}</dd>
          <dt>
            <span id="actorKind">
              <Translate contentKey="clinicosApp.bookingEvent.actorKind">Actor Kind</Translate>
            </span>
          </dt>
          <dd>{bookingEventEntity.actorKind}</dd>
          <dt>
            <span id="reason">
              <Translate contentKey="clinicosApp.bookingEvent.reason">Reason</Translate>
            </span>
          </dt>
          <dd>{bookingEventEntity.reason}</dd>
          <dt>
            <span id="meta">
              <Translate contentKey="clinicosApp.bookingEvent.meta">Meta</Translate>
            </span>
          </dt>
          <dd>{bookingEventEntity.meta}</dd>
          <dt>
            <span id="at">
              <Translate contentKey="clinicosApp.bookingEvent.at">At</Translate>
            </span>
          </dt>
          <dd>{bookingEventEntity.at ? <TextFormat value={bookingEventEntity.at} type="date" format={APP_DATE_FORMAT} /> : null}</dd>
          <dt>
            <Translate contentKey="clinicosApp.bookingEvent.clinic">Clinic</Translate>
          </dt>
          <dd>{bookingEventEntity.clinic ? bookingEventEntity.clinic.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.bookingEvent.booking">Booking</Translate>
          </dt>
          <dd>{bookingEventEntity.booking ? bookingEventEntity.booking.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.bookingEvent.actorUser">Actor User</Translate>
          </dt>
          <dd>{bookingEventEntity.actorUser ? bookingEventEntity.actorUser.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/booking-event" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/booking-event/${bookingEventEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default BookingEventDetail;

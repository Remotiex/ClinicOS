import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './booking-line.reducer';

export const BookingLineDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const bookingLineEntity = useAppSelector(state => state.bookingLine.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="bookingLineDetailsHeading">
          <Translate contentKey="clinicosApp.bookingLine.detail.title">BookingLine</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{bookingLineEntity.id}</dd>
          <dt>
            <span id="priceAtTime">
              <Translate contentKey="clinicosApp.bookingLine.priceAtTime">Price At Time</Translate>
            </span>
          </dt>
          <dd>{bookingLineEntity.priceAtTime}</dd>
          <dt>
            <span id="discount">
              <Translate contentKey="clinicosApp.bookingLine.discount">Discount</Translate>
            </span>
          </dt>
          <dd>{bookingLineEntity.discount}</dd>
          <dt>
            <span id="discountReason">
              <Translate contentKey="clinicosApp.bookingLine.discountReason">Discount Reason</Translate>
            </span>
          </dt>
          <dd>{bookingLineEntity.discountReason}</dd>
          <dt>
            <span id="clientId">
              <Translate contentKey="clinicosApp.bookingLine.clientId">Client Id</Translate>
            </span>
          </dt>
          <dd>{bookingLineEntity.clientId}</dd>
          <dt>
            <Translate contentKey="clinicosApp.bookingLine.clinic">Clinic</Translate>
          </dt>
          <dd>{bookingLineEntity.clinic ? bookingLineEntity.clinic.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.bookingLine.booking">Booking</Translate>
          </dt>
          <dd>{bookingLineEntity.booking ? bookingLineEntity.booking.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.bookingLine.serviceItem">Service Item</Translate>
          </dt>
          <dd>{bookingLineEntity.serviceItem ? bookingLineEntity.serviceItem.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.bookingLine.addedBy">Added By</Translate>
          </dt>
          <dd>{bookingLineEntity.addedBy ? bookingLineEntity.addedBy.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/booking-line" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/booking-line/${bookingLineEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default BookingLineDetail;

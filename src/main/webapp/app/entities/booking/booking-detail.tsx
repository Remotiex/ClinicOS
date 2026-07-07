import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './booking.reducer';

export const BookingDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const bookingEntity = useAppSelector(state => state.booking.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="bookingDetailsHeading">
          <Translate contentKey="clinicosApp.booking.detail.title">Booking</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{bookingEntity.id}</dd>
          <dt>
            <span id="state">
              <Translate contentKey="clinicosApp.booking.state">State</Translate>
            </span>
          </dt>
          <dd>{bookingEntity.state}</dd>
          <dt>
            <span id="queueNumber">
              <Translate contentKey="clinicosApp.booking.queueNumber">Queue Number</Translate>
            </span>
          </dt>
          <dd>{bookingEntity.queueNumber}</dd>
          <dt>
            <span id="queuePosition">
              <Translate contentKey="clinicosApp.booking.queuePosition">Queue Position</Translate>
            </span>
          </dt>
          <dd>{bookingEntity.queuePosition}</dd>
          <dt>
            <span id="source">
              <Translate contentKey="clinicosApp.booking.source">Source</Translate>
            </span>
          </dt>
          <dd>{bookingEntity.source}</dd>
          <dt>
            <span id="isOverbook">
              <Translate contentKey="clinicosApp.booking.isOverbook">Is Overbook</Translate>
            </span>
          </dt>
          <dd>{bookingEntity.isOverbook ? 'true' : 'false'}</dd>
          <dt>
            <span id="isSkipped">
              <Translate contentKey="clinicosApp.booking.isSkipped">Is Skipped</Translate>
            </span>
          </dt>
          <dd>{bookingEntity.isSkipped ? 'true' : 'false'}</dd>
          <dt>
            <span id="cancellationReason">
              <Translate contentKey="clinicosApp.booking.cancellationReason">Cancellation Reason</Translate>
            </span>
          </dt>
          <dd>{bookingEntity.cancellationReason}</dd>
          <dt>
            <span id="expiresAt">
              <Translate contentKey="clinicosApp.booking.expiresAt">Expires At</Translate>
            </span>
          </dt>
          <dd>{bookingEntity.expiresAt ? <TextFormat value={bookingEntity.expiresAt} type="date" format={APP_DATE_FORMAT} /> : null}</dd>
          <dt>
            <span id="clientId">
              <Translate contentKey="clinicosApp.booking.clientId">Client Id</Translate>
            </span>
          </dt>
          <dd>{bookingEntity.clientId}</dd>
          <dt>
            <Translate contentKey="clinicosApp.booking.clinic">Clinic</Translate>
          </dt>
          <dd>{bookingEntity.clinic ? bookingEntity.clinic.name : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.booking.shiftInstance">Shift Instance</Translate>
          </dt>
          <dd>{bookingEntity.shiftInstance ? bookingEntity.shiftInstance.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.booking.profile">Profile</Translate>
          </dt>
          <dd>{bookingEntity.profile ? bookingEntity.profile.fullName : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.booking.account">Account</Translate>
          </dt>
          <dd>{bookingEntity.account ? bookingEntity.account.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.booking.visitTypeService">Visit Type Service</Translate>
          </dt>
          <dd>{bookingEntity.visitTypeService ? bookingEntity.visitTypeService.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.booking.parentBooking">Parent Booking</Translate>
          </dt>
          <dd>{bookingEntity.parentBooking ? bookingEntity.parentBooking.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.booking.policyVersion">Policy Version</Translate>
          </dt>
          <dd>{bookingEntity.policyVersion ? bookingEntity.policyVersion.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/booking" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/booking/${bookingEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default BookingDetail;

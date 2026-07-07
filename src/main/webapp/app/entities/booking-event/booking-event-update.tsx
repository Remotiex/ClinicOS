import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getBookings } from 'app/entities/booking/booking.reducer';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getUserProfiles } from 'app/entities/user-profile/user-profile.reducer';
import { ActorKind } from 'app/shared/model/enumerations/actor-kind.model';
import { BookingState } from 'app/shared/model/enumerations/booking-state.model';
import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';

import { createEntity, getEntity, reset, updateEntity } from './booking-event.reducer';

export const BookingEventUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const bookings = useAppSelector(state => state.booking.entities);
  const userProfiles = useAppSelector(state => state.userProfile.entities);
  const bookingEventEntity = useAppSelector(state => state.bookingEvent.entity);
  const loading = useAppSelector(state => state.bookingEvent.loading);
  const updating = useAppSelector(state => state.bookingEvent.updating);
  const updateSuccess = useAppSelector(state => state.bookingEvent.updateSuccess);
  const bookingStateValues = Object.keys(BookingState);
  const actorKindValues = Object.keys(ActorKind);

  const handleClose = () => {
    navigate(`/booking-event${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getBookings({}));
    dispatch(getUserProfiles({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }
    values.at = convertDateTimeToServer(values.at);

    const entity = {
      ...bookingEventEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      booking: bookings.find(it => it.id.toString() === values.booking?.toString()),
      actorUser: userProfiles.find(it => it.id.toString() === values.actorUser?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {
          at: displayDefaultDateTime(),
        }
      : {
          fromState: 'PENDING_PAYMENT',
          toState: 'PENDING_PAYMENT',
          actorKind: 'USER',
          ...bookingEventEntity,
          at: convertDateTimeFromServer(bookingEventEntity.at),
          clinic: bookingEventEntity?.clinic?.id,
          booking: bookingEventEntity?.booking?.id,
          actorUser: bookingEventEntity?.actorUser?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.bookingEvent.home.createOrEditLabel" data-cy="BookingEventCreateUpdateHeading">
            <Translate contentKey="clinicosApp.bookingEvent.home.createOrEditLabel">Create or edit a BookingEvent</Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew && (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="booking-event-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.bookingEvent.fromState')}
                id="booking-event-fromState"
                name="fromState"
                data-cy="fromState"
                type="select"
              >
                {bookingStateValues.map(bookingState => (
                  <option value={bookingState} key={bookingState}>
                    {translate(`clinicosApp.BookingState.${bookingState}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.bookingEvent.toState')}
                id="booking-event-toState"
                name="toState"
                data-cy="toState"
                type="select"
              >
                {bookingStateValues.map(bookingState => (
                  <option value={bookingState} key={bookingState}>
                    {translate(`clinicosApp.BookingState.${bookingState}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.bookingEvent.actorKind')}
                id="booking-event-actorKind"
                name="actorKind"
                data-cy="actorKind"
                type="select"
              >
                {actorKindValues.map(actorKind => (
                  <option value={actorKind} key={actorKind}>
                    {translate(`clinicosApp.ActorKind.${actorKind}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.bookingEvent.reason')}
                id="booking-event-reason"
                name="reason"
                data-cy="reason"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.bookingEvent.meta')}
                id="booking-event-meta"
                name="meta"
                data-cy="meta"
                type="textarea"
              />
              <ValidatedField
                label={translate('clinicosApp.bookingEvent.at')}
                id="booking-event-at"
                name="at"
                data-cy="at"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                id="booking-event-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.bookingEvent.clinic')}
                type="select"
                required
              >
                <option value="" key="0" />
                {clinics
                  ? clinics.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>
                <Translate contentKey="entity.validation.required">This field is required.</Translate>
              </FormText>
              <ValidatedField
                id="booking-event-booking"
                name="booking"
                data-cy="booking"
                label={translate('clinicosApp.bookingEvent.booking')}
                type="select"
                required
              >
                <option value="" key="0" />
                {bookings
                  ? bookings.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>
                <Translate contentKey="entity.validation.required">This field is required.</Translate>
              </FormText>
              <ValidatedField
                id="booking-event-actorUser"
                name="actorUser"
                data-cy="actorUser"
                label={translate('clinicosApp.bookingEvent.actorUser')}
                type="select"
              >
                <option value="" key="0" />
                {userProfiles
                  ? userProfiles.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/booking-event" replace variant="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button variant="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default BookingEventUpdate;

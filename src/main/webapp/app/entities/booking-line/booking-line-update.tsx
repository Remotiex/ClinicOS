import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getBookings } from 'app/entities/booking/booking.reducer';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getServiceItems } from 'app/entities/service-item/service-item.reducer';
import { getEntities as getUserProfiles } from 'app/entities/user-profile/user-profile.reducer';

import { createEntity, getEntity, reset, updateEntity } from './booking-line.reducer';

export const BookingLineUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const bookings = useAppSelector(state => state.booking.entities);
  const serviceItems = useAppSelector(state => state.serviceItem.entities);
  const userProfiles = useAppSelector(state => state.userProfile.entities);
  const bookingLineEntity = useAppSelector(state => state.bookingLine.entity);
  const loading = useAppSelector(state => state.bookingLine.loading);
  const updating = useAppSelector(state => state.bookingLine.updating);
  const updateSuccess = useAppSelector(state => state.bookingLine.updateSuccess);

  const handleClose = () => {
    navigate(`/booking-line${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getBookings({}));
    dispatch(getServiceItems({}));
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
    if (values.priceAtTime !== undefined && typeof values.priceAtTime !== 'number') {
      values.priceAtTime = Number(values.priceAtTime);
    }
    if (values.discount !== undefined && typeof values.discount !== 'number') {
      values.discount = Number(values.discount);
    }

    const entity = {
      ...bookingLineEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      booking: bookings.find(it => it.id.toString() === values.booking?.toString()),
      serviceItem: serviceItems.find(it => it.id.toString() === values.serviceItem?.toString()),
      addedBy: userProfiles.find(it => it.id.toString() === values.addedBy?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {}
      : {
          ...bookingLineEntity,
          clinic: bookingLineEntity?.clinic?.id,
          booking: bookingLineEntity?.booking?.id,
          serviceItem: bookingLineEntity?.serviceItem?.id,
          addedBy: bookingLineEntity?.addedBy?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.bookingLine.home.createOrEditLabel" data-cy="BookingLineCreateUpdateHeading">
            <Translate contentKey="clinicosApp.bookingLine.home.createOrEditLabel">Create or edit a BookingLine</Translate>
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
                  id="booking-line-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.bookingLine.priceAtTime')}
                id="booking-line-priceAtTime"
                name="priceAtTime"
                data-cy="priceAtTime"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.bookingLine.discount')}
                id="booking-line-discount"
                name="discount"
                data-cy="discount"
                type="text"
                validate={{
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.bookingLine.discountReason')}
                id="booking-line-discountReason"
                name="discountReason"
                data-cy="discountReason"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.bookingLine.clientId')}
                id="booking-line-clientId"
                name="clientId"
                data-cy="clientId"
                type="text"
                validate={{}}
              />
              <ValidatedField
                id="booking-line-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.bookingLine.clinic')}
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
                id="booking-line-booking"
                name="booking"
                data-cy="booking"
                label={translate('clinicosApp.bookingLine.booking')}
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
                id="booking-line-serviceItem"
                name="serviceItem"
                data-cy="serviceItem"
                label={translate('clinicosApp.bookingLine.serviceItem')}
                type="select"
                required
              >
                <option value="" key="0" />
                {serviceItems
                  ? serviceItems.map(otherEntity => (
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
                id="booking-line-addedBy"
                name="addedBy"
                data-cy="addedBy"
                label={translate('clinicosApp.bookingLine.addedBy')}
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
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/booking-line" replace variant="info">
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

export default BookingLineUpdate;

import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getBookings } from 'app/entities/booking/booking.reducer';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getClinicPolicies } from 'app/entities/clinic-policy/clinic-policy.reducer';
import { getEntities as getPatientAccounts } from 'app/entities/patient-account/patient-account.reducer';
import { getEntities as getPatientProfiles } from 'app/entities/patient-profile/patient-profile.reducer';
import { getEntities as getServiceItems } from 'app/entities/service-item/service-item.reducer';
import { getEntities as getShiftInstances } from 'app/entities/shift-instance/shift-instance.reducer';
import { BookingSource } from 'app/shared/model/enumerations/booking-source.model';
import { BookingState } from 'app/shared/model/enumerations/booking-state.model';
import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';

import { createEntity, getEntity, reset, updateEntity } from './booking.reducer';

export const BookingUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const shiftInstances = useAppSelector(state => state.shiftInstance.entities);
  const patientProfiles = useAppSelector(state => state.patientProfile.entities);
  const patientAccounts = useAppSelector(state => state.patientAccount.entities);
  const serviceItems = useAppSelector(state => state.serviceItem.entities);
  const bookings = useAppSelector(state => state.booking.entities);
  const clinicPolicies = useAppSelector(state => state.clinicPolicy.entities);
  const bookingEntity = useAppSelector(state => state.booking.entity);
  const loading = useAppSelector(state => state.booking.loading);
  const updating = useAppSelector(state => state.booking.updating);
  const updateSuccess = useAppSelector(state => state.booking.updateSuccess);
  const bookingStateValues = Object.keys(BookingState);
  const bookingSourceValues = Object.keys(BookingSource);

  const handleClose = () => {
    navigate(`/booking${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getShiftInstances({}));
    dispatch(getPatientProfiles({}));
    dispatch(getPatientAccounts({}));
    dispatch(getServiceItems({}));
    dispatch(getBookings({}));
    dispatch(getClinicPolicies({}));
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
    if (values.queueNumber !== undefined && typeof values.queueNumber !== 'number') {
      values.queueNumber = Number(values.queueNumber);
    }
    if (values.queuePosition !== undefined && typeof values.queuePosition !== 'number') {
      values.queuePosition = Number(values.queuePosition);
    }
    values.expiresAt = convertDateTimeToServer(values.expiresAt);

    const entity = {
      ...bookingEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      shiftInstance: shiftInstances.find(it => it.id.toString() === values.shiftInstance?.toString()),
      profile: patientProfiles.find(it => it.id.toString() === values.profile?.toString()),
      account: patientAccounts.find(it => it.id.toString() === values.account?.toString()),
      visitTypeService: serviceItems.find(it => it.id.toString() === values.visitTypeService?.toString()),
      parentBooking: bookings.find(it => it.id.toString() === values.parentBooking?.toString()),
      policyVersion: clinicPolicies.find(it => it.id.toString() === values.policyVersion?.toString()),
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
          expiresAt: displayDefaultDateTime(),
        }
      : {
          state: 'PENDING_PAYMENT',
          source: 'RECEPTIONIST',
          ...bookingEntity,
          expiresAt: convertDateTimeFromServer(bookingEntity.expiresAt),
          clinic: bookingEntity?.clinic?.id,
          shiftInstance: bookingEntity?.shiftInstance?.id,
          profile: bookingEntity?.profile?.id,
          account: bookingEntity?.account?.id,
          visitTypeService: bookingEntity?.visitTypeService?.id,
          parentBooking: bookingEntity?.parentBooking?.id,
          policyVersion: bookingEntity?.policyVersion?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.booking.home.createOrEditLabel" data-cy="BookingCreateUpdateHeading">
            <Translate contentKey="clinicosApp.booking.home.createOrEditLabel">Create or edit a Booking</Translate>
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
                  id="booking-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField label={translate('clinicosApp.booking.state')} id="booking-state" name="state" data-cy="state" type="select">
                {bookingStateValues.map(bookingState => (
                  <option value={bookingState} key={bookingState}>
                    {translate(`clinicosApp.BookingState.${bookingState}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.booking.queueNumber')}
                id="booking-queueNumber"
                name="queueNumber"
                data-cy="queueNumber"
                type="text"
              />
              <ValidatedField
                label={translate('clinicosApp.booking.queuePosition')}
                id="booking-queuePosition"
                name="queuePosition"
                data-cy="queuePosition"
                type="text"
              />
              <ValidatedField
                label={translate('clinicosApp.booking.source')}
                id="booking-source"
                name="source"
                data-cy="source"
                type="select"
              >
                {bookingSourceValues.map(bookingSource => (
                  <option value={bookingSource} key={bookingSource}>
                    {translate(`clinicosApp.BookingSource.${bookingSource}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.booking.isOverbook')}
                id="booking-isOverbook"
                name="isOverbook"
                data-cy="isOverbook"
                check
                type="checkbox"
              />
              <ValidatedField
                label={translate('clinicosApp.booking.isSkipped')}
                id="booking-isSkipped"
                name="isSkipped"
                data-cy="isSkipped"
                check
                type="checkbox"
              />
              <ValidatedField
                label={translate('clinicosApp.booking.cancellationReason')}
                id="booking-cancellationReason"
                name="cancellationReason"
                data-cy="cancellationReason"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.booking.expiresAt')}
                id="booking-expiresAt"
                name="expiresAt"
                data-cy="expiresAt"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
              />
              <ValidatedField
                label={translate('clinicosApp.booking.clientId')}
                id="booking-clientId"
                name="clientId"
                data-cy="clientId"
                type="text"
                validate={{}}
              />
              <ValidatedField
                id="booking-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.booking.clinic')}
                type="select"
                required
              >
                <option value="" key="0" />
                {clinics
                  ? clinics.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.name}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>
                <Translate contentKey="entity.validation.required">This field is required.</Translate>
              </FormText>
              <ValidatedField
                id="booking-shiftInstance"
                name="shiftInstance"
                data-cy="shiftInstance"
                label={translate('clinicosApp.booking.shiftInstance')}
                type="select"
                required
              >
                <option value="" key="0" />
                {shiftInstances
                  ? shiftInstances.map(otherEntity => (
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
                id="booking-profile"
                name="profile"
                data-cy="profile"
                label={translate('clinicosApp.booking.profile')}
                type="select"
                required
              >
                <option value="" key="0" />
                {patientProfiles
                  ? patientProfiles.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.fullName}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>
                <Translate contentKey="entity.validation.required">This field is required.</Translate>
              </FormText>
              <ValidatedField
                id="booking-account"
                name="account"
                data-cy="account"
                label={translate('clinicosApp.booking.account')}
                type="select"
                required
              >
                <option value="" key="0" />
                {patientAccounts
                  ? patientAccounts.map(otherEntity => (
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
                id="booking-visitTypeService"
                name="visitTypeService"
                data-cy="visitTypeService"
                label={translate('clinicosApp.booking.visitTypeService')}
                type="select"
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
              <ValidatedField
                id="booking-parentBooking"
                name="parentBooking"
                data-cy="parentBooking"
                label={translate('clinicosApp.booking.parentBooking')}
                type="select"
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
              <ValidatedField
                id="booking-policyVersion"
                name="policyVersion"
                data-cy="policyVersion"
                label={translate('clinicosApp.booking.policyVersion')}
                type="select"
              >
                <option value="" key="0" />
                {clinicPolicies
                  ? clinicPolicies.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/booking" replace variant="info">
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

export default BookingUpdate;

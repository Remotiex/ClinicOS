import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getPatientProfiles } from 'app/entities/patient-profile/patient-profile.reducer';
import { getEntities as getShiftInstances } from 'app/entities/shift-instance/shift-instance.reducer';
import { WaitlistStatus } from 'app/shared/model/enumerations/waitlist-status.model';
import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';

import { createEntity, getEntity, reset, updateEntity } from './waitlist-entry.reducer';

export const WaitlistEntryUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const shiftInstances = useAppSelector(state => state.shiftInstance.entities);
  const patientProfiles = useAppSelector(state => state.patientProfile.entities);
  const waitlistEntryEntity = useAppSelector(state => state.waitlistEntry.entity);
  const loading = useAppSelector(state => state.waitlistEntry.loading);
  const updating = useAppSelector(state => state.waitlistEntry.updating);
  const updateSuccess = useAppSelector(state => state.waitlistEntry.updateSuccess);
  const waitlistStatusValues = Object.keys(WaitlistStatus);

  const handleClose = () => {
    navigate(`/waitlist-entry${location.search}`);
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
    if (values.position !== undefined && typeof values.position !== 'number') {
      values.position = Number(values.position);
    }
    values.offerExpiresAt = convertDateTimeToServer(values.offerExpiresAt);

    const entity = {
      ...waitlistEntryEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      shiftInstance: shiftInstances.find(it => it.id.toString() === values.shiftInstance?.toString()),
      profile: patientProfiles.find(it => it.id.toString() === values.profile?.toString()),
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
          offerExpiresAt: displayDefaultDateTime(),
        }
      : {
          status: 'WAITING',
          ...waitlistEntryEntity,
          offerExpiresAt: convertDateTimeFromServer(waitlistEntryEntity.offerExpiresAt),
          clinic: waitlistEntryEntity?.clinic?.id,
          shiftInstance: waitlistEntryEntity?.shiftInstance?.id,
          profile: waitlistEntryEntity?.profile?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.waitlistEntry.home.createOrEditLabel" data-cy="WaitlistEntryCreateUpdateHeading">
            <Translate contentKey="clinicosApp.waitlistEntry.home.createOrEditLabel">Create or edit a WaitlistEntry</Translate>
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
                  id="waitlist-entry-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.waitlistEntry.position')}
                id="waitlist-entry-position"
                name="position"
                data-cy="position"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  min: { value: 1, message: translate('entity.validation.min', { min: 1 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.waitlistEntry.status')}
                id="waitlist-entry-status"
                name="status"
                data-cy="status"
                type="select"
              >
                {waitlistStatusValues.map(waitlistStatus => (
                  <option value={waitlistStatus} key={waitlistStatus}>
                    {translate(`clinicosApp.WaitlistStatus.${waitlistStatus}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.waitlistEntry.offerExpiresAt')}
                id="waitlist-entry-offerExpiresAt"
                name="offerExpiresAt"
                data-cy="offerExpiresAt"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
              />
              <ValidatedField
                id="waitlist-entry-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.waitlistEntry.clinic')}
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
                id="waitlist-entry-shiftInstance"
                name="shiftInstance"
                data-cy="shiftInstance"
                label={translate('clinicosApp.waitlistEntry.shiftInstance')}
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
                id="waitlist-entry-profile"
                name="profile"
                data-cy="profile"
                label={translate('clinicosApp.waitlistEntry.profile')}
                type="select"
                required
              >
                <option value="" key="0" />
                {patientProfiles
                  ? patientProfiles.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>
                <Translate contentKey="entity.validation.required">This field is required.</Translate>
              </FormText>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/waitlist-entry" replace variant="info">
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

export default WaitlistEntryUpdate;

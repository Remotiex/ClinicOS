import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getPatientAccounts } from 'app/entities/patient-account/patient-account.reducer';

import { createEntity, getEntity, reset, updateEntity } from './patient-profile.reducer';

export const PatientProfileUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const patientAccounts = useAppSelector(state => state.patientAccount.entities);
  const patientProfileEntity = useAppSelector(state => state.patientProfile.entity);
  const loading = useAppSelector(state => state.patientProfile.loading);
  const updating = useAppSelector(state => state.patientProfile.updating);
  const updateSuccess = useAppSelector(state => state.patientProfile.updateSuccess);

  const handleClose = () => {
    navigate(`/patient-profile${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getPatientAccounts({}));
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
    if (values.birthYear !== undefined && typeof values.birthYear !== 'number') {
      values.birthYear = Number(values.birthYear);
    }

    const entity = {
      ...patientProfileEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      account: patientAccounts.find(it => it.id.toString() === values.account?.toString()),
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
          ...patientProfileEntity,
          clinic: patientProfileEntity?.clinic?.id,
          account: patientProfileEntity?.account?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.patientProfile.home.createOrEditLabel" data-cy="PatientProfileCreateUpdateHeading">
            <Translate contentKey="clinicosApp.patientProfile.home.createOrEditLabel">Create or edit a PatientProfile</Translate>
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
                  id="patient-profile-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.patientProfile.fullName')}
                id="patient-profile-fullName"
                name="fullName"
                data-cy="fullName"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  maxLength: { value: 120, message: translate('entity.validation.maxlength', { max: 120 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.patientProfile.birthYear')}
                id="patient-profile-birthYear"
                name="birthYear"
                data-cy="birthYear"
                type="text"
                validate={{
                  min: { value: 1900, message: translate('entity.validation.min', { min: 1900 }) },
                  max: { value: 2030, message: translate('entity.validation.max', { max: 2030 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.patientProfile.gender')}
                id="patient-profile-gender"
                name="gender"
                data-cy="gender"
                type="text"
                validate={{
                  maxLength: { value: 10, message: translate('entity.validation.maxlength', { max: 10 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.patientProfile.clientId')}
                id="patient-profile-clientId"
                name="clientId"
                data-cy="clientId"
                type="text"
                validate={{}}
              />
              <ValidatedField
                label={translate('clinicosApp.patientProfile.fileNumber')}
                id="patient-profile-fileNumber"
                name="fileNumber"
                data-cy="fileNumber"
                type="text"
                validate={{
                  maxLength: { value: 40, message: translate('entity.validation.maxlength', { max: 40 }) },
                }}
              />
              <ValidatedField
                id="patient-profile-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.patientProfile.clinic')}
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
                id="patient-profile-account"
                name="account"
                data-cy="account"
                label={translate('clinicosApp.patientProfile.account')}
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
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/patient-profile" replace variant="info">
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

export default PatientProfileUpdate;

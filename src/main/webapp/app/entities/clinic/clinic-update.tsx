import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { ConfirmationMode } from 'app/shared/model/enumerations/confirmation-mode.model';
import { FirstVisitFeeScope } from 'app/shared/model/enumerations/first-visit-fee-scope.model';
import { QueuePolicy } from 'app/shared/model/enumerations/queue-policy.model';

import { createEntity, getEntity, reset, updateEntity } from './clinic.reducer';

export const ClinicUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinicEntity = useAppSelector(state => state.clinic.entity);
  const loading = useAppSelector(state => state.clinic.loading);
  const updating = useAppSelector(state => state.clinic.updating);
  const updateSuccess = useAppSelector(state => state.clinic.updateSuccess);
  const confirmationModeValues = Object.keys(ConfirmationMode);
  const queuePolicyValues = Object.keys(QueuePolicy);
  const firstVisitFeeScopeValues = Object.keys(FirstVisitFeeScope);

  const handleClose = () => {
    navigate('/clinic');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }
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
    if (values.pendingTtlMinutes !== undefined && typeof values.pendingTtlMinutes !== 'number') {
      values.pendingTtlMinutes = Number(values.pendingTtlMinutes);
    }
    if (values.noShowAutoHours !== undefined && typeof values.noShowAutoHours !== 'number') {
      values.noShowAutoHours = Number(values.noShowAutoHours);
    }

    const entity = {
      ...clinicEntity,
      ...values,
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
          confirmationMode: 'AUTO',
          queuePolicy: 'STRICT_NUMBER',
          firstVisitFeeScope: 'NONE',
          ...clinicEntity,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.clinic.home.createOrEditLabel" data-cy="ClinicCreateUpdateHeading">
            <Translate contentKey="clinicosApp.clinic.home.createOrEditLabel">Create or edit a Clinic</Translate>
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
                  id="clinic-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.clinic.name')}
                id="clinic-name"
                name="name"
                data-cy="name"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  maxLength: { value: 120, message: translate('entity.validation.maxlength', { max: 120 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.clinic.slug')}
                id="clinic-slug"
                name="slug"
                data-cy="slug"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  maxLength: { value: 60, message: translate('entity.validation.maxlength', { max: 60 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.clinic.specialty')}
                id="clinic-specialty"
                name="specialty"
                data-cy="specialty"
                type="text"
                validate={{
                  maxLength: { value: 80, message: translate('entity.validation.maxlength', { max: 80 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.clinic.address')}
                id="clinic-address"
                name="address"
                data-cy="address"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.clinic.phone')}
                id="clinic-phone"
                name="phone"
                data-cy="phone"
                type="text"
                validate={{
                  maxLength: { value: 20, message: translate('entity.validation.maxlength', { max: 20 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.clinic.whatsappNumber')}
                id="clinic-whatsappNumber"
                name="whatsappNumber"
                data-cy="whatsappNumber"
                type="text"
                validate={{
                  maxLength: { value: 20, message: translate('entity.validation.maxlength', { max: 20 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.clinic.confirmationMode')}
                id="clinic-confirmationMode"
                name="confirmationMode"
                data-cy="confirmationMode"
                type="select"
              >
                {confirmationModeValues.map(confirmationMode => (
                  <option value={confirmationMode} key={confirmationMode}>
                    {translate(`clinicosApp.ConfirmationMode.${confirmationMode}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.clinic.queuePolicy')}
                id="clinic-queuePolicy"
                name="queuePolicy"
                data-cy="queuePolicy"
                type="select"
              >
                {queuePolicyValues.map(queuePolicy => (
                  <option value={queuePolicy} key={queuePolicy}>
                    {translate(`clinicosApp.QueuePolicy.${queuePolicy}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.clinic.firstVisitFeeScope')}
                id="clinic-firstVisitFeeScope"
                name="firstVisitFeeScope"
                data-cy="firstVisitFeeScope"
                type="select"
              >
                {firstVisitFeeScopeValues.map(firstVisitFeeScope => (
                  <option value={firstVisitFeeScope} key={firstVisitFeeScope}>
                    {translate(`clinicosApp.FirstVisitFeeScope.${firstVisitFeeScope}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.clinic.pendingTtlMinutes')}
                id="clinic-pendingTtlMinutes"
                name="pendingTtlMinutes"
                data-cy="pendingTtlMinutes"
                type="text"
                validate={{
                  min: { value: 5, message: translate('entity.validation.min', { min: 5 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.clinic.noShowAutoHours')}
                id="clinic-noShowAutoHours"
                name="noShowAutoHours"
                data-cy="noShowAutoHours"
                type="text"
                validate={{
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/clinic" replace variant="info">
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

export default ClinicUpdate;

import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getExternalLocations } from 'app/entities/external-location/external-location.reducer';
import { getEntities as getUserProfiles } from 'app/entities/user-profile/user-profile.reducer';
import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';

import { createEntity, getEntity, reset, updateEntity } from './operation.reducer';

export const OperationUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const userProfiles = useAppSelector(state => state.userProfile.entities);
  const externalLocations = useAppSelector(state => state.externalLocation.entities);
  const operationEntity = useAppSelector(state => state.operation.entity);
  const loading = useAppSelector(state => state.operation.loading);
  const updating = useAppSelector(state => state.operation.updating);
  const updateSuccess = useAppSelector(state => state.operation.updateSuccess);

  const handleClose = () => {
    navigate('/operation');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getUserProfiles({}));
    dispatch(getExternalLocations({}));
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
    values.startsAt = convertDateTimeToServer(values.startsAt);
    if (values.durationMin !== undefined && typeof values.durationMin !== 'number') {
      values.durationMin = Number(values.durationMin);
    }
    if (values.fee !== undefined && typeof values.fee !== 'number') {
      values.fee = Number(values.fee);
    }

    const entity = {
      ...operationEntity,
      ...values,
      ownerProfile: userProfiles.find(it => it.id.toString() === values.ownerProfile?.toString()),
      location: externalLocations.find(it => it.id.toString() === values.location?.toString()),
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
          startsAt: displayDefaultDateTime(),
        }
      : {
          ...operationEntity,
          startsAt: convertDateTimeFromServer(operationEntity.startsAt),
          ownerProfile: operationEntity?.ownerProfile?.id,
          location: operationEntity?.location?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.operation.home.createOrEditLabel" data-cy="OperationCreateUpdateHeading">
            <Translate contentKey="clinicosApp.operation.home.createOrEditLabel">Create or edit a Operation</Translate>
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
                  id="operation-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.operation.startsAt')}
                id="operation-startsAt"
                name="startsAt"
                data-cy="startsAt"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.operation.durationMin')}
                id="operation-durationMin"
                name="durationMin"
                data-cy="durationMin"
                type="text"
                validate={{
                  min: { value: 5, message: translate('entity.validation.min', { min: 5 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.operation.operationType')}
                id="operation-operationType"
                name="operationType"
                data-cy="operationType"
                type="text"
                validate={{
                  maxLength: { value: 120, message: translate('entity.validation.maxlength', { max: 120 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.operation.patientName')}
                id="operation-patientName"
                name="patientName"
                data-cy="patientName"
                type="text"
                validate={{
                  maxLength: { value: 120, message: translate('entity.validation.maxlength', { max: 120 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.operation.fee')}
                id="operation-fee"
                name="fee"
                data-cy="fee"
                type="text"
                validate={{
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.operation.notes')}
                id="operation-notes"
                name="notes"
                data-cy="notes"
                type="textarea"
              />
              <ValidatedField
                label={translate('clinicosApp.operation.clientId')}
                id="operation-clientId"
                name="clientId"
                data-cy="clientId"
                type="text"
                validate={{}}
              />
              <ValidatedField
                id="operation-ownerProfile"
                name="ownerProfile"
                data-cy="ownerProfile"
                label={translate('clinicosApp.operation.ownerProfile')}
                type="select"
                required
              >
                <option value="" key="0" />
                {userProfiles
                  ? userProfiles.map(otherEntity => (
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
                id="operation-location"
                name="location"
                data-cy="location"
                label={translate('clinicosApp.operation.location')}
                type="select"
                required
              >
                <option value="" key="0" />
                {externalLocations
                  ? externalLocations.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.name}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>
                <Translate contentKey="entity.validation.required">This field is required.</Translate>
              </FormText>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/operation" replace variant="info">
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

export default OperationUpdate;

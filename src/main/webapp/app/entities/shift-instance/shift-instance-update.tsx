import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getClinicMembers } from 'app/entities/clinic-member/clinic-member.reducer';
import { getEntities as getShiftTemplates } from 'app/entities/shift-template/shift-template.reducer';
import { ShiftStatus } from 'app/shared/model/enumerations/shift-status.model';

import { createEntity, getEntity, reset, updateEntity } from './shift-instance.reducer';

export const ShiftInstanceUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const shiftTemplates = useAppSelector(state => state.shiftTemplate.entities);
  const clinicMembers = useAppSelector(state => state.clinicMember.entities);
  const shiftInstanceEntity = useAppSelector(state => state.shiftInstance.entity);
  const loading = useAppSelector(state => state.shiftInstance.loading);
  const updating = useAppSelector(state => state.shiftInstance.updating);
  const updateSuccess = useAppSelector(state => state.shiftInstance.updateSuccess);
  const shiftStatusValues = Object.keys(ShiftStatus);

  const handleClose = () => {
    navigate('/shift-instance');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getShiftTemplates({}));
    dispatch(getClinicMembers({}));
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
    if (values.capacity !== undefined && typeof values.capacity !== 'number') {
      values.capacity = Number(values.capacity);
    }
    if (values.nextQueueNumber !== undefined && typeof values.nextQueueNumber !== 'number') {
      values.nextQueueNumber = Number(values.nextQueueNumber);
    }

    const entity = {
      ...shiftInstanceEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      template: shiftTemplates.find(it => it.id.toString() === values.template?.toString()),
      doctorMember: clinicMembers.find(it => it.id.toString() === values.doctorMember?.toString()),
      substituteMember: clinicMembers.find(it => it.id.toString() === values.substituteMember?.toString()),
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
          status: 'SCHEDULED',
          ...shiftInstanceEntity,
          clinic: shiftInstanceEntity?.clinic?.id,
          template: shiftInstanceEntity?.template?.id,
          doctorMember: shiftInstanceEntity?.doctorMember?.id,
          substituteMember: shiftInstanceEntity?.substituteMember?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.shiftInstance.home.createOrEditLabel" data-cy="ShiftInstanceCreateUpdateHeading">
            <Translate contentKey="clinicosApp.shiftInstance.home.createOrEditLabel">Create or edit a ShiftInstance</Translate>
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
                  id="shift-instance-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.shiftInstance.date')}
                id="shift-instance-date"
                name="date"
                data-cy="date"
                type="date"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.shiftInstance.startTime')}
                id="shift-instance-startTime"
                name="startTime"
                data-cy="startTime"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  maxLength: { value: 5, message: translate('entity.validation.maxlength', { max: 5 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.shiftInstance.endTime')}
                id="shift-instance-endTime"
                name="endTime"
                data-cy="endTime"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  maxLength: { value: 5, message: translate('entity.validation.maxlength', { max: 5 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.shiftInstance.capacity')}
                id="shift-instance-capacity"
                name="capacity"
                data-cy="capacity"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.shiftInstance.status')}
                id="shift-instance-status"
                name="status"
                data-cy="status"
                type="select"
              >
                {shiftStatusValues.map(shiftStatus => (
                  <option value={shiftStatus} key={shiftStatus}>
                    {translate(`clinicosApp.ShiftStatus.${shiftStatus}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.shiftInstance.nextQueueNumber')}
                id="shift-instance-nextQueueNumber"
                name="nextQueueNumber"
                data-cy="nextQueueNumber"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  min: { value: 1, message: translate('entity.validation.min', { min: 1 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                id="shift-instance-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.shiftInstance.clinic')}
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
                id="shift-instance-template"
                name="template"
                data-cy="template"
                label={translate('clinicosApp.shiftInstance.template')}
                type="select"
              >
                <option value="" key="0" />
                {shiftTemplates
                  ? shiftTemplates.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <ValidatedField
                id="shift-instance-doctorMember"
                name="doctorMember"
                data-cy="doctorMember"
                label={translate('clinicosApp.shiftInstance.doctorMember')}
                type="select"
                required
              >
                <option value="" key="0" />
                {clinicMembers
                  ? clinicMembers.map(otherEntity => (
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
                id="shift-instance-substituteMember"
                name="substituteMember"
                data-cy="substituteMember"
                label={translate('clinicosApp.shiftInstance.substituteMember')}
                type="select"
              >
                <option value="" key="0" />
                {clinicMembers
                  ? clinicMembers.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/shift-instance" replace variant="info">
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

export default ShiftInstanceUpdate;

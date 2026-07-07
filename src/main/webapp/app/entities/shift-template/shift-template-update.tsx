import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getClinicMembers } from 'app/entities/clinic-member/clinic-member.reducer';
import { BookingMode } from 'app/shared/model/enumerations/booking-mode.model';

import { createEntity, getEntity, reset, updateEntity } from './shift-template.reducer';

export const ShiftTemplateUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const clinicMembers = useAppSelector(state => state.clinicMember.entities);
  const shiftTemplateEntity = useAppSelector(state => state.shiftTemplate.entity);
  const loading = useAppSelector(state => state.shiftTemplate.loading);
  const updating = useAppSelector(state => state.shiftTemplate.updating);
  const updateSuccess = useAppSelector(state => state.shiftTemplate.updateSuccess);
  const bookingModeValues = Object.keys(BookingMode);

  const handleClose = () => {
    navigate('/shift-template');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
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
    if (values.weekday !== undefined && typeof values.weekday !== 'number') {
      values.weekday = Number(values.weekday);
    }
    if (values.capacity !== undefined && typeof values.capacity !== 'number') {
      values.capacity = Number(values.capacity);
    }

    const entity = {
      ...shiftTemplateEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      doctorMember: clinicMembers.find(it => it.id.toString() === values.doctorMember?.toString()),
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
          bookingMode: 'NUMBER',
          ...shiftTemplateEntity,
          clinic: shiftTemplateEntity?.clinic?.id,
          doctorMember: shiftTemplateEntity?.doctorMember?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.shiftTemplate.home.createOrEditLabel" data-cy="ShiftTemplateCreateUpdateHeading">
            <Translate contentKey="clinicosApp.shiftTemplate.home.createOrEditLabel">Create or edit a ShiftTemplate</Translate>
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
                  id="shift-template-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.shiftTemplate.weekday')}
                id="shift-template-weekday"
                name="weekday"
                data-cy="weekday"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  max: { value: 6, message: translate('entity.validation.max', { max: 6 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.shiftTemplate.startTime')}
                id="shift-template-startTime"
                name="startTime"
                data-cy="startTime"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  maxLength: { value: 5, message: translate('entity.validation.maxlength', { max: 5 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.shiftTemplate.endTime')}
                id="shift-template-endTime"
                name="endTime"
                data-cy="endTime"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  maxLength: { value: 5, message: translate('entity.validation.maxlength', { max: 5 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.shiftTemplate.capacity')}
                id="shift-template-capacity"
                name="capacity"
                data-cy="capacity"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  min: { value: 1, message: translate('entity.validation.min', { min: 1 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.shiftTemplate.bookingMode')}
                id="shift-template-bookingMode"
                name="bookingMode"
                data-cy="bookingMode"
                type="select"
              >
                {bookingModeValues.map(bookingMode => (
                  <option value={bookingMode} key={bookingMode}>
                    {translate(`clinicosApp.BookingMode.${bookingMode}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.shiftTemplate.active')}
                id="shift-template-active"
                name="active"
                data-cy="active"
                check
                type="checkbox"
              />
              <ValidatedField
                id="shift-template-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.shiftTemplate.clinic')}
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
                id="shift-template-doctorMember"
                name="doctorMember"
                data-cy="doctorMember"
                label={translate('clinicosApp.shiftTemplate.doctorMember')}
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
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/shift-template" replace variant="info">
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

export default ShiftTemplateUpdate;

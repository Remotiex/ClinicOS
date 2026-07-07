import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getClinicMembers } from 'app/entities/clinic-member/clinic-member.reducer';
import { ServiceKind } from 'app/shared/model/enumerations/service-kind.model';

import { createEntity, getEntity, reset, updateEntity } from './service-item.reducer';

export const ServiceItemUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const clinicMembers = useAppSelector(state => state.clinicMember.entities);
  const serviceItemEntity = useAppSelector(state => state.serviceItem.entity);
  const loading = useAppSelector(state => state.serviceItem.loading);
  const updating = useAppSelector(state => state.serviceItem.updating);
  const updateSuccess = useAppSelector(state => state.serviceItem.updateSuccess);
  const serviceKindValues = Object.keys(ServiceKind);

  const handleClose = () => {
    navigate('/service-item');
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
    if (values.price !== undefined && typeof values.price !== 'number') {
      values.price = Number(values.price);
    }
    if (values.followupWindowDays !== undefined && typeof values.followupWindowDays !== 'number') {
      values.followupWindowDays = Number(values.followupWindowDays);
    }
    if (values.followupPrice !== undefined && typeof values.followupPrice !== 'number') {
      values.followupPrice = Number(values.followupPrice);
    }

    const entity = {
      ...serviceItemEntity,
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
          kind: 'KASHF',
          ...serviceItemEntity,
          clinic: serviceItemEntity?.clinic?.id,
          doctorMember: serviceItemEntity?.doctorMember?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.serviceItem.home.createOrEditLabel" data-cy="ServiceItemCreateUpdateHeading">
            <Translate contentKey="clinicosApp.serviceItem.home.createOrEditLabel">Create or edit a ServiceItem</Translate>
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
                  id="service-item-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.serviceItem.kind')}
                id="service-item-kind"
                name="kind"
                data-cy="kind"
                type="select"
              >
                {serviceKindValues.map(serviceKind => (
                  <option value={serviceKind} key={serviceKind}>
                    {translate(`clinicosApp.ServiceKind.${serviceKind}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.serviceItem.nameAr')}
                id="service-item-nameAr"
                name="nameAr"
                data-cy="nameAr"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  maxLength: { value: 120, message: translate('entity.validation.maxlength', { max: 120 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.serviceItem.price')}
                id="service-item-price"
                name="price"
                data-cy="price"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.serviceItem.followupWindowDays')}
                id="service-item-followupWindowDays"
                name="followupWindowDays"
                data-cy="followupWindowDays"
                type="text"
                validate={{
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.serviceItem.followupPrice')}
                id="service-item-followupPrice"
                name="followupPrice"
                data-cy="followupPrice"
                type="text"
                validate={{
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.serviceItem.active')}
                id="service-item-active"
                name="active"
                data-cy="active"
                check
                type="checkbox"
              />
              <ValidatedField
                id="service-item-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.serviceItem.clinic')}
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
                id="service-item-doctorMember"
                name="doctorMember"
                data-cy="doctorMember"
                label={translate('clinicosApp.serviceItem.doctorMember')}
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
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/service-item" replace variant="info">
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

export default ServiceItemUpdate;

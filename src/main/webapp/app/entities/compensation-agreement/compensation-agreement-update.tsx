import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getClinicMembers } from 'app/entities/clinic-member/clinic-member.reducer';
import { CollectionBy } from 'app/shared/model/enumerations/collection-by.model';
import { CompModel } from 'app/shared/model/enumerations/comp-model.model';

import { createEntity, getEntity, reset, updateEntity } from './compensation-agreement.reducer';

export const CompensationAgreementUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const clinicMembers = useAppSelector(state => state.clinicMember.entities);
  const compensationAgreementEntity = useAppSelector(state => state.compensationAgreement.entity);
  const loading = useAppSelector(state => state.compensationAgreement.loading);
  const updating = useAppSelector(state => state.compensationAgreement.updating);
  const updateSuccess = useAppSelector(state => state.compensationAgreement.updateSuccess);
  const compModelValues = Object.keys(CompModel);
  const collectionByValues = Object.keys(CollectionBy);

  const handleClose = () => {
    navigate('/compensation-agreement');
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

    const entity = {
      ...compensationAgreementEntity,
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
          model: 'PERCENTAGE',
          collectionBy: 'CLINIC',
          ...compensationAgreementEntity,
          clinic: compensationAgreementEntity?.clinic?.id,
          doctorMember: compensationAgreementEntity?.doctorMember?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.compensationAgreement.home.createOrEditLabel" data-cy="CompensationAgreementCreateUpdateHeading">
            <Translate contentKey="clinicosApp.compensationAgreement.home.createOrEditLabel">
              Create or edit a CompensationAgreement
            </Translate>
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
                  id="compensation-agreement-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.compensationAgreement.model')}
                id="compensation-agreement-model"
                name="model"
                data-cy="model"
                type="select"
              >
                {compModelValues.map(compModel => (
                  <option value={compModel} key={compModel}>
                    {translate(`clinicosApp.CompModel.${compModel}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.compensationAgreement.paramsJson')}
                id="compensation-agreement-paramsJson"
                name="paramsJson"
                data-cy="paramsJson"
                type="textarea"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.compensationAgreement.collectionBy')}
                id="compensation-agreement-collectionBy"
                name="collectionBy"
                data-cy="collectionBy"
                type="select"
              >
                {collectionByValues.map(collectionBy => (
                  <option value={collectionBy} key={collectionBy}>
                    {translate(`clinicosApp.CollectionBy.${collectionBy}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.compensationAgreement.effectiveFrom')}
                id="compensation-agreement-effectiveFrom"
                name="effectiveFrom"
                data-cy="effectiveFrom"
                type="date"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.compensationAgreement.effectiveTo')}
                id="compensation-agreement-effectiveTo"
                name="effectiveTo"
                data-cy="effectiveTo"
                type="date"
              />
              <ValidatedField
                id="compensation-agreement-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.compensationAgreement.clinic')}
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
                id="compensation-agreement-doctorMember"
                name="doctorMember"
                data-cy="doctorMember"
                label={translate('clinicosApp.compensationAgreement.doctorMember')}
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
              <Button
                as={Link as any}
                id="cancel-save"
                data-cy="entityCreateCancelButton"
                to="/compensation-agreement"
                replace
                variant="info"
              >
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

export default CompensationAgreementUpdate;

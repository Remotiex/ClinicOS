import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getClinicMembers } from 'app/entities/clinic-member/clinic-member.reducer';
import { getEntities as getPatientAccounts } from 'app/entities/patient-account/patient-account.reducer';
import { LedgerAccountType } from 'app/shared/model/enumerations/ledger-account-type.model';

import { createEntity, getEntity, reset, updateEntity } from './ledger-account.reducer';

export const LedgerAccountUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const clinicMembers = useAppSelector(state => state.clinicMember.entities);
  const patientAccounts = useAppSelector(state => state.patientAccount.entities);
  const ledgerAccountEntity = useAppSelector(state => state.ledgerAccount.entity);
  const loading = useAppSelector(state => state.ledgerAccount.loading);
  const updating = useAppSelector(state => state.ledgerAccount.updating);
  const updateSuccess = useAppSelector(state => state.ledgerAccount.updateSuccess);
  const ledgerAccountTypeValues = Object.keys(LedgerAccountType);

  const handleClose = () => {
    navigate('/ledger-account');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getClinicMembers({}));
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

    const entity = {
      ...ledgerAccountEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      doctorMember: clinicMembers.find(it => it.id.toString() === values.doctorMember?.toString()),
      patientAccount: patientAccounts.find(it => it.id.toString() === values.patientAccount?.toString()),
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
          type: 'CLINIC_CASH',
          ...ledgerAccountEntity,
          clinic: ledgerAccountEntity?.clinic?.id,
          doctorMember: ledgerAccountEntity?.doctorMember?.id,
          patientAccount: ledgerAccountEntity?.patientAccount?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.ledgerAccount.home.createOrEditLabel" data-cy="LedgerAccountCreateUpdateHeading">
            <Translate contentKey="clinicosApp.ledgerAccount.home.createOrEditLabel">Create or edit a LedgerAccount</Translate>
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
                  id="ledger-account-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.ledgerAccount.type')}
                id="ledger-account-type"
                name="type"
                data-cy="type"
                type="select"
              >
                {ledgerAccountTypeValues.map(ledgerAccountType => (
                  <option value={ledgerAccountType} key={ledgerAccountType}>
                    {translate(`clinicosApp.LedgerAccountType.${ledgerAccountType}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                id="ledger-account-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.ledgerAccount.clinic')}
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
                id="ledger-account-doctorMember"
                name="doctorMember"
                data-cy="doctorMember"
                label={translate('clinicosApp.ledgerAccount.doctorMember')}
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
              <ValidatedField
                id="ledger-account-patientAccount"
                name="patientAccount"
                data-cy="patientAccount"
                label={translate('clinicosApp.ledgerAccount.patientAccount')}
                type="select"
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
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/ledger-account" replace variant="info">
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

export default LedgerAccountUpdate;

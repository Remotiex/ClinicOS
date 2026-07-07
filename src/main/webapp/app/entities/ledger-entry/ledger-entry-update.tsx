import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getLedgerAccounts } from 'app/entities/ledger-account/ledger-account.reducer';
import { getEntities as getLedgerTransactions } from 'app/entities/ledger-transaction/ledger-transaction.reducer';

import { createEntity, getEntity, reset, updateEntity } from './ledger-entry.reducer';

export const LedgerEntryUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const ledgerTransactions = useAppSelector(state => state.ledgerTransaction.entities);
  const ledgerAccounts = useAppSelector(state => state.ledgerAccount.entities);
  const ledgerEntryEntity = useAppSelector(state => state.ledgerEntry.entity);
  const loading = useAppSelector(state => state.ledgerEntry.loading);
  const updating = useAppSelector(state => state.ledgerEntry.updating);
  const updateSuccess = useAppSelector(state => state.ledgerEntry.updateSuccess);

  const handleClose = () => {
    navigate(`/ledger-entry${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getLedgerTransactions({}));
    dispatch(getLedgerAccounts({}));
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
    if (values.amount !== undefined && typeof values.amount !== 'number') {
      values.amount = Number(values.amount);
    }

    const entity = {
      ...ledgerEntryEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      transaction: ledgerTransactions.find(it => it.id.toString() === values.transaction?.toString()),
      account: ledgerAccounts.find(it => it.id.toString() === values.account?.toString()),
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
          ...ledgerEntryEntity,
          clinic: ledgerEntryEntity?.clinic?.id,
          transaction: ledgerEntryEntity?.transaction?.id,
          account: ledgerEntryEntity?.account?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.ledgerEntry.home.createOrEditLabel" data-cy="LedgerEntryCreateUpdateHeading">
            <Translate contentKey="clinicosApp.ledgerEntry.home.createOrEditLabel">Create or edit a LedgerEntry</Translate>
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
                  id="ledger-entry-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.ledgerEntry.amount')}
                id="ledger-entry-amount"
                name="amount"
                data-cy="amount"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.ledgerEntry.memo')}
                id="ledger-entry-memo"
                name="memo"
                data-cy="memo"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                id="ledger-entry-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.ledgerEntry.clinic')}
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
                id="ledger-entry-transaction"
                name="transaction"
                data-cy="transaction"
                label={translate('clinicosApp.ledgerEntry.transaction')}
                type="select"
                required
              >
                <option value="" key="0" />
                {ledgerTransactions
                  ? ledgerTransactions.map(otherEntity => (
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
                id="ledger-entry-account"
                name="account"
                data-cy="account"
                label={translate('clinicosApp.ledgerEntry.account')}
                type="select"
                required
              >
                <option value="" key="0" />
                {ledgerAccounts
                  ? ledgerAccounts.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>
                <Translate contentKey="entity.validation.required">This field is required.</Translate>
              </FormText>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/ledger-entry" replace variant="info">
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

export default LedgerEntryUpdate;

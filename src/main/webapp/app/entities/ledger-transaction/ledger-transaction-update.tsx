import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getBookings } from 'app/entities/booking/booking.reducer';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getLedgerTransactions } from 'app/entities/ledger-transaction/ledger-transaction.reducer';
import { getEntities as getShiftInstances } from 'app/entities/shift-instance/shift-instance.reducer';
import { getEntities as getUserProfiles } from 'app/entities/user-profile/user-profile.reducer';
import { TransactionKind } from 'app/shared/model/enumerations/transaction-kind.model';
import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';

import { createEntity, getEntity, reset, updateEntity } from './ledger-transaction.reducer';

export const LedgerTransactionUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const bookings = useAppSelector(state => state.booking.entities);
  const shiftInstances = useAppSelector(state => state.shiftInstance.entities);
  const ledgerTransactions = useAppSelector(state => state.ledgerTransaction.entities);
  const userProfiles = useAppSelector(state => state.userProfile.entities);
  const ledgerTransactionEntity = useAppSelector(state => state.ledgerTransaction.entity);
  const loading = useAppSelector(state => state.ledgerTransaction.loading);
  const updating = useAppSelector(state => state.ledgerTransaction.updating);
  const updateSuccess = useAppSelector(state => state.ledgerTransaction.updateSuccess);
  const transactionKindValues = Object.keys(TransactionKind);

  const handleClose = () => {
    navigate(`/ledger-transaction${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getBookings({}));
    dispatch(getShiftInstances({}));
    dispatch(getLedgerTransactions({}));
    dispatch(getUserProfiles({}));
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
    values.at = convertDateTimeToServer(values.at);

    const entity = {
      ...ledgerTransactionEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      booking: bookings.find(it => it.id.toString() === values.booking?.toString()),
      shiftInstance: shiftInstances.find(it => it.id.toString() === values.shiftInstance?.toString()),
      reversesTransaction: ledgerTransactions.find(it => it.id.toString() === values.reversesTransaction?.toString()),
      createdBy: userProfiles.find(it => it.id.toString() === values.createdBy?.toString()),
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
          at: displayDefaultDateTime(),
        }
      : {
          kind: 'VISIT_PAYMENT',
          ...ledgerTransactionEntity,
          at: convertDateTimeFromServer(ledgerTransactionEntity.at),
          clinic: ledgerTransactionEntity?.clinic?.id,
          booking: ledgerTransactionEntity?.booking?.id,
          shiftInstance: ledgerTransactionEntity?.shiftInstance?.id,
          reversesTransaction: ledgerTransactionEntity?.reversesTransaction?.id,
          createdBy: ledgerTransactionEntity?.createdBy?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.ledgerTransaction.home.createOrEditLabel" data-cy="LedgerTransactionCreateUpdateHeading">
            <Translate contentKey="clinicosApp.ledgerTransaction.home.createOrEditLabel">Create or edit a LedgerTransaction</Translate>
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
                  id="ledger-transaction-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.ledgerTransaction.kind')}
                id="ledger-transaction-kind"
                name="kind"
                data-cy="kind"
                type="select"
              >
                {transactionKindValues.map(transactionKind => (
                  <option value={transactionKind} key={transactionKind}>
                    {translate(`clinicosApp.TransactionKind.${transactionKind}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.ledgerTransaction.overrideReason')}
                id="ledger-transaction-overrideReason"
                name="overrideReason"
                data-cy="overrideReason"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.ledgerTransaction.at')}
                id="ledger-transaction-at"
                name="at"
                data-cy="at"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.ledgerTransaction.clientId')}
                id="ledger-transaction-clientId"
                name="clientId"
                data-cy="clientId"
                type="text"
                validate={{}}
              />
              <ValidatedField
                id="ledger-transaction-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.ledgerTransaction.clinic')}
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
                id="ledger-transaction-booking"
                name="booking"
                data-cy="booking"
                label={translate('clinicosApp.ledgerTransaction.booking')}
                type="select"
              >
                <option value="" key="0" />
                {bookings
                  ? bookings.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <ValidatedField
                id="ledger-transaction-shiftInstance"
                name="shiftInstance"
                data-cy="shiftInstance"
                label={translate('clinicosApp.ledgerTransaction.shiftInstance')}
                type="select"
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
              <ValidatedField
                id="ledger-transaction-reversesTransaction"
                name="reversesTransaction"
                data-cy="reversesTransaction"
                label={translate('clinicosApp.ledgerTransaction.reversesTransaction')}
                type="select"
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
              <ValidatedField
                id="ledger-transaction-createdBy"
                name="createdBy"
                data-cy="createdBy"
                label={translate('clinicosApp.ledgerTransaction.createdBy')}
                type="select"
              >
                <option value="" key="0" />
                {userProfiles
                  ? userProfiles.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/ledger-transaction" replace variant="info">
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

export default LedgerTransactionUpdate;

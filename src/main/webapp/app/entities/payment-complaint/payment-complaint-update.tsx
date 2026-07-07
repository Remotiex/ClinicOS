import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getLedgerTransactions } from 'app/entities/ledger-transaction/ledger-transaction.reducer';
import { getEntities as getReceipts } from 'app/entities/receipt/receipt.reducer';
import { getEntities as getUserProfiles } from 'app/entities/user-profile/user-profile.reducer';
import { ComplaintStatus } from 'app/shared/model/enumerations/complaint-status.model';

import { createEntity, getEntity, reset, updateEntity } from './payment-complaint.reducer';

export const PaymentComplaintUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const receipts = useAppSelector(state => state.receipt.entities);
  const userProfiles = useAppSelector(state => state.userProfile.entities);
  const ledgerTransactions = useAppSelector(state => state.ledgerTransaction.entities);
  const paymentComplaintEntity = useAppSelector(state => state.paymentComplaint.entity);
  const loading = useAppSelector(state => state.paymentComplaint.loading);
  const updating = useAppSelector(state => state.paymentComplaint.updating);
  const updateSuccess = useAppSelector(state => state.paymentComplaint.updateSuccess);
  const complaintStatusValues = Object.keys(ComplaintStatus);

  const handleClose = () => {
    navigate('/payment-complaint');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getReceipts({}));
    dispatch(getUserProfiles({}));
    dispatch(getLedgerTransactions({}));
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
    if (values.claimedAmount !== undefined && typeof values.claimedAmount !== 'number') {
      values.claimedAmount = Number(values.claimedAmount);
    }

    const entity = {
      ...paymentComplaintEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      receipt: receipts.find(it => it.id.toString() === values.receipt?.toString()),
      resolvedBy: userProfiles.find(it => it.id.toString() === values.resolvedBy?.toString()),
      resolutionTransaction: ledgerTransactions.find(it => it.id.toString() === values.resolutionTransaction?.toString()),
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
          status: 'OPEN',
          ...paymentComplaintEntity,
          clinic: paymentComplaintEntity?.clinic?.id,
          receipt: paymentComplaintEntity?.receipt?.id,
          resolvedBy: paymentComplaintEntity?.resolvedBy?.id,
          resolutionTransaction: paymentComplaintEntity?.resolutionTransaction?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.paymentComplaint.home.createOrEditLabel" data-cy="PaymentComplaintCreateUpdateHeading">
            <Translate contentKey="clinicosApp.paymentComplaint.home.createOrEditLabel">Create or edit a PaymentComplaint</Translate>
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
                  id="payment-complaint-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.paymentComplaint.claimedAmount')}
                id="payment-complaint-claimedAmount"
                name="claimedAmount"
                data-cy="claimedAmount"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.paymentComplaint.note')}
                id="payment-complaint-note"
                name="note"
                data-cy="note"
                type="text"
                validate={{
                  maxLength: { value: 500, message: translate('entity.validation.maxlength', { max: 500 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.paymentComplaint.status')}
                id="payment-complaint-status"
                name="status"
                data-cy="status"
                type="select"
              >
                {complaintStatusValues.map(complaintStatus => (
                  <option value={complaintStatus} key={complaintStatus}>
                    {translate(`clinicosApp.ComplaintStatus.${complaintStatus}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                id="payment-complaint-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.paymentComplaint.clinic')}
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
                id="payment-complaint-receipt"
                name="receipt"
                data-cy="receipt"
                label={translate('clinicosApp.paymentComplaint.receipt')}
                type="select"
                required
              >
                <option value="" key="0" />
                {receipts
                  ? receipts.map(otherEntity => (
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
                id="payment-complaint-resolvedBy"
                name="resolvedBy"
                data-cy="resolvedBy"
                label={translate('clinicosApp.paymentComplaint.resolvedBy')}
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
              <ValidatedField
                id="payment-complaint-resolutionTransaction"
                name="resolutionTransaction"
                data-cy="resolutionTransaction"
                label={translate('clinicosApp.paymentComplaint.resolutionTransaction')}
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
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/payment-complaint" replace variant="info">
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

export default PaymentComplaintUpdate;

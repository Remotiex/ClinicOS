import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getClinicMessages } from 'app/entities/clinic-message/clinic-message.reducer';
import { getEntities as getPayments } from 'app/entities/payment/payment.reducer';
import { getEntities as getReceipts } from 'app/entities/receipt/receipt.reducer';
import { ReceiptDelivery } from 'app/shared/model/enumerations/receipt-delivery.model';
import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';

import { createEntity, getEntity, reset, updateEntity } from './receipt.reducer';

export const ReceiptUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const payments = useAppSelector(state => state.payment.entities);
  const receipts = useAppSelector(state => state.receipt.entities);
  const clinicMessages = useAppSelector(state => state.clinicMessage.entities);
  const receiptEntity = useAppSelector(state => state.receipt.entity);
  const loading = useAppSelector(state => state.receipt.loading);
  const updating = useAppSelector(state => state.receipt.updating);
  const updateSuccess = useAppSelector(state => state.receipt.updateSuccess);
  const receiptDeliveryValues = Object.keys(ReceiptDelivery);

  const handleClose = () => {
    navigate(`/receipt${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getPayments({}));
    dispatch(getReceipts({}));
    dispatch(getClinicMessages({}));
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
    if (values.receiptNo !== undefined && typeof values.receiptNo !== 'number') {
      values.receiptNo = Number(values.receiptNo);
    }
    if (values.version !== undefined && typeof values.version !== 'number') {
      values.version = Number(values.version);
    }
    if (values.amount !== undefined && typeof values.amount !== 'number') {
      values.amount = Number(values.amount);
    }
    values.deliveredAt = convertDateTimeToServer(values.deliveredAt);

    const entity = {
      ...receiptEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      payment: payments.find(it => it.id.toString() === values.payment?.toString()),
      supersedesReceipt: receipts.find(it => it.id.toString() === values.supersedesReceipt?.toString()),
      message: clinicMessages.find(it => it.id.toString() === values.message?.toString()),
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
          deliveredAt: displayDefaultDateTime(),
        }
      : {
          delivery: 'SMS',
          ...receiptEntity,
          deliveredAt: convertDateTimeFromServer(receiptEntity.deliveredAt),
          clinic: receiptEntity?.clinic?.id,
          payment: receiptEntity?.payment?.id,
          supersedesReceipt: receiptEntity?.supersedesReceipt?.id,
          message: receiptEntity?.message?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.receipt.home.createOrEditLabel" data-cy="ReceiptCreateUpdateHeading">
            <Translate contentKey="clinicosApp.receipt.home.createOrEditLabel">Create or edit a Receipt</Translate>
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
                  id="receipt-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.receipt.receiptNo')}
                id="receipt-receiptNo"
                name="receiptNo"
                data-cy="receiptNo"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.receipt.version')}
                id="receipt-version"
                name="version"
                data-cy="version"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  min: { value: 1, message: translate('entity.validation.min', { min: 1 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.receipt.amount')}
                id="receipt-amount"
                name="amount"
                data-cy="amount"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.receipt.linesJson')}
                id="receipt-linesJson"
                name="linesJson"
                data-cy="linesJson"
                type="textarea"
              />
              <ValidatedField
                label={translate('clinicosApp.receipt.publicToken')}
                id="receipt-publicToken"
                name="publicToken"
                data-cy="publicToken"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  maxLength: { value: 64, message: translate('entity.validation.maxlength', { max: 64 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.receipt.delivery')}
                id="receipt-delivery"
                name="delivery"
                data-cy="delivery"
                type="select"
              >
                {receiptDeliveryValues.map(receiptDelivery => (
                  <option value={receiptDelivery} key={receiptDelivery}>
                    {translate(`clinicosApp.ReceiptDelivery.${receiptDelivery}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.receipt.deliveredAt')}
                id="receipt-deliveredAt"
                name="deliveredAt"
                data-cy="deliveredAt"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
              />
              <ValidatedField
                id="receipt-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.receipt.clinic')}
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
                id="receipt-payment"
                name="payment"
                data-cy="payment"
                label={translate('clinicosApp.receipt.payment')}
                type="select"
                required
              >
                <option value="" key="0" />
                {payments
                  ? payments.map(otherEntity => (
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
                id="receipt-supersedesReceipt"
                name="supersedesReceipt"
                data-cy="supersedesReceipt"
                label={translate('clinicosApp.receipt.supersedesReceipt')}
                type="select"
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
              <ValidatedField
                id="receipt-message"
                name="message"
                data-cy="message"
                label={translate('clinicosApp.receipt.message')}
                type="select"
              >
                <option value="" key="0" />
                {clinicMessages
                  ? clinicMessages.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/receipt" replace variant="info">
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

export default ReceiptUpdate;

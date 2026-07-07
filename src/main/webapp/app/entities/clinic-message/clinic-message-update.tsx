import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getBookings } from 'app/entities/booking/booking.reducer';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { MessageChannel } from 'app/shared/model/enumerations/message-channel.model';
import { MessageStatus } from 'app/shared/model/enumerations/message-status.model';

import { createEntity, getEntity, reset, updateEntity } from './clinic-message.reducer';

export const ClinicMessageUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const bookings = useAppSelector(state => state.booking.entities);
  const clinicMessageEntity = useAppSelector(state => state.clinicMessage.entity);
  const loading = useAppSelector(state => state.clinicMessage.loading);
  const updating = useAppSelector(state => state.clinicMessage.updating);
  const updateSuccess = useAppSelector(state => state.clinicMessage.updateSuccess);
  const messageChannelValues = Object.keys(MessageChannel);
  const messageStatusValues = Object.keys(MessageStatus);

  const handleClose = () => {
    navigate(`/clinic-message${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getBookings({}));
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
    if (values.cost !== undefined && typeof values.cost !== 'number') {
      values.cost = Number(values.cost);
    }

    const entity = {
      ...clinicMessageEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      booking: bookings.find(it => it.id.toString() === values.booking?.toString()),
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
          channel: 'SMS',
          status: 'COMPOSED',
          ...clinicMessageEntity,
          clinic: clinicMessageEntity?.clinic?.id,
          booking: clinicMessageEntity?.booking?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.clinicMessage.home.createOrEditLabel" data-cy="ClinicMessageCreateUpdateHeading">
            <Translate contentKey="clinicosApp.clinicMessage.home.createOrEditLabel">Create or edit a ClinicMessage</Translate>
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
                  id="clinic-message-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.clinicMessage.channel')}
                id="clinic-message-channel"
                name="channel"
                data-cy="channel"
                type="select"
              >
                {messageChannelValues.map(messageChannel => (
                  <option value={messageChannel} key={messageChannel}>
                    {translate(`clinicosApp.MessageChannel.${messageChannel}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.clinicMessage.purpose')}
                id="clinic-message-purpose"
                name="purpose"
                data-cy="purpose"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  maxLength: { value: 40, message: translate('entity.validation.maxlength', { max: 40 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.clinicMessage.toPhone')}
                id="clinic-message-toPhone"
                name="toPhone"
                data-cy="toPhone"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  maxLength: { value: 20, message: translate('entity.validation.maxlength', { max: 20 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.clinicMessage.templateKey')}
                id="clinic-message-templateKey"
                name="templateKey"
                data-cy="templateKey"
                type="text"
                validate={{
                  maxLength: { value: 60, message: translate('entity.validation.maxlength', { max: 60 }) },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.clinicMessage.paramsJson')}
                id="clinic-message-paramsJson"
                name="paramsJson"
                data-cy="paramsJson"
                type="textarea"
              />
              <ValidatedField
                label={translate('clinicosApp.clinicMessage.status')}
                id="clinic-message-status"
                name="status"
                data-cy="status"
                type="select"
              >
                {messageStatusValues.map(messageStatus => (
                  <option value={messageStatus} key={messageStatus}>
                    {translate(`clinicosApp.MessageStatus.${messageStatus}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.clinicMessage.cost')}
                id="clinic-message-cost"
                name="cost"
                data-cy="cost"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  min: { value: 0, message: translate('entity.validation.min', { min: 0 }) },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                id="clinic-message-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.clinicMessage.clinic')}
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
                id="clinic-message-booking"
                name="booking"
                data-cy="booking"
                label={translate('clinicosApp.clinicMessage.booking')}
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
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/clinic-message" replace variant="info">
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

export default ClinicMessageUpdate;

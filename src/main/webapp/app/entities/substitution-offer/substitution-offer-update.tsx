import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getBookings } from 'app/entities/booking/booking.reducer';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getClinicMembers } from 'app/entities/clinic-member/clinic-member.reducer';
import { getEntities as getShiftInstances } from 'app/entities/shift-instance/shift-instance.reducer';
import { SubstitutionResponse } from 'app/shared/model/enumerations/substitution-response.model';
import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';

import { createEntity, getEntity, reset, updateEntity } from './substitution-offer.reducer';

export const SubstitutionOfferUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const bookings = useAppSelector(state => state.booking.entities);
  const shiftInstances = useAppSelector(state => state.shiftInstance.entities);
  const clinicMembers = useAppSelector(state => state.clinicMember.entities);
  const substitutionOfferEntity = useAppSelector(state => state.substitutionOffer.entity);
  const loading = useAppSelector(state => state.substitutionOffer.loading);
  const updating = useAppSelector(state => state.substitutionOffer.updating);
  const updateSuccess = useAppSelector(state => state.substitutionOffer.updateSuccess);
  const substitutionResponseValues = Object.keys(SubstitutionResponse);

  const handleClose = () => {
    navigate('/substitution-offer');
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
    if (values.priceDelta !== undefined && typeof values.priceDelta !== 'number') {
      values.priceDelta = Number(values.priceDelta);
    }
    values.respondedAt = convertDateTimeToServer(values.respondedAt);

    const entity = {
      ...substitutionOfferEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      booking: bookings.find(it => it.id.toString() === values.booking?.toString()),
      shiftInstance: shiftInstances.find(it => it.id.toString() === values.shiftInstance?.toString()),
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
      ? {
          respondedAt: displayDefaultDateTime(),
        }
      : {
          response: 'PENDING',
          ...substitutionOfferEntity,
          respondedAt: convertDateTimeFromServer(substitutionOfferEntity.respondedAt),
          clinic: substitutionOfferEntity?.clinic?.id,
          booking: substitutionOfferEntity?.booking?.id,
          shiftInstance: substitutionOfferEntity?.shiftInstance?.id,
          substituteMember: substitutionOfferEntity?.substituteMember?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.substitutionOffer.home.createOrEditLabel" data-cy="SubstitutionOfferCreateUpdateHeading">
            <Translate contentKey="clinicosApp.substitutionOffer.home.createOrEditLabel">Create or edit a SubstitutionOffer</Translate>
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
                  id="substitution-offer-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.substitutionOffer.priceDelta')}
                id="substitution-offer-priceDelta"
                name="priceDelta"
                data-cy="priceDelta"
                type="text"
              />
              <ValidatedField
                label={translate('clinicosApp.substitutionOffer.response')}
                id="substitution-offer-response"
                name="response"
                data-cy="response"
                type="select"
              >
                {substitutionResponseValues.map(substitutionResponse => (
                  <option value={substitutionResponse} key={substitutionResponse}>
                    {translate(`clinicosApp.SubstitutionResponse.${substitutionResponse}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.substitutionOffer.respondedAt')}
                id="substitution-offer-respondedAt"
                name="respondedAt"
                data-cy="respondedAt"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
              />
              <ValidatedField
                id="substitution-offer-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.substitutionOffer.clinic')}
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
                id="substitution-offer-booking"
                name="booking"
                data-cy="booking"
                label={translate('clinicosApp.substitutionOffer.booking')}
                type="select"
                required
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
              <FormText>
                <Translate contentKey="entity.validation.required">This field is required.</Translate>
              </FormText>
              <ValidatedField
                id="substitution-offer-shiftInstance"
                name="shiftInstance"
                data-cy="shiftInstance"
                label={translate('clinicosApp.substitutionOffer.shiftInstance')}
                type="select"
                required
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
              <FormText>
                <Translate contentKey="entity.validation.required">This field is required.</Translate>
              </FormText>
              <ValidatedField
                id="substitution-offer-substituteMember"
                name="substituteMember"
                data-cy="substituteMember"
                label={translate('clinicosApp.substitutionOffer.substituteMember')}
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
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/substitution-offer" replace variant="info">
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

export default SubstitutionOfferUpdate;

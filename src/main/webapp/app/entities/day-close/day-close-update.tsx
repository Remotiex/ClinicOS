import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, isNumber, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getUserProfiles } from 'app/entities/user-profile/user-profile.reducer';

import { createEntity, getEntity, reset, updateEntity } from './day-close.reducer';

export const DayCloseUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const userProfiles = useAppSelector(state => state.userProfile.entities);
  const dayCloseEntity = useAppSelector(state => state.dayClose.entity);
  const loading = useAppSelector(state => state.dayClose.loading);
  const updating = useAppSelector(state => state.dayClose.updating);
  const updateSuccess = useAppSelector(state => state.dayClose.updateSuccess);

  const handleClose = () => {
    navigate('/day-close');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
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
    if (values.expectedCash !== undefined && typeof values.expectedCash !== 'number') {
      values.expectedCash = Number(values.expectedCash);
    }
    if (values.countedCash !== undefined && typeof values.countedCash !== 'number') {
      values.countedCash = Number(values.countedCash);
    }
    if (values.discrepancy !== undefined && typeof values.discrepancy !== 'number') {
      values.discrepancy = Number(values.discrepancy);
    }

    const entity = {
      ...dayCloseEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      closedBy: userProfiles.find(it => it.id.toString() === values.closedBy?.toString()),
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
          ...dayCloseEntity,
          clinic: dayCloseEntity?.clinic?.id,
          closedBy: dayCloseEntity?.closedBy?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.dayClose.home.createOrEditLabel" data-cy="DayCloseCreateUpdateHeading">
            <Translate contentKey="clinicosApp.dayClose.home.createOrEditLabel">Create or edit a DayClose</Translate>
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
                  id="day-close-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.dayClose.date')}
                id="day-close-date"
                name="date"
                data-cy="date"
                type="date"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.dayClose.expectedCash')}
                id="day-close-expectedCash"
                name="expectedCash"
                data-cy="expectedCash"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.dayClose.countedCash')}
                id="day-close-countedCash"
                name="countedCash"
                data-cy="countedCash"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.dayClose.discrepancy')}
                id="day-close-discrepancy"
                name="discrepancy"
                data-cy="discrepancy"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  validate: v => isNumber(v) || translate('entity.validation.number'),
                }}
              />
              <ValidatedField
                label={translate('clinicosApp.dayClose.note')}
                id="day-close-note"
                name="note"
                data-cy="note"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                id="day-close-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.dayClose.clinic')}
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
                id="day-close-closedBy"
                name="closedBy"
                data-cy="closedBy"
                label={translate('clinicosApp.dayClose.closedBy')}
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
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/day-close" replace variant="info">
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

export default DayCloseUpdate;

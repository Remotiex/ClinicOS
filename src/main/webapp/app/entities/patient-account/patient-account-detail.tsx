import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './patient-account.reducer';

export const PatientAccountDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const patientAccountEntity = useAppSelector(state => state.patientAccount.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="patientAccountDetailsHeading">
          <Translate contentKey="clinicosApp.patientAccount.detail.title">PatientAccount</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{patientAccountEntity.id}</dd>
          <dt>
            <span id="phone">
              <Translate contentKey="clinicosApp.patientAccount.phone">Phone</Translate>
            </span>
          </dt>
          <dd>{patientAccountEntity.phone}</dd>
          <dt>
            <span id="isBlocked">
              <Translate contentKey="clinicosApp.patientAccount.isBlocked">Is Blocked</Translate>
            </span>
          </dt>
          <dd>{patientAccountEntity.isBlocked ? 'true' : 'false'}</dd>
          <dt>
            <span id="blockReason">
              <Translate contentKey="clinicosApp.patientAccount.blockReason">Block Reason</Translate>
            </span>
          </dt>
          <dd>{patientAccountEntity.blockReason}</dd>
          <dt>
            <Translate contentKey="clinicosApp.patientAccount.clinic">Clinic</Translate>
          </dt>
          <dd>{patientAccountEntity.clinic ? patientAccountEntity.clinic.name : ''}</dd>
        </dl>
        <Button as={Link as any} to="/patient-account" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/patient-account/${patientAccountEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default PatientAccountDetail;

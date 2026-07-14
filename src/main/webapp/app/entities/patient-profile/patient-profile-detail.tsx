import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './patient-profile.reducer';

export const PatientProfileDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const patientProfileEntity = useAppSelector(state => state.patientProfile.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="patientProfileDetailsHeading">
          <Translate contentKey="clinicosApp.patientProfile.detail.title">PatientProfile</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{patientProfileEntity.id}</dd>
          <dt>
            <span id="fullName">
              <Translate contentKey="clinicosApp.patientProfile.fullName">Full Name</Translate>
            </span>
          </dt>
          <dd>{patientProfileEntity.fullName}</dd>
          <dt>
            <span id="birthYear">
              <Translate contentKey="clinicosApp.patientProfile.birthYear">Birth Year</Translate>
            </span>
          </dt>
          <dd>{patientProfileEntity.birthYear}</dd>
          <dt>
            <span id="gender">
              <Translate contentKey="clinicosApp.patientProfile.gender">Gender</Translate>
            </span>
          </dt>
          <dd>{patientProfileEntity.gender}</dd>
          <dt>
            <span id="clientId">
              <Translate contentKey="clinicosApp.patientProfile.clientId">Client Id</Translate>
            </span>
          </dt>
          <dd>{patientProfileEntity.clientId}</dd>
          <dt>
            <span id="fileNumber">
              <Translate contentKey="clinicosApp.patientProfile.fileNumber">File Number</Translate>
            </span>
          </dt>
          <dd>{patientProfileEntity.fileNumber}</dd>
          <dt>
            <Translate contentKey="clinicosApp.patientProfile.clinic">Clinic</Translate>
          </dt>
          <dd>{patientProfileEntity.clinic ? patientProfileEntity.clinic.name : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.patientProfile.account">Account</Translate>
          </dt>
          <dd>{patientProfileEntity.account ? patientProfileEntity.account.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/patient-profile" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/patient-profile/${patientProfileEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default PatientProfileDetail;

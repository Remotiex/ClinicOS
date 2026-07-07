import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './operation.reducer';

export const OperationDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const operationEntity = useAppSelector(state => state.operation.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="operationDetailsHeading">
          <Translate contentKey="clinicosApp.operation.detail.title">Operation</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{operationEntity.id}</dd>
          <dt>
            <span id="startsAt">
              <Translate contentKey="clinicosApp.operation.startsAt">Starts At</Translate>
            </span>
          </dt>
          <dd>{operationEntity.startsAt ? <TextFormat value={operationEntity.startsAt} type="date" format={APP_DATE_FORMAT} /> : null}</dd>
          <dt>
            <span id="durationMin">
              <Translate contentKey="clinicosApp.operation.durationMin">Duration Min</Translate>
            </span>
          </dt>
          <dd>{operationEntity.durationMin}</dd>
          <dt>
            <span id="operationType">
              <Translate contentKey="clinicosApp.operation.operationType">Operation Type</Translate>
            </span>
          </dt>
          <dd>{operationEntity.operationType}</dd>
          <dt>
            <span id="patientName">
              <Translate contentKey="clinicosApp.operation.patientName">Patient Name</Translate>
            </span>
          </dt>
          <dd>{operationEntity.patientName}</dd>
          <dt>
            <span id="fee">
              <Translate contentKey="clinicosApp.operation.fee">Fee</Translate>
            </span>
          </dt>
          <dd>{operationEntity.fee}</dd>
          <dt>
            <span id="notes">
              <Translate contentKey="clinicosApp.operation.notes">Notes</Translate>
            </span>
          </dt>
          <dd>{operationEntity.notes}</dd>
          <dt>
            <span id="clientId">
              <Translate contentKey="clinicosApp.operation.clientId">Client Id</Translate>
            </span>
          </dt>
          <dd>{operationEntity.clientId}</dd>
          <dt>
            <Translate contentKey="clinicosApp.operation.ownerProfile">Owner Profile</Translate>
          </dt>
          <dd>{operationEntity.ownerProfile ? operationEntity.ownerProfile.fullName : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.operation.location">Location</Translate>
          </dt>
          <dd>{operationEntity.location ? operationEntity.location.name : ''}</dd>
        </dl>
        <Button as={Link as any} to="/operation" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/operation/${operationEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default OperationDetail;

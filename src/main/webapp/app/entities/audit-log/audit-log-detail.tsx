import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './audit-log.reducer';

export const AuditLogDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const auditLogEntity = useAppSelector(state => state.auditLog.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="auditLogDetailsHeading">
          <Translate contentKey="clinicosApp.auditLog.detail.title">AuditLog</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{auditLogEntity.id}</dd>
          <dt>
            <span id="entityName">
              <Translate contentKey="clinicosApp.auditLog.entityName">Entity Name</Translate>
            </span>
          </dt>
          <dd>{auditLogEntity.entityName}</dd>
          <dt>
            <span id="entityId">
              <Translate contentKey="clinicosApp.auditLog.entityId">Entity Id</Translate>
            </span>
          </dt>
          <dd>{auditLogEntity.entityId}</dd>
          <dt>
            <span id="action">
              <Translate contentKey="clinicosApp.auditLog.action">Action</Translate>
            </span>
          </dt>
          <dd>{auditLogEntity.action}</dd>
          <dt>
            <span id="beforeJson">
              <Translate contentKey="clinicosApp.auditLog.beforeJson">Before Json</Translate>
            </span>
          </dt>
          <dd>{auditLogEntity.beforeJson}</dd>
          <dt>
            <span id="afterJson">
              <Translate contentKey="clinicosApp.auditLog.afterJson">After Json</Translate>
            </span>
          </dt>
          <dd>{auditLogEntity.afterJson}</dd>
          <dt>
            <span id="at">
              <Translate contentKey="clinicosApp.auditLog.at">At</Translate>
            </span>
          </dt>
          <dd>{auditLogEntity.at ? <TextFormat value={auditLogEntity.at} type="date" format={APP_DATE_FORMAT} /> : null}</dd>
          <dt>
            <Translate contentKey="clinicosApp.auditLog.clinic">Clinic</Translate>
          </dt>
          <dd>{auditLogEntity.clinic ? auditLogEntity.clinic.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.auditLog.actorUser">Actor User</Translate>
          </dt>
          <dd>{auditLogEntity.actorUser ? auditLogEntity.actorUser.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/audit-log" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/audit-log/${auditLogEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default AuditLogDetail;

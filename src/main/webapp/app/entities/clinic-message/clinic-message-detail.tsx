import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './clinic-message.reducer';

export const ClinicMessageDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const clinicMessageEntity = useAppSelector(state => state.clinicMessage.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="clinicMessageDetailsHeading">
          <Translate contentKey="clinicosApp.clinicMessage.detail.title">ClinicMessage</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{clinicMessageEntity.id}</dd>
          <dt>
            <span id="channel">
              <Translate contentKey="clinicosApp.clinicMessage.channel">Channel</Translate>
            </span>
          </dt>
          <dd>{clinicMessageEntity.channel}</dd>
          <dt>
            <span id="purpose">
              <Translate contentKey="clinicosApp.clinicMessage.purpose">Purpose</Translate>
            </span>
          </dt>
          <dd>{clinicMessageEntity.purpose}</dd>
          <dt>
            <span id="toPhone">
              <Translate contentKey="clinicosApp.clinicMessage.toPhone">To Phone</Translate>
            </span>
          </dt>
          <dd>{clinicMessageEntity.toPhone}</dd>
          <dt>
            <span id="templateKey">
              <Translate contentKey="clinicosApp.clinicMessage.templateKey">Template Key</Translate>
            </span>
          </dt>
          <dd>{clinicMessageEntity.templateKey}</dd>
          <dt>
            <span id="paramsJson">
              <Translate contentKey="clinicosApp.clinicMessage.paramsJson">Params Json</Translate>
            </span>
          </dt>
          <dd>{clinicMessageEntity.paramsJson}</dd>
          <dt>
            <span id="status">
              <Translate contentKey="clinicosApp.clinicMessage.status">Status</Translate>
            </span>
          </dt>
          <dd>{clinicMessageEntity.status}</dd>
          <dt>
            <span id="cost">
              <Translate contentKey="clinicosApp.clinicMessage.cost">Cost</Translate>
            </span>
          </dt>
          <dd>{clinicMessageEntity.cost}</dd>
          <dt>
            <Translate contentKey="clinicosApp.clinicMessage.clinic">Clinic</Translate>
          </dt>
          <dd>{clinicMessageEntity.clinic ? clinicMessageEntity.clinic.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.clinicMessage.booking">Booking</Translate>
          </dt>
          <dd>{clinicMessageEntity.booking ? clinicMessageEntity.booking.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/clinic-message" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/clinic-message/${clinicMessageEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ClinicMessageDetail;

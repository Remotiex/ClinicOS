import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './shift-instance.reducer';

export const ShiftInstanceDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const shiftInstanceEntity = useAppSelector(state => state.shiftInstance.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="shiftInstanceDetailsHeading">
          <Translate contentKey="clinicosApp.shiftInstance.detail.title">ShiftInstance</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{shiftInstanceEntity.id}</dd>
          <dt>
            <span id="date">
              <Translate contentKey="clinicosApp.shiftInstance.date">Date</Translate>
            </span>
          </dt>
          <dd>
            {shiftInstanceEntity.date ? <TextFormat value={shiftInstanceEntity.date} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}
          </dd>
          <dt>
            <span id="startTime">
              <Translate contentKey="clinicosApp.shiftInstance.startTime">Start Time</Translate>
            </span>
          </dt>
          <dd>{shiftInstanceEntity.startTime}</dd>
          <dt>
            <span id="endTime">
              <Translate contentKey="clinicosApp.shiftInstance.endTime">End Time</Translate>
            </span>
          </dt>
          <dd>{shiftInstanceEntity.endTime}</dd>
          <dt>
            <span id="capacity">
              <Translate contentKey="clinicosApp.shiftInstance.capacity">Capacity</Translate>
            </span>
          </dt>
          <dd>{shiftInstanceEntity.capacity}</dd>
          <dt>
            <span id="status">
              <Translate contentKey="clinicosApp.shiftInstance.status">Status</Translate>
            </span>
          </dt>
          <dd>{shiftInstanceEntity.status}</dd>
          <dt>
            <span id="nextQueueNumber">
              <Translate contentKey="clinicosApp.shiftInstance.nextQueueNumber">Next Queue Number</Translate>
            </span>
          </dt>
          <dd>{shiftInstanceEntity.nextQueueNumber}</dd>
          <dt>
            <Translate contentKey="clinicosApp.shiftInstance.clinic">Clinic</Translate>
          </dt>
          <dd>{shiftInstanceEntity.clinic ? shiftInstanceEntity.clinic.name : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.shiftInstance.template">Template</Translate>
          </dt>
          <dd>{shiftInstanceEntity.template ? shiftInstanceEntity.template.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.shiftInstance.doctorMember">Doctor Member</Translate>
          </dt>
          <dd>{shiftInstanceEntity.doctorMember ? shiftInstanceEntity.doctorMember.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.shiftInstance.substituteMember">Substitute Member</Translate>
          </dt>
          <dd>{shiftInstanceEntity.substituteMember ? shiftInstanceEntity.substituteMember.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/shift-instance" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/shift-instance/${shiftInstanceEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ShiftInstanceDetail;

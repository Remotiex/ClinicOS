import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './shift-template.reducer';

export const ShiftTemplateDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const shiftTemplateEntity = useAppSelector(state => state.shiftTemplate.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="shiftTemplateDetailsHeading">
          <Translate contentKey="clinicosApp.shiftTemplate.detail.title">ShiftTemplate</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{shiftTemplateEntity.id}</dd>
          <dt>
            <span id="weekday">
              <Translate contentKey="clinicosApp.shiftTemplate.weekday">Weekday</Translate>
            </span>
          </dt>
          <dd>{shiftTemplateEntity.weekday}</dd>
          <dt>
            <span id="startTime">
              <Translate contentKey="clinicosApp.shiftTemplate.startTime">Start Time</Translate>
            </span>
          </dt>
          <dd>{shiftTemplateEntity.startTime}</dd>
          <dt>
            <span id="endTime">
              <Translate contentKey="clinicosApp.shiftTemplate.endTime">End Time</Translate>
            </span>
          </dt>
          <dd>{shiftTemplateEntity.endTime}</dd>
          <dt>
            <span id="capacity">
              <Translate contentKey="clinicosApp.shiftTemplate.capacity">Capacity</Translate>
            </span>
          </dt>
          <dd>{shiftTemplateEntity.capacity}</dd>
          <dt>
            <span id="bookingMode">
              <Translate contentKey="clinicosApp.shiftTemplate.bookingMode">Booking Mode</Translate>
            </span>
          </dt>
          <dd>{shiftTemplateEntity.bookingMode}</dd>
          <dt>
            <span id="active">
              <Translate contentKey="clinicosApp.shiftTemplate.active">Active</Translate>
            </span>
          </dt>
          <dd>{shiftTemplateEntity.active ? 'true' : 'false'}</dd>
          <dt>
            <Translate contentKey="clinicosApp.shiftTemplate.clinic">Clinic</Translate>
          </dt>
          <dd>{shiftTemplateEntity.clinic ? shiftTemplateEntity.clinic.name : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.shiftTemplate.doctorMember">Doctor Member</Translate>
          </dt>
          <dd>{shiftTemplateEntity.doctorMember ? shiftTemplateEntity.doctorMember.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/shift-template" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/shift-template/${shiftTemplateEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ShiftTemplateDetail;

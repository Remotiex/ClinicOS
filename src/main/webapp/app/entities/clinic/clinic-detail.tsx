import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './clinic.reducer';

export const ClinicDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const clinicEntity = useAppSelector(state => state.clinic.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="clinicDetailsHeading">
          <Translate contentKey="clinicosApp.clinic.detail.title">Clinic</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.id}</dd>
          <dt>
            <span id="name">
              <Translate contentKey="clinicosApp.clinic.name">Name</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.name}</dd>
          <dt>
            <span id="slug">
              <Translate contentKey="clinicosApp.clinic.slug">Slug</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.slug}</dd>
          <dt>
            <span id="specialty">
              <Translate contentKey="clinicosApp.clinic.specialty">Specialty</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.specialty}</dd>
          <dt>
            <span id="address">
              <Translate contentKey="clinicosApp.clinic.address">Address</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.address}</dd>
          <dt>
            <span id="phone">
              <Translate contentKey="clinicosApp.clinic.phone">Phone</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.phone}</dd>
          <dt>
            <span id="whatsappNumber">
              <Translate contentKey="clinicosApp.clinic.whatsappNumber">Whatsapp Number</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.whatsappNumber}</dd>
          <dt>
            <span id="confirmationMode">
              <Translate contentKey="clinicosApp.clinic.confirmationMode">Confirmation Mode</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.confirmationMode}</dd>
          <dt>
            <span id="queuePolicy">
              <Translate contentKey="clinicosApp.clinic.queuePolicy">Queue Policy</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.queuePolicy}</dd>
          <dt>
            <span id="firstVisitFeeScope">
              <Translate contentKey="clinicosApp.clinic.firstVisitFeeScope">First Visit Fee Scope</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.firstVisitFeeScope}</dd>
          <dt>
            <span id="pendingTtlMinutes">
              <Translate contentKey="clinicosApp.clinic.pendingTtlMinutes">Pending Ttl Minutes</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.pendingTtlMinutes}</dd>
          <dt>
            <span id="noShowAutoHours">
              <Translate contentKey="clinicosApp.clinic.noShowAutoHours">No Show Auto Hours</Translate>
            </span>
          </dt>
          <dd>{clinicEntity.noShowAutoHours}</dd>
        </dl>
        <Button as={Link as any} to="/clinic" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/clinic/${clinicEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ClinicDetail;

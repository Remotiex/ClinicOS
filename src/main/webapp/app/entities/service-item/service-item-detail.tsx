import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './service-item.reducer';

export const ServiceItemDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const serviceItemEntity = useAppSelector(state => state.serviceItem.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="serviceItemDetailsHeading">
          <Translate contentKey="clinicosApp.serviceItem.detail.title">ServiceItem</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{serviceItemEntity.id}</dd>
          <dt>
            <span id="kind">
              <Translate contentKey="clinicosApp.serviceItem.kind">Kind</Translate>
            </span>
          </dt>
          <dd>{serviceItemEntity.kind}</dd>
          <dt>
            <span id="nameAr">
              <Translate contentKey="clinicosApp.serviceItem.nameAr">Name Ar</Translate>
            </span>
          </dt>
          <dd>{serviceItemEntity.nameAr}</dd>
          <dt>
            <span id="price">
              <Translate contentKey="clinicosApp.serviceItem.price">Price</Translate>
            </span>
          </dt>
          <dd>{serviceItemEntity.price}</dd>
          <dt>
            <span id="followupWindowDays">
              <Translate contentKey="clinicosApp.serviceItem.followupWindowDays">Followup Window Days</Translate>
            </span>
          </dt>
          <dd>{serviceItemEntity.followupWindowDays}</dd>
          <dt>
            <span id="followupPrice">
              <Translate contentKey="clinicosApp.serviceItem.followupPrice">Followup Price</Translate>
            </span>
          </dt>
          <dd>{serviceItemEntity.followupPrice}</dd>
          <dt>
            <span id="active">
              <Translate contentKey="clinicosApp.serviceItem.active">Active</Translate>
            </span>
          </dt>
          <dd>{serviceItemEntity.active ? 'true' : 'false'}</dd>
          <dt>
            <Translate contentKey="clinicosApp.serviceItem.clinic">Clinic</Translate>
          </dt>
          <dd>{serviceItemEntity.clinic ? serviceItemEntity.clinic.name : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.serviceItem.doctorMember">Doctor Member</Translate>
          </dt>
          <dd>{serviceItemEntity.doctorMember ? serviceItemEntity.doctorMember.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/service-item" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/service-item/${serviceItemEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ServiceItemDetail;

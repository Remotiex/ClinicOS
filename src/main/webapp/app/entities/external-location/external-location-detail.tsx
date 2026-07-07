import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './external-location.reducer';

export const ExternalLocationDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const externalLocationEntity = useAppSelector(state => state.externalLocation.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="externalLocationDetailsHeading">
          <Translate contentKey="clinicosApp.externalLocation.detail.title">ExternalLocation</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{externalLocationEntity.id}</dd>
          <dt>
            <span id="name">
              <Translate contentKey="clinicosApp.externalLocation.name">Name</Translate>
            </span>
          </dt>
          <dd>{externalLocationEntity.name}</dd>
          <dt>
            <span id="area">
              <Translate contentKey="clinicosApp.externalLocation.area">Area</Translate>
            </span>
          </dt>
          <dd>{externalLocationEntity.area}</dd>
          <dt>
            <Translate contentKey="clinicosApp.externalLocation.ownerProfile">Owner Profile</Translate>
          </dt>
          <dd>{externalLocationEntity.ownerProfile ? externalLocationEntity.ownerProfile.fullName : ''}</dd>
        </dl>
        <Button as={Link as any} to="/external-location" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/external-location/${externalLocationEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ExternalLocationDetail;

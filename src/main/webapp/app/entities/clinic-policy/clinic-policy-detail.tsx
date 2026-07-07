import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './clinic-policy.reducer';

export const ClinicPolicyDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const clinicPolicyEntity = useAppSelector(state => state.clinicPolicy.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="clinicPolicyDetailsHeading">
          <Translate contentKey="clinicosApp.clinicPolicy.detail.title">ClinicPolicy</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{clinicPolicyEntity.id}</dd>
          <dt>
            <span id="version">
              <Translate contentKey="clinicosApp.clinicPolicy.version">Version</Translate>
            </span>
          </dt>
          <dd>{clinicPolicyEntity.version}</dd>
          <dt>
            <span id="contentJson">
              <Translate contentKey="clinicosApp.clinicPolicy.contentJson">Content Json</Translate>
            </span>
          </dt>
          <dd>{clinicPolicyEntity.contentJson}</dd>
          <dt>
            <span id="active">
              <Translate contentKey="clinicosApp.clinicPolicy.active">Active</Translate>
            </span>
          </dt>
          <dd>{clinicPolicyEntity.active ? 'true' : 'false'}</dd>
          <dt>
            <Translate contentKey="clinicosApp.clinicPolicy.clinic">Clinic</Translate>
          </dt>
          <dd>{clinicPolicyEntity.clinic ? clinicPolicyEntity.clinic.name : ''}</dd>
        </dl>
        <Button as={Link as any} to="/clinic-policy" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/clinic-policy/${clinicPolicyEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ClinicPolicyDetail;

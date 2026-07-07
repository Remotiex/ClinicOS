import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './clinic-member.reducer';

export const ClinicMemberDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const clinicMemberEntity = useAppSelector(state => state.clinicMember.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="clinicMemberDetailsHeading">
          <Translate contentKey="clinicosApp.clinicMember.detail.title">ClinicMember</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{clinicMemberEntity.id}</dd>
          <dt>
            <span id="role">
              <Translate contentKey="clinicosApp.clinicMember.role">Role</Translate>
            </span>
          </dt>
          <dd>{clinicMemberEntity.role}</dd>
          <dt>
            <span id="status">
              <Translate contentKey="clinicosApp.clinicMember.status">Status</Translate>
            </span>
          </dt>
          <dd>{clinicMemberEntity.status}</dd>
          <dt>
            <Translate contentKey="clinicosApp.clinicMember.clinic">Clinic</Translate>
          </dt>
          <dd>{clinicMemberEntity.clinic ? clinicMemberEntity.clinic.name : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.clinicMember.userProfile">User Profile</Translate>
          </dt>
          <dd>{clinicMemberEntity.userProfile ? clinicMemberEntity.userProfile.fullName : ''}</dd>
        </dl>
        <Button as={Link as any} to="/clinic-member" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/clinic-member/${clinicMemberEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ClinicMemberDetail;

import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './compensation-agreement.reducer';

export const CompensationAgreementDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const compensationAgreementEntity = useAppSelector(state => state.compensationAgreement.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="compensationAgreementDetailsHeading">
          <Translate contentKey="clinicosApp.compensationAgreement.detail.title">CompensationAgreement</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{compensationAgreementEntity.id}</dd>
          <dt>
            <span id="model">
              <Translate contentKey="clinicosApp.compensationAgreement.model">Model</Translate>
            </span>
          </dt>
          <dd>{compensationAgreementEntity.model}</dd>
          <dt>
            <span id="paramsJson">
              <Translate contentKey="clinicosApp.compensationAgreement.paramsJson">Params Json</Translate>
            </span>
          </dt>
          <dd>{compensationAgreementEntity.paramsJson}</dd>
          <dt>
            <span id="collectionBy">
              <Translate contentKey="clinicosApp.compensationAgreement.collectionBy">Collection By</Translate>
            </span>
          </dt>
          <dd>{compensationAgreementEntity.collectionBy}</dd>
          <dt>
            <span id="effectiveFrom">
              <Translate contentKey="clinicosApp.compensationAgreement.effectiveFrom">Effective From</Translate>
            </span>
          </dt>
          <dd>
            {compensationAgreementEntity.effectiveFrom ? (
              <TextFormat value={compensationAgreementEntity.effectiveFrom} type="date" format={APP_LOCAL_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <span id="effectiveTo">
              <Translate contentKey="clinicosApp.compensationAgreement.effectiveTo">Effective To</Translate>
            </span>
          </dt>
          <dd>
            {compensationAgreementEntity.effectiveTo ? (
              <TextFormat value={compensationAgreementEntity.effectiveTo} type="date" format={APP_LOCAL_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <Translate contentKey="clinicosApp.compensationAgreement.clinic">Clinic</Translate>
          </dt>
          <dd>{compensationAgreementEntity.clinic ? compensationAgreementEntity.clinic.name : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.compensationAgreement.doctorMember">Doctor Member</Translate>
          </dt>
          <dd>{compensationAgreementEntity.doctorMember ? compensationAgreementEntity.doctorMember.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/compensation-agreement" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/compensation-agreement/${compensationAgreementEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default CompensationAgreementDetail;

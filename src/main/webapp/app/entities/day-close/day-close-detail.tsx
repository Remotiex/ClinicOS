import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './day-close.reducer';

export const DayCloseDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const dayCloseEntity = useAppSelector(state => state.dayClose.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="dayCloseDetailsHeading">
          <Translate contentKey="clinicosApp.dayClose.detail.title">DayClose</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{dayCloseEntity.id}</dd>
          <dt>
            <span id="date">
              <Translate contentKey="clinicosApp.dayClose.date">Date</Translate>
            </span>
          </dt>
          <dd>{dayCloseEntity.date ? <TextFormat value={dayCloseEntity.date} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}</dd>
          <dt>
            <span id="expectedCash">
              <Translate contentKey="clinicosApp.dayClose.expectedCash">Expected Cash</Translate>
            </span>
          </dt>
          <dd>{dayCloseEntity.expectedCash}</dd>
          <dt>
            <span id="countedCash">
              <Translate contentKey="clinicosApp.dayClose.countedCash">Counted Cash</Translate>
            </span>
          </dt>
          <dd>{dayCloseEntity.countedCash}</dd>
          <dt>
            <span id="discrepancy">
              <Translate contentKey="clinicosApp.dayClose.discrepancy">Discrepancy</Translate>
            </span>
          </dt>
          <dd>{dayCloseEntity.discrepancy}</dd>
          <dt>
            <span id="note">
              <Translate contentKey="clinicosApp.dayClose.note">Note</Translate>
            </span>
          </dt>
          <dd>{dayCloseEntity.note}</dd>
          <dt>
            <Translate contentKey="clinicosApp.dayClose.clinic">Clinic</Translate>
          </dt>
          <dd>{dayCloseEntity.clinic ? dayCloseEntity.clinic.name : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.dayClose.closedBy">Closed By</Translate>
          </dt>
          <dd>{dayCloseEntity.closedBy ? dayCloseEntity.closedBy.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/day-close" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/day-close/${dayCloseEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default DayCloseDetail;

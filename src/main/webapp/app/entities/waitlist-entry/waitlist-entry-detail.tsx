import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './waitlist-entry.reducer';

export const WaitlistEntryDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const waitlistEntryEntity = useAppSelector(state => state.waitlistEntry.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="waitlistEntryDetailsHeading">
          <Translate contentKey="clinicosApp.waitlistEntry.detail.title">WaitlistEntry</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{waitlistEntryEntity.id}</dd>
          <dt>
            <span id="position">
              <Translate contentKey="clinicosApp.waitlistEntry.position">Position</Translate>
            </span>
          </dt>
          <dd>{waitlistEntryEntity.position}</dd>
          <dt>
            <span id="status">
              <Translate contentKey="clinicosApp.waitlistEntry.status">Status</Translate>
            </span>
          </dt>
          <dd>{waitlistEntryEntity.status}</dd>
          <dt>
            <span id="offerExpiresAt">
              <Translate contentKey="clinicosApp.waitlistEntry.offerExpiresAt">Offer Expires At</Translate>
            </span>
          </dt>
          <dd>
            {waitlistEntryEntity.offerExpiresAt ? (
              <TextFormat value={waitlistEntryEntity.offerExpiresAt} type="date" format={APP_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <Translate contentKey="clinicosApp.waitlistEntry.clinic">Clinic</Translate>
          </dt>
          <dd>{waitlistEntryEntity.clinic ? waitlistEntryEntity.clinic.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.waitlistEntry.shiftInstance">Shift Instance</Translate>
          </dt>
          <dd>{waitlistEntryEntity.shiftInstance ? waitlistEntryEntity.shiftInstance.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.waitlistEntry.profile">Profile</Translate>
          </dt>
          <dd>{waitlistEntryEntity.profile ? waitlistEntryEntity.profile.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/waitlist-entry" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/waitlist-entry/${waitlistEntryEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default WaitlistEntryDetail;

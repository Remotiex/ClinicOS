import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './substitution-offer.reducer';

export const SubstitutionOfferDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const substitutionOfferEntity = useAppSelector(state => state.substitutionOffer.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="substitutionOfferDetailsHeading">
          <Translate contentKey="clinicosApp.substitutionOffer.detail.title">SubstitutionOffer</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{substitutionOfferEntity.id}</dd>
          <dt>
            <span id="priceDelta">
              <Translate contentKey="clinicosApp.substitutionOffer.priceDelta">Price Delta</Translate>
            </span>
          </dt>
          <dd>{substitutionOfferEntity.priceDelta}</dd>
          <dt>
            <span id="response">
              <Translate contentKey="clinicosApp.substitutionOffer.response">Response</Translate>
            </span>
          </dt>
          <dd>{substitutionOfferEntity.response}</dd>
          <dt>
            <span id="respondedAt">
              <Translate contentKey="clinicosApp.substitutionOffer.respondedAt">Responded At</Translate>
            </span>
          </dt>
          <dd>
            {substitutionOfferEntity.respondedAt ? (
              <TextFormat value={substitutionOfferEntity.respondedAt} type="date" format={APP_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <Translate contentKey="clinicosApp.substitutionOffer.clinic">Clinic</Translate>
          </dt>
          <dd>{substitutionOfferEntity.clinic ? substitutionOfferEntity.clinic.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.substitutionOffer.booking">Booking</Translate>
          </dt>
          <dd>{substitutionOfferEntity.booking ? substitutionOfferEntity.booking.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.substitutionOffer.shiftInstance">Shift Instance</Translate>
          </dt>
          <dd>{substitutionOfferEntity.shiftInstance ? substitutionOfferEntity.shiftInstance.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.substitutionOffer.substituteMember">Substitute Member</Translate>
          </dt>
          <dd>{substitutionOfferEntity.substituteMember ? substitutionOfferEntity.substituteMember.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/substitution-offer" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/substitution-offer/${substitutionOfferEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default SubstitutionOfferDetail;

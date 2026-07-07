import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './payment-complaint.reducer';

export const PaymentComplaintDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const paymentComplaintEntity = useAppSelector(state => state.paymentComplaint.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="paymentComplaintDetailsHeading">
          <Translate contentKey="clinicosApp.paymentComplaint.detail.title">PaymentComplaint</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{paymentComplaintEntity.id}</dd>
          <dt>
            <span id="claimedAmount">
              <Translate contentKey="clinicosApp.paymentComplaint.claimedAmount">Claimed Amount</Translate>
            </span>
          </dt>
          <dd>{paymentComplaintEntity.claimedAmount}</dd>
          <dt>
            <span id="note">
              <Translate contentKey="clinicosApp.paymentComplaint.note">Note</Translate>
            </span>
          </dt>
          <dd>{paymentComplaintEntity.note}</dd>
          <dt>
            <span id="status">
              <Translate contentKey="clinicosApp.paymentComplaint.status">Status</Translate>
            </span>
          </dt>
          <dd>{paymentComplaintEntity.status}</dd>
          <dt>
            <Translate contentKey="clinicosApp.paymentComplaint.clinic">Clinic</Translate>
          </dt>
          <dd>{paymentComplaintEntity.clinic ? paymentComplaintEntity.clinic.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.paymentComplaint.receipt">Receipt</Translate>
          </dt>
          <dd>{paymentComplaintEntity.receipt ? paymentComplaintEntity.receipt.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.paymentComplaint.resolvedBy">Resolved By</Translate>
          </dt>
          <dd>{paymentComplaintEntity.resolvedBy ? paymentComplaintEntity.resolvedBy.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.paymentComplaint.resolutionTransaction">Resolution Transaction</Translate>
          </dt>
          <dd>{paymentComplaintEntity.resolutionTransaction ? paymentComplaintEntity.resolutionTransaction.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/payment-complaint" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/payment-complaint/${paymentComplaintEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default PaymentComplaintDetail;

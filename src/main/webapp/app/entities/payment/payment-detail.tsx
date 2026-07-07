import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './payment.reducer';

export const PaymentDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const paymentEntity = useAppSelector(state => state.payment.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="paymentDetailsHeading">
          <Translate contentKey="clinicosApp.payment.detail.title">Payment</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{paymentEntity.id}</dd>
          <dt>
            <span id="method">
              <Translate contentKey="clinicosApp.payment.method">Method</Translate>
            </span>
          </dt>
          <dd>{paymentEntity.method}</dd>
          <dt>
            <span id="amount">
              <Translate contentKey="clinicosApp.payment.amount">Amount</Translate>
            </span>
          </dt>
          <dd>{paymentEntity.amount}</dd>
          <dt>
            <span id="screenshotUrl">
              <Translate contentKey="clinicosApp.payment.screenshotUrl">Screenshot Url</Translate>
            </span>
          </dt>
          <dd>{paymentEntity.screenshotUrl}</dd>
          <dt>
            <span id="clientId">
              <Translate contentKey="clinicosApp.payment.clientId">Client Id</Translate>
            </span>
          </dt>
          <dd>{paymentEntity.clientId}</dd>
          <dt>
            <Translate contentKey="clinicosApp.payment.clinic">Clinic</Translate>
          </dt>
          <dd>{paymentEntity.clinic ? paymentEntity.clinic.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.payment.booking">Booking</Translate>
          </dt>
          <dd>{paymentEntity.booking ? paymentEntity.booking.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.payment.transaction">Transaction</Translate>
          </dt>
          <dd>{paymentEntity.transaction ? paymentEntity.transaction.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.payment.verifiedBy">Verified By</Translate>
          </dt>
          <dd>{paymentEntity.verifiedBy ? paymentEntity.verifiedBy.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/payment" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/payment/${paymentEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default PaymentDetail;

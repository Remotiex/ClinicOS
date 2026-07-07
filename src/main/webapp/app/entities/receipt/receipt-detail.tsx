import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './receipt.reducer';

export const ReceiptDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const receiptEntity = useAppSelector(state => state.receipt.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="receiptDetailsHeading">
          <Translate contentKey="clinicosApp.receipt.detail.title">Receipt</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{receiptEntity.id}</dd>
          <dt>
            <span id="receiptNo">
              <Translate contentKey="clinicosApp.receipt.receiptNo">Receipt No</Translate>
            </span>
          </dt>
          <dd>{receiptEntity.receiptNo}</dd>
          <dt>
            <span id="version">
              <Translate contentKey="clinicosApp.receipt.version">Version</Translate>
            </span>
          </dt>
          <dd>{receiptEntity.version}</dd>
          <dt>
            <span id="amount">
              <Translate contentKey="clinicosApp.receipt.amount">Amount</Translate>
            </span>
          </dt>
          <dd>{receiptEntity.amount}</dd>
          <dt>
            <span id="linesJson">
              <Translate contentKey="clinicosApp.receipt.linesJson">Lines Json</Translate>
            </span>
          </dt>
          <dd>{receiptEntity.linesJson}</dd>
          <dt>
            <span id="publicToken">
              <Translate contentKey="clinicosApp.receipt.publicToken">Public Token</Translate>
            </span>
          </dt>
          <dd>{receiptEntity.publicToken}</dd>
          <dt>
            <span id="delivery">
              <Translate contentKey="clinicosApp.receipt.delivery">Delivery</Translate>
            </span>
          </dt>
          <dd>{receiptEntity.delivery}</dd>
          <dt>
            <span id="deliveredAt">
              <Translate contentKey="clinicosApp.receipt.deliveredAt">Delivered At</Translate>
            </span>
          </dt>
          <dd>
            {receiptEntity.deliveredAt ? <TextFormat value={receiptEntity.deliveredAt} type="date" format={APP_DATE_FORMAT} /> : null}
          </dd>
          <dt>
            <Translate contentKey="clinicosApp.receipt.clinic">Clinic</Translate>
          </dt>
          <dd>{receiptEntity.clinic ? receiptEntity.clinic.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.receipt.payment">Payment</Translate>
          </dt>
          <dd>{receiptEntity.payment ? receiptEntity.payment.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.receipt.supersedesReceipt">Supersedes Receipt</Translate>
          </dt>
          <dd>{receiptEntity.supersedesReceipt ? receiptEntity.supersedesReceipt.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.receipt.message">Message</Translate>
          </dt>
          <dd>{receiptEntity.message ? receiptEntity.message.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/receipt" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/receipt/${receiptEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ReceiptDetail;

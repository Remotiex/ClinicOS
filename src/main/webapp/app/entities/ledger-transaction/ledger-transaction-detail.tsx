import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './ledger-transaction.reducer';

export const LedgerTransactionDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const ledgerTransactionEntity = useAppSelector(state => state.ledgerTransaction.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="ledgerTransactionDetailsHeading">
          <Translate contentKey="clinicosApp.ledgerTransaction.detail.title">LedgerTransaction</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{ledgerTransactionEntity.id}</dd>
          <dt>
            <span id="kind">
              <Translate contentKey="clinicosApp.ledgerTransaction.kind">Kind</Translate>
            </span>
          </dt>
          <dd>{ledgerTransactionEntity.kind}</dd>
          <dt>
            <span id="overrideReason">
              <Translate contentKey="clinicosApp.ledgerTransaction.overrideReason">Override Reason</Translate>
            </span>
          </dt>
          <dd>{ledgerTransactionEntity.overrideReason}</dd>
          <dt>
            <span id="at">
              <Translate contentKey="clinicosApp.ledgerTransaction.at">At</Translate>
            </span>
          </dt>
          <dd>
            {ledgerTransactionEntity.at ? <TextFormat value={ledgerTransactionEntity.at} type="date" format={APP_DATE_FORMAT} /> : null}
          </dd>
          <dt>
            <span id="clientId">
              <Translate contentKey="clinicosApp.ledgerTransaction.clientId">Client Id</Translate>
            </span>
          </dt>
          <dd>{ledgerTransactionEntity.clientId}</dd>
          <dt>
            <Translate contentKey="clinicosApp.ledgerTransaction.clinic">Clinic</Translate>
          </dt>
          <dd>{ledgerTransactionEntity.clinic ? ledgerTransactionEntity.clinic.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.ledgerTransaction.booking">Booking</Translate>
          </dt>
          <dd>{ledgerTransactionEntity.booking ? ledgerTransactionEntity.booking.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.ledgerTransaction.shiftInstance">Shift Instance</Translate>
          </dt>
          <dd>{ledgerTransactionEntity.shiftInstance ? ledgerTransactionEntity.shiftInstance.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.ledgerTransaction.reversesTransaction">Reverses Transaction</Translate>
          </dt>
          <dd>{ledgerTransactionEntity.reversesTransaction ? ledgerTransactionEntity.reversesTransaction.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.ledgerTransaction.createdBy">Created By</Translate>
          </dt>
          <dd>{ledgerTransactionEntity.createdBy ? ledgerTransactionEntity.createdBy.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/ledger-transaction" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/ledger-transaction/${ledgerTransactionEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default LedgerTransactionDetail;

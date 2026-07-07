import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './ledger-entry.reducer';

export const LedgerEntryDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const ledgerEntryEntity = useAppSelector(state => state.ledgerEntry.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="ledgerEntryDetailsHeading">
          <Translate contentKey="clinicosApp.ledgerEntry.detail.title">LedgerEntry</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{ledgerEntryEntity.id}</dd>
          <dt>
            <span id="amount">
              <Translate contentKey="clinicosApp.ledgerEntry.amount">Amount</Translate>
            </span>
          </dt>
          <dd>{ledgerEntryEntity.amount}</dd>
          <dt>
            <span id="memo">
              <Translate contentKey="clinicosApp.ledgerEntry.memo">Memo</Translate>
            </span>
          </dt>
          <dd>{ledgerEntryEntity.memo}</dd>
          <dt>
            <Translate contentKey="clinicosApp.ledgerEntry.clinic">Clinic</Translate>
          </dt>
          <dd>{ledgerEntryEntity.clinic ? ledgerEntryEntity.clinic.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.ledgerEntry.transaction">Transaction</Translate>
          </dt>
          <dd>{ledgerEntryEntity.transaction ? ledgerEntryEntity.transaction.id : ''}</dd>
          <dt>
            <Translate contentKey="clinicosApp.ledgerEntry.account">Account</Translate>
          </dt>
          <dd>{ledgerEntryEntity.account ? ledgerEntryEntity.account.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/ledger-entry" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/ledger-entry/${ledgerEntryEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default LedgerEntryDetail;

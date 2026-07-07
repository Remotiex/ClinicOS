import React, { useEffect, useState } from 'react';
import { Button, Col, Form, FormControl, InputGroup, Row, Table } from 'react-bootstrap';
import { Translate, getSortState, translate } from 'react-jhipster';
import { Link, useLocation, useNavigate } from 'react-router';

import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { overrideSortStateWithQueryParams } from 'app/shared/util/entity-utils';
import { ASC, DESC } from 'app/shared/util/pagination.constants';

import { getEntities, searchEntities } from './payment-complaint.reducer';

export const PaymentComplaint = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const paymentComplaintList = useAppSelector(state => state.paymentComplaint.entities);
  const loading = useAppSelector(state => state.paymentComplaint.loading);

  const getAllEntities = () => {
    if (search) {
      dispatch(
        searchEntities({
          query: search,
          sort: `${sortState.sort},${sortState.order}`,
        }),
      );
    } else {
      dispatch(
        getEntities({
          sort: `${sortState.sort},${sortState.order}`,
        }),
      );
    }
  };

  const startSearching = e => {
    if (search) {
      dispatch(
        searchEntities({
          query: search,
          sort: `${sortState.sort},${sortState.order}`,
        }),
      );
    }
    e.preventDefault();
  };

  const clear = () => {
    setSearch('');
    dispatch(getEntities({}));
  };

  const handleSearch = event => setSearch(event.target.value);

  const sortEntities = () => {
    getAllEntities();
    const endURL = `?sort=${sortState.sort},${sortState.order}`;
    if (pageLocation.search !== endURL) {
      navigate(`${pageLocation.pathname}${endURL}`);
    }
  };

  useEffect(() => {
    sortEntities();
  }, [sortState.order, sortState.sort, search]);

  const sort = p => () => {
    setSortState({
      ...sortState,
      order: sortState.order === ASC ? DESC : ASC,
      sort: p,
    });
  };

  const handleSyncList = () => {
    sortEntities();
  };

  const getSortIconByFieldName = (fieldName: string) => {
    const sortFieldName = sortState.sort;
    const { order } = sortState;
    if (sortFieldName !== fieldName) {
      return faSort;
    }
    return order === ASC ? faSortUp : faSortDown;
  };

  return (
    <div>
      <h2 id="payment-complaint-heading" data-cy="PaymentComplaintHeading">
        <Translate contentKey="clinicosApp.paymentComplaint.home.title">Payment Complaints</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.paymentComplaint.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/payment-complaint/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.paymentComplaint.home.createLabel">Create new Payment Complaint</Translate>
          </Link>
        </div>
      </h2>
      <Row>
        <Col sm="12">
          <Form onSubmit={startSearching}>
            <InputGroup>
              <FormControl
                type="text"
                name="search"
                defaultValue={search}
                onChange={handleSearch}
                placeholder={translate('clinicosApp.paymentComplaint.home.search')}
              />
              <Button className="input-group-addon">
                <FontAwesomeIcon icon="search" />
              </Button>
              <Button type="reset" className="input-group-addon" onClick={clear}>
                <FontAwesomeIcon icon="trash" />
              </Button>
            </InputGroup>
          </Form>
        </Col>
      </Row>
      <div className="table-responsive">
        {paymentComplaintList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.paymentComplaint.id">ID</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('claimedAmount')}>
                  <Translate contentKey="clinicosApp.paymentComplaint.claimedAmount">Claimed Amount</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('claimedAmount')} />
                </th>
                <th className="hand" onClick={sort('note')}>
                  <Translate contentKey="clinicosApp.paymentComplaint.note">Note</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('note')} />
                </th>
                <th className="hand" onClick={sort('status')}>
                  <Translate contentKey="clinicosApp.paymentComplaint.status">Status</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('status')} />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.paymentComplaint.clinic">Clinic</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.paymentComplaint.receipt">Receipt</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.paymentComplaint.resolvedBy">Resolved By</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.paymentComplaint.resolutionTransaction">Resolution Transaction</Translate>{' '}
                  <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {paymentComplaintList.map(paymentComplaint => (
                <tr key={`entity-${paymentComplaint.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/payment-complaint/${paymentComplaint.id}`} variant="link" size="sm">
                      {paymentComplaint.id}
                    </Button>
                  </td>
                  <td>{paymentComplaint.claimedAmount}</td>
                  <td>{paymentComplaint.note}</td>
                  <td>
                    <Translate contentKey={`clinicosApp.ComplaintStatus.${paymentComplaint.status}`} />
                  </td>
                  <td>
                    {paymentComplaint.clinic ? <Link to={`/clinic/${paymentComplaint.clinic.id}`}>{paymentComplaint.clinic.id}</Link> : ''}
                  </td>
                  <td>
                    {paymentComplaint.receipt ? (
                      <Link to={`/receipt/${paymentComplaint.receipt.id}`}>{paymentComplaint.receipt.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {paymentComplaint.resolvedBy ? (
                      <Link to={`/user-profile/${paymentComplaint.resolvedBy.id}`}>{paymentComplaint.resolvedBy.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {paymentComplaint.resolutionTransaction ? (
                      <Link to={`/ledger-transaction/${paymentComplaint.resolutionTransaction.id}`}>
                        {paymentComplaint.resolutionTransaction.id}
                      </Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button
                        as={Link as any}
                        to={`/payment-complaint/${paymentComplaint.id}`}
                        variant="info"
                        size="sm"
                        data-cy="entityDetailsButton"
                      >
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button
                        as={Link as any}
                        to={`/payment-complaint/${paymentComplaint.id}/edit`}
                        variant="primary"
                        size="sm"
                        data-cy="entityEditButton"
                      >
                        <FontAwesomeIcon icon="pencil-alt" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.edit">Edit</Translate>
                        </span>
                      </Button>
                      <Button
                        onClick={() => (globalThis.location.href = `/payment-complaint/${paymentComplaint.id}/delete`)}
                        variant="danger"
                        size="sm"
                        data-cy="entityDeleteButton"
                      >
                        <FontAwesomeIcon icon="trash" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.delete">Delete</Translate>
                        </span>
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        ) : (
          !loading && (
            <div className="alert alert-warning">
              <Translate contentKey="clinicosApp.paymentComplaint.home.notFound">No Payment Complaints found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default PaymentComplaint;

import React, { useEffect, useState } from 'react';
import { Button, Col, Form, FormControl, InputGroup, Row, Table } from 'react-bootstrap';
import { JhiItemCount, JhiPagination, TextFormat, Translate, getPaginationState, translate } from 'react-jhipster';
import { Link, useLocation, useNavigate } from 'react-router';

import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { overridePaginationStateWithQueryParams } from 'app/shared/util/entity-utils';
import { ASC, DESC, ITEMS_PER_PAGE, SORT } from 'app/shared/util/pagination.constants';

import { getEntities, searchEntities } from './ledger-transaction.reducer';

export const LedgerTransaction = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [paginationState, setPaginationState] = useState(
    overridePaginationStateWithQueryParams(getPaginationState(pageLocation, ITEMS_PER_PAGE, 'id'), pageLocation.search),
  );

  const ledgerTransactionList = useAppSelector(state => state.ledgerTransaction.entities);
  const loading = useAppSelector(state => state.ledgerTransaction.loading);
  const totalItems = useAppSelector(state => state.ledgerTransaction.totalItems);

  const getAllEntities = () => {
    if (search) {
      dispatch(
        searchEntities({
          query: search,
          page: paginationState.activePage - 1,
          size: paginationState.itemsPerPage,
          sort: `${paginationState.sort},${paginationState.order}`,
        }),
      );
    } else {
      dispatch(
        getEntities({
          page: paginationState.activePage - 1,
          size: paginationState.itemsPerPage,
          sort: `${paginationState.sort},${paginationState.order}`,
        }),
      );
    }
  };

  const startSearching = e => {
    if (search) {
      setPaginationState({
        ...paginationState,
        activePage: 1,
      });
      dispatch(
        searchEntities({
          query: search,
          page: paginationState.activePage - 1,
          size: paginationState.itemsPerPage,
          sort: `${paginationState.sort},${paginationState.order}`,
        }),
      );
    }
    e.preventDefault();
  };

  const clear = () => {
    setSearch('');
    setPaginationState({
      ...paginationState,
      activePage: 1,
    });
    dispatch(getEntities({}));
  };

  const handleSearch = event => setSearch(event.target.value);

  const sortEntities = () => {
    getAllEntities();
    const endURL = `?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`;
    if (pageLocation.search !== endURL) {
      navigate(`${pageLocation.pathname}${endURL}`);
    }
  };

  useEffect(() => {
    sortEntities();
  }, [paginationState.activePage, paginationState.order, paginationState.sort, search]);

  useEffect(() => {
    const params = new URLSearchParams(pageLocation.search);
    const page = params.get('page');
    const sort = params.get(SORT);
    if (page && sort) {
      const sortSplit = sort.split(',');
      setPaginationState({
        ...paginationState,
        activePage: +page,
        sort: sortSplit[0],
        order: sortSplit[1],
      });
    }
  }, [pageLocation.search]);

  const sort = p => () => {
    setPaginationState({
      ...paginationState,
      order: paginationState.order === ASC ? DESC : ASC,
      sort: p,
    });
  };

  const handlePagination = currentPage =>
    setPaginationState({
      ...paginationState,
      activePage: currentPage,
    });

  const handleSyncList = () => {
    sortEntities();
  };

  const getSortIconByFieldName = (fieldName: string) => {
    const sortFieldName = paginationState.sort;
    const { order } = paginationState;
    if (sortFieldName !== fieldName) {
      return faSort;
    }
    return order === ASC ? faSortUp : faSortDown;
  };

  return (
    <div>
      <h2 id="ledger-transaction-heading" data-cy="LedgerTransactionHeading">
        <Translate contentKey="clinicosApp.ledgerTransaction.home.title">Ledger Transactions</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.ledgerTransaction.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link
            to="/ledger-transaction/new"
            className="btn btn-primary jh-create-entity"
            id="jh-create-entity"
            data-cy="entityCreateButton"
          >
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.ledgerTransaction.home.createLabel">Create new Ledger Transaction</Translate>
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
                placeholder={translate('clinicosApp.ledgerTransaction.home.search')}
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
        {ledgerTransactionList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.ledgerTransaction.id">ID</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('kind')}>
                  <Translate contentKey="clinicosApp.ledgerTransaction.kind">Kind</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('kind')} />
                </th>
                <th className="hand" onClick={sort('overrideReason')}>
                  <Translate contentKey="clinicosApp.ledgerTransaction.overrideReason">Override Reason</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('overrideReason')} />
                </th>
                <th className="hand" onClick={sort('at')}>
                  <Translate contentKey="clinicosApp.ledgerTransaction.at">At</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('at')} />
                </th>
                <th className="hand" onClick={sort('clientId')}>
                  <Translate contentKey="clinicosApp.ledgerTransaction.clientId">Client Id</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('clientId')} />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.ledgerTransaction.clinic">Clinic</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.ledgerTransaction.booking">Booking</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.ledgerTransaction.shiftInstance">Shift Instance</Translate>{' '}
                  <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.ledgerTransaction.reversesTransaction">Reverses Transaction</Translate>{' '}
                  <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.ledgerTransaction.createdBy">Created By</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {ledgerTransactionList.map(ledgerTransaction => (
                <tr key={`entity-${ledgerTransaction.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/ledger-transaction/${ledgerTransaction.id}`} variant="link" size="sm">
                      {ledgerTransaction.id}
                    </Button>
                  </td>
                  <td>
                    <Translate contentKey={`clinicosApp.TransactionKind.${ledgerTransaction.kind}`} />
                  </td>
                  <td>{ledgerTransaction.overrideReason}</td>
                  <td>{ledgerTransaction.at ? <TextFormat type="date" value={ledgerTransaction.at} format={APP_DATE_FORMAT} /> : null}</td>
                  <td>{ledgerTransaction.clientId}</td>
                  <td>
                    {ledgerTransaction.clinic ? (
                      <Link to={`/clinic/${ledgerTransaction.clinic.id}`}>{ledgerTransaction.clinic.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {ledgerTransaction.booking ? (
                      <Link to={`/booking/${ledgerTransaction.booking.id}`}>{ledgerTransaction.booking.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {ledgerTransaction.shiftInstance ? (
                      <Link to={`/shift-instance/${ledgerTransaction.shiftInstance.id}`}>{ledgerTransaction.shiftInstance.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {ledgerTransaction.reversesTransaction ? (
                      <Link to={`/ledger-transaction/${ledgerTransaction.reversesTransaction.id}`}>
                        {ledgerTransaction.reversesTransaction.id}
                      </Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {ledgerTransaction.createdBy ? (
                      <Link to={`/user-profile/${ledgerTransaction.createdBy.id}`}>{ledgerTransaction.createdBy.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button
                        as={Link as any}
                        to={`/ledger-transaction/${ledgerTransaction.id}`}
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
                        to={`/ledger-transaction/${ledgerTransaction.id}/edit?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`}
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
                        onClick={() =>
                          (globalThis.location.href = `/ledger-transaction/${ledgerTransaction.id}/delete?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`)
                        }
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
              <Translate contentKey="clinicosApp.ledgerTransaction.home.notFound">No Ledger Transactions found</Translate>
            </div>
          )
        )}
      </div>
      {totalItems ? (
        <div className={ledgerTransactionList && ledgerTransactionList.length > 0 ? '' : 'd-none'}>
          <div className="justify-content-center d-flex">
            <JhiItemCount page={paginationState.activePage} total={totalItems} itemsPerPage={paginationState.itemsPerPage} i18nEnabled />
          </div>
          <div className="justify-content-center d-flex">
            <JhiPagination
              activePage={paginationState.activePage}
              onSelect={handlePagination}
              maxButtons={5}
              itemsPerPage={paginationState.itemsPerPage}
              totalItems={totalItems}
            />
          </div>
        </div>
      ) : (
        ''
      )}
    </div>
  );
};

export default LedgerTransaction;

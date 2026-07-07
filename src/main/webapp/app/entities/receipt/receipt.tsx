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

import { getEntities, searchEntities } from './receipt.reducer';

export const Receipt = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [paginationState, setPaginationState] = useState(
    overridePaginationStateWithQueryParams(getPaginationState(pageLocation, ITEMS_PER_PAGE, 'id'), pageLocation.search),
  );

  const receiptList = useAppSelector(state => state.receipt.entities);
  const loading = useAppSelector(state => state.receipt.loading);
  const totalItems = useAppSelector(state => state.receipt.totalItems);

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
      <h2 id="receipt-heading" data-cy="ReceiptHeading">
        <Translate contentKey="clinicosApp.receipt.home.title">Receipts</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.receipt.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/receipt/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.receipt.home.createLabel">Create new Receipt</Translate>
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
                placeholder={translate('clinicosApp.receipt.home.search')}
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
        {receiptList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.receipt.id">ID</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('receiptNo')}>
                  <Translate contentKey="clinicosApp.receipt.receiptNo">Receipt No</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('receiptNo')} />
                </th>
                <th className="hand" onClick={sort('version')}>
                  <Translate contentKey="clinicosApp.receipt.version">Version</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('version')} />
                </th>
                <th className="hand" onClick={sort('amount')}>
                  <Translate contentKey="clinicosApp.receipt.amount">Amount</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('amount')} />
                </th>
                <th className="hand" onClick={sort('linesJson')}>
                  <Translate contentKey="clinicosApp.receipt.linesJson">Lines Json</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('linesJson')} />
                </th>
                <th className="hand" onClick={sort('publicToken')}>
                  <Translate contentKey="clinicosApp.receipt.publicToken">Public Token</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('publicToken')} />
                </th>
                <th className="hand" onClick={sort('delivery')}>
                  <Translate contentKey="clinicosApp.receipt.delivery">Delivery</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('delivery')} />
                </th>
                <th className="hand" onClick={sort('deliveredAt')}>
                  <Translate contentKey="clinicosApp.receipt.deliveredAt">Delivered At</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('deliveredAt')} />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.receipt.clinic">Clinic</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.receipt.payment">Payment</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.receipt.supersedesReceipt">Supersedes Receipt</Translate>{' '}
                  <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.receipt.message">Message</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {receiptList.map(receipt => (
                <tr key={`entity-${receipt.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/receipt/${receipt.id}`} variant="link" size="sm">
                      {receipt.id}
                    </Button>
                  </td>
                  <td>{receipt.receiptNo}</td>
                  <td>{receipt.version}</td>
                  <td>{receipt.amount}</td>
                  <td>{receipt.linesJson}</td>
                  <td>{receipt.publicToken}</td>
                  <td>
                    <Translate contentKey={`clinicosApp.ReceiptDelivery.${receipt.delivery}`} />
                  </td>
                  <td>{receipt.deliveredAt ? <TextFormat type="date" value={receipt.deliveredAt} format={APP_DATE_FORMAT} /> : null}</td>
                  <td>{receipt.clinic ? <Link to={`/clinic/${receipt.clinic.id}`}>{receipt.clinic.id}</Link> : ''}</td>
                  <td>{receipt.payment ? <Link to={`/payment/${receipt.payment.id}`}>{receipt.payment.id}</Link> : ''}</td>
                  <td>
                    {receipt.supersedesReceipt ? (
                      <Link to={`/receipt/${receipt.supersedesReceipt.id}`}>{receipt.supersedesReceipt.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>{receipt.message ? <Link to={`/clinic-message/${receipt.message.id}`}>{receipt.message.id}</Link> : ''}</td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button as={Link as any} to={`/receipt/${receipt.id}`} variant="info" size="sm" data-cy="entityDetailsButton">
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button
                        as={Link as any}
                        to={`/receipt/${receipt.id}/edit?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`}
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
                          (globalThis.location.href = `/receipt/${receipt.id}/delete?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`)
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
              <Translate contentKey="clinicosApp.receipt.home.notFound">No Receipts found</Translate>
            </div>
          )
        )}
      </div>
      {totalItems ? (
        <div className={receiptList && receiptList.length > 0 ? '' : 'd-none'}>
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

export default Receipt;

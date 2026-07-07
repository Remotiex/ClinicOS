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

import { getEntities, searchEntities } from './booking.reducer';

export const Booking = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [paginationState, setPaginationState] = useState(
    overridePaginationStateWithQueryParams(getPaginationState(pageLocation, ITEMS_PER_PAGE, 'id'), pageLocation.search),
  );

  const bookingList = useAppSelector(state => state.booking.entities);
  const loading = useAppSelector(state => state.booking.loading);
  const totalItems = useAppSelector(state => state.booking.totalItems);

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
      <h2 id="booking-heading" data-cy="BookingHeading">
        <Translate contentKey="clinicosApp.booking.home.title">Bookings</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.booking.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/booking/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.booking.home.createLabel">Create new Booking</Translate>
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
                placeholder={translate('clinicosApp.booking.home.search')}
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
        {bookingList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.booking.id">ID</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('state')}>
                  <Translate contentKey="clinicosApp.booking.state">State</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('state')} />
                </th>
                <th className="hand" onClick={sort('queueNumber')}>
                  <Translate contentKey="clinicosApp.booking.queueNumber">Queue Number</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('queueNumber')} />
                </th>
                <th className="hand" onClick={sort('queuePosition')}>
                  <Translate contentKey="clinicosApp.booking.queuePosition">Queue Position</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('queuePosition')} />
                </th>
                <th className="hand" onClick={sort('source')}>
                  <Translate contentKey="clinicosApp.booking.source">Source</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('source')} />
                </th>
                <th className="hand" onClick={sort('isOverbook')}>
                  <Translate contentKey="clinicosApp.booking.isOverbook">Is Overbook</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('isOverbook')} />
                </th>
                <th className="hand" onClick={sort('isSkipped')}>
                  <Translate contentKey="clinicosApp.booking.isSkipped">Is Skipped</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('isSkipped')} />
                </th>
                <th className="hand" onClick={sort('cancellationReason')}>
                  <Translate contentKey="clinicosApp.booking.cancellationReason">Cancellation Reason</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('cancellationReason')} />
                </th>
                <th className="hand" onClick={sort('expiresAt')}>
                  <Translate contentKey="clinicosApp.booking.expiresAt">Expires At</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('expiresAt')} />
                </th>
                <th className="hand" onClick={sort('clientId')}>
                  <Translate contentKey="clinicosApp.booking.clientId">Client Id</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('clientId')} />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.booking.clinic">Clinic</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.booking.shiftInstance">Shift Instance</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.booking.profile">Profile</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.booking.account">Account</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.booking.visitTypeService">Visit Type Service</Translate>{' '}
                  <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.booking.parentBooking">Parent Booking</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.booking.policyVersion">Policy Version</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {bookingList.map(booking => (
                <tr key={`entity-${booking.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/booking/${booking.id}`} variant="link" size="sm">
                      {booking.id}
                    </Button>
                  </td>
                  <td>
                    <Translate contentKey={`clinicosApp.BookingState.${booking.state}`} />
                  </td>
                  <td>{booking.queueNumber}</td>
                  <td>{booking.queuePosition}</td>
                  <td>
                    <Translate contentKey={`clinicosApp.BookingSource.${booking.source}`} />
                  </td>
                  <td>{booking.isOverbook ? 'true' : 'false'}</td>
                  <td>{booking.isSkipped ? 'true' : 'false'}</td>
                  <td>{booking.cancellationReason}</td>
                  <td>{booking.expiresAt ? <TextFormat type="date" value={booking.expiresAt} format={APP_DATE_FORMAT} /> : null}</td>
                  <td>{booking.clientId}</td>
                  <td>{booking.clinic ? <Link to={`/clinic/${booking.clinic.id}`}>{booking.clinic.name}</Link> : ''}</td>
                  <td>
                    {booking.shiftInstance ? (
                      <Link to={`/shift-instance/${booking.shiftInstance.id}`}>{booking.shiftInstance.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>{booking.profile ? <Link to={`/patient-profile/${booking.profile.id}`}>{booking.profile.fullName}</Link> : ''}</td>
                  <td>{booking.account ? <Link to={`/patient-account/${booking.account.id}`}>{booking.account.id}</Link> : ''}</td>
                  <td>
                    {booking.visitTypeService ? (
                      <Link to={`/service-item/${booking.visitTypeService.id}`}>{booking.visitTypeService.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {booking.parentBooking ? <Link to={`/booking/${booking.parentBooking.id}`}>{booking.parentBooking.id}</Link> : ''}
                  </td>
                  <td>
                    {booking.policyVersion ? <Link to={`/clinic-policy/${booking.policyVersion.id}`}>{booking.policyVersion.id}</Link> : ''}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button as={Link as any} to={`/booking/${booking.id}`} variant="info" size="sm" data-cy="entityDetailsButton">
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button
                        as={Link as any}
                        to={`/booking/${booking.id}/edit?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`}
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
                          (globalThis.location.href = `/booking/${booking.id}/delete?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`)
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
              <Translate contentKey="clinicosApp.booking.home.notFound">No Bookings found</Translate>
            </div>
          )
        )}
      </div>
      {totalItems ? (
        <div className={bookingList && bookingList.length > 0 ? '' : 'd-none'}>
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

export default Booking;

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

import { getEntities, searchEntities } from './booking-event.reducer';

export const BookingEvent = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [paginationState, setPaginationState] = useState(
    overridePaginationStateWithQueryParams(getPaginationState(pageLocation, ITEMS_PER_PAGE, 'id'), pageLocation.search),
  );

  const bookingEventList = useAppSelector(state => state.bookingEvent.entities);
  const loading = useAppSelector(state => state.bookingEvent.loading);
  const totalItems = useAppSelector(state => state.bookingEvent.totalItems);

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
      <h2 id="booking-event-heading" data-cy="BookingEventHeading">
        <Translate contentKey="clinicosApp.bookingEvent.home.title">Booking Events</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.bookingEvent.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/booking-event/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.bookingEvent.home.createLabel">Create new Booking Event</Translate>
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
                placeholder={translate('clinicosApp.bookingEvent.home.search')}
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
        {bookingEventList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.bookingEvent.id">ID</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('fromState')}>
                  <Translate contentKey="clinicosApp.bookingEvent.fromState">From State</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('fromState')} />
                </th>
                <th className="hand" onClick={sort('toState')}>
                  <Translate contentKey="clinicosApp.bookingEvent.toState">To State</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('toState')} />
                </th>
                <th className="hand" onClick={sort('actorKind')}>
                  <Translate contentKey="clinicosApp.bookingEvent.actorKind">Actor Kind</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('actorKind')} />
                </th>
                <th className="hand" onClick={sort('reason')}>
                  <Translate contentKey="clinicosApp.bookingEvent.reason">Reason</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('reason')} />
                </th>
                <th className="hand" onClick={sort('meta')}>
                  <Translate contentKey="clinicosApp.bookingEvent.meta">Meta</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('meta')} />
                </th>
                <th className="hand" onClick={sort('at')}>
                  <Translate contentKey="clinicosApp.bookingEvent.at">At</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('at')} />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.bookingEvent.clinic">Clinic</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.bookingEvent.booking">Booking</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.bookingEvent.actorUser">Actor User</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {bookingEventList.map(bookingEvent => (
                <tr key={`entity-${bookingEvent.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/booking-event/${bookingEvent.id}`} variant="link" size="sm">
                      {bookingEvent.id}
                    </Button>
                  </td>
                  <td>
                    <Translate contentKey={`clinicosApp.BookingState.${bookingEvent.fromState}`} />
                  </td>
                  <td>
                    <Translate contentKey={`clinicosApp.BookingState.${bookingEvent.toState}`} />
                  </td>
                  <td>
                    <Translate contentKey={`clinicosApp.ActorKind.${bookingEvent.actorKind}`} />
                  </td>
                  <td>{bookingEvent.reason}</td>
                  <td>{bookingEvent.meta}</td>
                  <td>{bookingEvent.at ? <TextFormat type="date" value={bookingEvent.at} format={APP_DATE_FORMAT} /> : null}</td>
                  <td>{bookingEvent.clinic ? <Link to={`/clinic/${bookingEvent.clinic.id}`}>{bookingEvent.clinic.id}</Link> : ''}</td>
                  <td>{bookingEvent.booking ? <Link to={`/booking/${bookingEvent.booking.id}`}>{bookingEvent.booking.id}</Link> : ''}</td>
                  <td>
                    {bookingEvent.actorUser ? (
                      <Link to={`/user-profile/${bookingEvent.actorUser.id}`}>{bookingEvent.actorUser.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button
                        as={Link as any}
                        to={`/booking-event/${bookingEvent.id}`}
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
                        to={`/booking-event/${bookingEvent.id}/edit?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`}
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
                          (globalThis.location.href = `/booking-event/${bookingEvent.id}/delete?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`)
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
              <Translate contentKey="clinicosApp.bookingEvent.home.notFound">No Booking Events found</Translate>
            </div>
          )
        )}
      </div>
      {totalItems ? (
        <div className={bookingEventList && bookingEventList.length > 0 ? '' : 'd-none'}>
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

export default BookingEvent;

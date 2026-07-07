import React, { useEffect, useState } from 'react';
import { Button, Col, Form, FormControl, InputGroup, Row, Table } from 'react-bootstrap';
import { TextFormat, Translate, getSortState, translate } from 'react-jhipster';
import { Link, useLocation, useNavigate } from 'react-router';

import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { overrideSortStateWithQueryParams } from 'app/shared/util/entity-utils';
import { ASC, DESC } from 'app/shared/util/pagination.constants';

import { getEntities, searchEntities } from './day-close.reducer';

export const DayClose = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const dayCloseList = useAppSelector(state => state.dayClose.entities);
  const loading = useAppSelector(state => state.dayClose.loading);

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
      <h2 id="day-close-heading" data-cy="DayCloseHeading">
        <Translate contentKey="clinicosApp.dayClose.home.title">Day Closes</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.dayClose.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/day-close/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.dayClose.home.createLabel">Create new Day Close</Translate>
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
                placeholder={translate('clinicosApp.dayClose.home.search')}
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
        {dayCloseList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.dayClose.id">ID</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('date')}>
                  <Translate contentKey="clinicosApp.dayClose.date">Date</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('date')} />
                </th>
                <th className="hand" onClick={sort('expectedCash')}>
                  <Translate contentKey="clinicosApp.dayClose.expectedCash">Expected Cash</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('expectedCash')} />
                </th>
                <th className="hand" onClick={sort('countedCash')}>
                  <Translate contentKey="clinicosApp.dayClose.countedCash">Counted Cash</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('countedCash')} />
                </th>
                <th className="hand" onClick={sort('discrepancy')}>
                  <Translate contentKey="clinicosApp.dayClose.discrepancy">Discrepancy</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('discrepancy')} />
                </th>
                <th className="hand" onClick={sort('note')}>
                  <Translate contentKey="clinicosApp.dayClose.note">Note</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('note')} />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.dayClose.clinic">Clinic</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.dayClose.closedBy">Closed By</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {dayCloseList.map(dayClose => (
                <tr key={`entity-${dayClose.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/day-close/${dayClose.id}`} variant="link" size="sm">
                      {dayClose.id}
                    </Button>
                  </td>
                  <td>{dayClose.date ? <TextFormat type="date" value={dayClose.date} format={APP_LOCAL_DATE_FORMAT} /> : null}</td>
                  <td>{dayClose.expectedCash}</td>
                  <td>{dayClose.countedCash}</td>
                  <td>{dayClose.discrepancy}</td>
                  <td>{dayClose.note}</td>
                  <td>{dayClose.clinic ? <Link to={`/clinic/${dayClose.clinic.id}`}>{dayClose.clinic.name}</Link> : ''}</td>
                  <td>{dayClose.closedBy ? <Link to={`/user-profile/${dayClose.closedBy.id}`}>{dayClose.closedBy.id}</Link> : ''}</td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button as={Link as any} to={`/day-close/${dayClose.id}`} variant="info" size="sm" data-cy="entityDetailsButton">
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button as={Link as any} to={`/day-close/${dayClose.id}/edit`} variant="primary" size="sm" data-cy="entityEditButton">
                        <FontAwesomeIcon icon="pencil-alt" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.edit">Edit</Translate>
                        </span>
                      </Button>
                      <Button
                        onClick={() => (globalThis.location.href = `/day-close/${dayClose.id}/delete`)}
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
              <Translate contentKey="clinicosApp.dayClose.home.notFound">No Day Closes found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default DayClose;

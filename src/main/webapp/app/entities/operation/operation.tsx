import React, { useEffect, useState } from 'react';
import { Button, Col, Form, FormControl, InputGroup, Row, Table } from 'react-bootstrap';
import { TextFormat, Translate, getSortState, translate } from 'react-jhipster';
import { Link, useLocation, useNavigate } from 'react-router';

import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { overrideSortStateWithQueryParams } from 'app/shared/util/entity-utils';
import { ASC, DESC } from 'app/shared/util/pagination.constants';

import { getEntities, searchEntities } from './operation.reducer';

export const Operation = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const operationList = useAppSelector(state => state.operation.entities);
  const loading = useAppSelector(state => state.operation.loading);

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
      <h2 id="operation-heading" data-cy="OperationHeading">
        <Translate contentKey="clinicosApp.operation.home.title">Operations</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.operation.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/operation/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.operation.home.createLabel">Create new Operation</Translate>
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
                placeholder={translate('clinicosApp.operation.home.search')}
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
        {operationList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.operation.id">ID</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('startsAt')}>
                  <Translate contentKey="clinicosApp.operation.startsAt">Starts At</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('startsAt')} />
                </th>
                <th className="hand" onClick={sort('durationMin')}>
                  <Translate contentKey="clinicosApp.operation.durationMin">Duration Min</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('durationMin')} />
                </th>
                <th className="hand" onClick={sort('operationType')}>
                  <Translate contentKey="clinicosApp.operation.operationType">Operation Type</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('operationType')} />
                </th>
                <th className="hand" onClick={sort('patientName')}>
                  <Translate contentKey="clinicosApp.operation.patientName">Patient Name</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('patientName')} />
                </th>
                <th className="hand" onClick={sort('fee')}>
                  <Translate contentKey="clinicosApp.operation.fee">Fee</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('fee')} />
                </th>
                <th className="hand" onClick={sort('notes')}>
                  <Translate contentKey="clinicosApp.operation.notes">Notes</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('notes')} />
                </th>
                <th className="hand" onClick={sort('clientId')}>
                  <Translate contentKey="clinicosApp.operation.clientId">Client Id</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('clientId')} />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.operation.ownerProfile">Owner Profile</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.operation.location">Location</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {operationList.map(operation => (
                <tr key={`entity-${operation.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/operation/${operation.id}`} variant="link" size="sm">
                      {operation.id}
                    </Button>
                  </td>
                  <td>{operation.startsAt ? <TextFormat type="date" value={operation.startsAt} format={APP_DATE_FORMAT} /> : null}</td>
                  <td>{operation.durationMin}</td>
                  <td>{operation.operationType}</td>
                  <td>{operation.patientName}</td>
                  <td>{operation.fee}</td>
                  <td>{operation.notes}</td>
                  <td>{operation.clientId}</td>
                  <td>
                    {operation.ownerProfile ? (
                      <Link to={`/user-profile/${operation.ownerProfile.id}`}>{operation.ownerProfile.fullName}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {operation.location ? <Link to={`/external-location/${operation.location.id}`}>{operation.location.name}</Link> : ''}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button as={Link as any} to={`/operation/${operation.id}`} variant="info" size="sm" data-cy="entityDetailsButton">
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button
                        as={Link as any}
                        to={`/operation/${operation.id}/edit`}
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
                        onClick={() => (globalThis.location.href = `/operation/${operation.id}/delete`)}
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
              <Translate contentKey="clinicosApp.operation.home.notFound">No Operations found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default Operation;

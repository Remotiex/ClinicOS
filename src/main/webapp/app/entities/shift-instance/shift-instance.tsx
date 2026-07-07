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

import { getEntities, searchEntities } from './shift-instance.reducer';

export const ShiftInstance = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const shiftInstanceList = useAppSelector(state => state.shiftInstance.entities);
  const loading = useAppSelector(state => state.shiftInstance.loading);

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
      <h2 id="shift-instance-heading" data-cy="ShiftInstanceHeading">
        <Translate contentKey="clinicosApp.shiftInstance.home.title">Shift Instances</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.shiftInstance.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/shift-instance/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.shiftInstance.home.createLabel">Create new Shift Instance</Translate>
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
                placeholder={translate('clinicosApp.shiftInstance.home.search')}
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
        {shiftInstanceList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.shiftInstance.id">ID</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('date')}>
                  <Translate contentKey="clinicosApp.shiftInstance.date">Date</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('date')} />
                </th>
                <th className="hand" onClick={sort('startTime')}>
                  <Translate contentKey="clinicosApp.shiftInstance.startTime">Start Time</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('startTime')} />
                </th>
                <th className="hand" onClick={sort('endTime')}>
                  <Translate contentKey="clinicosApp.shiftInstance.endTime">End Time</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('endTime')} />
                </th>
                <th className="hand" onClick={sort('capacity')}>
                  <Translate contentKey="clinicosApp.shiftInstance.capacity">Capacity</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('capacity')} />
                </th>
                <th className="hand" onClick={sort('status')}>
                  <Translate contentKey="clinicosApp.shiftInstance.status">Status</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('status')} />
                </th>
                <th className="hand" onClick={sort('nextQueueNumber')}>
                  <Translate contentKey="clinicosApp.shiftInstance.nextQueueNumber">Next Queue Number</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('nextQueueNumber')} />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.shiftInstance.clinic">Clinic</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.shiftInstance.template">Template</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.shiftInstance.doctorMember">Doctor Member</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.shiftInstance.substituteMember">Substitute Member</Translate>{' '}
                  <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {shiftInstanceList.map(shiftInstance => (
                <tr key={`entity-${shiftInstance.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/shift-instance/${shiftInstance.id}`} variant="link" size="sm">
                      {shiftInstance.id}
                    </Button>
                  </td>
                  <td>
                    {shiftInstance.date ? <TextFormat type="date" value={shiftInstance.date} format={APP_LOCAL_DATE_FORMAT} /> : null}
                  </td>
                  <td>{shiftInstance.startTime}</td>
                  <td>{shiftInstance.endTime}</td>
                  <td>{shiftInstance.capacity}</td>
                  <td>
                    <Translate contentKey={`clinicosApp.ShiftStatus.${shiftInstance.status}`} />
                  </td>
                  <td>{shiftInstance.nextQueueNumber}</td>
                  <td>{shiftInstance.clinic ? <Link to={`/clinic/${shiftInstance.clinic.id}`}>{shiftInstance.clinic.name}</Link> : ''}</td>
                  <td>
                    {shiftInstance.template ? (
                      <Link to={`/shift-template/${shiftInstance.template.id}`}>{shiftInstance.template.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {shiftInstance.doctorMember ? (
                      <Link to={`/clinic-member/${shiftInstance.doctorMember.id}`}>{shiftInstance.doctorMember.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {shiftInstance.substituteMember ? (
                      <Link to={`/clinic-member/${shiftInstance.substituteMember.id}`}>{shiftInstance.substituteMember.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button
                        as={Link as any}
                        to={`/shift-instance/${shiftInstance.id}`}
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
                        to={`/shift-instance/${shiftInstance.id}/edit`}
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
                        onClick={() => (globalThis.location.href = `/shift-instance/${shiftInstance.id}/delete`)}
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
              <Translate contentKey="clinicosApp.shiftInstance.home.notFound">No Shift Instances found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default ShiftInstance;

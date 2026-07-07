import React, { useEffect, useState } from 'react';
import { Button, Col, Form, FormControl, InputGroup, Row, Table } from 'react-bootstrap';
import { Translate, getSortState, translate } from 'react-jhipster';
import { Link, useLocation, useNavigate } from 'react-router';

import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { overrideSortStateWithQueryParams } from 'app/shared/util/entity-utils';
import { ASC, DESC } from 'app/shared/util/pagination.constants';

import { getEntities, searchEntities } from './clinic.reducer';

export const Clinic = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const clinicList = useAppSelector(state => state.clinic.entities);
  const loading = useAppSelector(state => state.clinic.loading);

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
      <h2 id="clinic-heading" data-cy="ClinicHeading">
        <Translate contentKey="clinicosApp.clinic.home.title">Clinics</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.clinic.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/clinic/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.clinic.home.createLabel">Create new Clinic</Translate>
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
                placeholder={translate('clinicosApp.clinic.home.search')}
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
        {clinicList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.clinic.id">ID</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('name')}>
                  <Translate contentKey="clinicosApp.clinic.name">Name</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('name')} />
                </th>
                <th className="hand" onClick={sort('slug')}>
                  <Translate contentKey="clinicosApp.clinic.slug">Slug</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('slug')} />
                </th>
                <th className="hand" onClick={sort('specialty')}>
                  <Translate contentKey="clinicosApp.clinic.specialty">Specialty</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('specialty')} />
                </th>
                <th className="hand" onClick={sort('address')}>
                  <Translate contentKey="clinicosApp.clinic.address">Address</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('address')} />
                </th>
                <th className="hand" onClick={sort('phone')}>
                  <Translate contentKey="clinicosApp.clinic.phone">Phone</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('phone')} />
                </th>
                <th className="hand" onClick={sort('whatsappNumber')}>
                  <Translate contentKey="clinicosApp.clinic.whatsappNumber">Whatsapp Number</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('whatsappNumber')} />
                </th>
                <th className="hand" onClick={sort('confirmationMode')}>
                  <Translate contentKey="clinicosApp.clinic.confirmationMode">Confirmation Mode</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('confirmationMode')} />
                </th>
                <th className="hand" onClick={sort('queuePolicy')}>
                  <Translate contentKey="clinicosApp.clinic.queuePolicy">Queue Policy</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('queuePolicy')} />
                </th>
                <th className="hand" onClick={sort('firstVisitFeeScope')}>
                  <Translate contentKey="clinicosApp.clinic.firstVisitFeeScope">First Visit Fee Scope</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('firstVisitFeeScope')} />
                </th>
                <th className="hand" onClick={sort('pendingTtlMinutes')}>
                  <Translate contentKey="clinicosApp.clinic.pendingTtlMinutes">Pending Ttl Minutes</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('pendingTtlMinutes')} />
                </th>
                <th className="hand" onClick={sort('noShowAutoHours')}>
                  <Translate contentKey="clinicosApp.clinic.noShowAutoHours">No Show Auto Hours</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('noShowAutoHours')} />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {clinicList.map(clinic => (
                <tr key={`entity-${clinic.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/clinic/${clinic.id}`} variant="link" size="sm">
                      {clinic.id}
                    </Button>
                  </td>
                  <td>{clinic.name}</td>
                  <td>{clinic.slug}</td>
                  <td>{clinic.specialty}</td>
                  <td>{clinic.address}</td>
                  <td>{clinic.phone}</td>
                  <td>{clinic.whatsappNumber}</td>
                  <td>
                    <Translate contentKey={`clinicosApp.ConfirmationMode.${clinic.confirmationMode}`} />
                  </td>
                  <td>
                    <Translate contentKey={`clinicosApp.QueuePolicy.${clinic.queuePolicy}`} />
                  </td>
                  <td>
                    <Translate contentKey={`clinicosApp.FirstVisitFeeScope.${clinic.firstVisitFeeScope}`} />
                  </td>
                  <td>{clinic.pendingTtlMinutes}</td>
                  <td>{clinic.noShowAutoHours}</td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button as={Link as any} to={`/clinic/${clinic.id}`} variant="info" size="sm" data-cy="entityDetailsButton">
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button as={Link as any} to={`/clinic/${clinic.id}/edit`} variant="primary" size="sm" data-cy="entityEditButton">
                        <FontAwesomeIcon icon="pencil-alt" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.edit">Edit</Translate>
                        </span>
                      </Button>
                      <Button
                        onClick={() => (globalThis.location.href = `/clinic/${clinic.id}/delete`)}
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
              <Translate contentKey="clinicosApp.clinic.home.notFound">No Clinics found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default Clinic;

import React, { useEffect, useState } from 'react';
import { Button, Col, Form, FormControl, InputGroup, Row, Table } from 'react-bootstrap';
import { Translate, getSortState, translate } from 'react-jhipster';
import { Link, useLocation, useNavigate } from 'react-router';

import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { overrideSortStateWithQueryParams } from 'app/shared/util/entity-utils';
import { ASC, DESC } from 'app/shared/util/pagination.constants';

import { getEntities, searchEntities } from './service-item.reducer';

export const ServiceItem = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const serviceItemList = useAppSelector(state => state.serviceItem.entities);
  const loading = useAppSelector(state => state.serviceItem.loading);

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
      <h2 id="service-item-heading" data-cy="ServiceItemHeading">
        <Translate contentKey="clinicosApp.serviceItem.home.title">Service Items</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.serviceItem.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/service-item/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.serviceItem.home.createLabel">Create new Service Item</Translate>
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
                placeholder={translate('clinicosApp.serviceItem.home.search')}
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
        {serviceItemList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.serviceItem.id">ID</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('kind')}>
                  <Translate contentKey="clinicosApp.serviceItem.kind">Kind</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('kind')} />
                </th>
                <th className="hand" onClick={sort('nameAr')}>
                  <Translate contentKey="clinicosApp.serviceItem.nameAr">Name Ar</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('nameAr')} />
                </th>
                <th className="hand" onClick={sort('price')}>
                  <Translate contentKey="clinicosApp.serviceItem.price">Price</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('price')} />
                </th>
                <th className="hand" onClick={sort('followupWindowDays')}>
                  <Translate contentKey="clinicosApp.serviceItem.followupWindowDays">Followup Window Days</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('followupWindowDays')} />
                </th>
                <th className="hand" onClick={sort('followupPrice')}>
                  <Translate contentKey="clinicosApp.serviceItem.followupPrice">Followup Price</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('followupPrice')} />
                </th>
                <th className="hand" onClick={sort('active')}>
                  <Translate contentKey="clinicosApp.serviceItem.active">Active</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('active')} />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.serviceItem.clinic">Clinic</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.serviceItem.doctorMember">Doctor Member</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {serviceItemList.map(serviceItem => (
                <tr key={`entity-${serviceItem.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/service-item/${serviceItem.id}`} variant="link" size="sm">
                      {serviceItem.id}
                    </Button>
                  </td>
                  <td>
                    <Translate contentKey={`clinicosApp.ServiceKind.${serviceItem.kind}`} />
                  </td>
                  <td>{serviceItem.nameAr}</td>
                  <td>{serviceItem.price}</td>
                  <td>{serviceItem.followupWindowDays}</td>
                  <td>{serviceItem.followupPrice}</td>
                  <td>{serviceItem.active ? 'true' : 'false'}</td>
                  <td>{serviceItem.clinic ? <Link to={`/clinic/${serviceItem.clinic.id}`}>{serviceItem.clinic.name}</Link> : ''}</td>
                  <td>
                    {serviceItem.doctorMember ? (
                      <Link to={`/clinic-member/${serviceItem.doctorMember.id}`}>{serviceItem.doctorMember.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button
                        as={Link as any}
                        to={`/service-item/${serviceItem.id}`}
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
                        to={`/service-item/${serviceItem.id}/edit`}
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
                        onClick={() => (globalThis.location.href = `/service-item/${serviceItem.id}/delete`)}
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
              <Translate contentKey="clinicosApp.serviceItem.home.notFound">No Service Items found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default ServiceItem;

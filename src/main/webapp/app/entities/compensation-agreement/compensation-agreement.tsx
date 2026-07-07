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

import { getEntities, searchEntities } from './compensation-agreement.reducer';

export const CompensationAgreement = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const compensationAgreementList = useAppSelector(state => state.compensationAgreement.entities);
  const loading = useAppSelector(state => state.compensationAgreement.loading);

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
      <h2 id="compensation-agreement-heading" data-cy="CompensationAgreementHeading">
        <Translate contentKey="clinicosApp.compensationAgreement.home.title">Compensation Agreements</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.compensationAgreement.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link
            to="/compensation-agreement/new"
            className="btn btn-primary jh-create-entity"
            id="jh-create-entity"
            data-cy="entityCreateButton"
          >
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.compensationAgreement.home.createLabel">Create new Compensation Agreement</Translate>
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
                placeholder={translate('clinicosApp.compensationAgreement.home.search')}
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
        {compensationAgreementList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.compensationAgreement.id">ID</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('model')}>
                  <Translate contentKey="clinicosApp.compensationAgreement.model">Model</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('model')} />
                </th>
                <th className="hand" onClick={sort('paramsJson')}>
                  <Translate contentKey="clinicosApp.compensationAgreement.paramsJson">Params Json</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('paramsJson')} />
                </th>
                <th className="hand" onClick={sort('collectionBy')}>
                  <Translate contentKey="clinicosApp.compensationAgreement.collectionBy">Collection By</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('collectionBy')} />
                </th>
                <th className="hand" onClick={sort('effectiveFrom')}>
                  <Translate contentKey="clinicosApp.compensationAgreement.effectiveFrom">Effective From</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('effectiveFrom')} />
                </th>
                <th className="hand" onClick={sort('effectiveTo')}>
                  <Translate contentKey="clinicosApp.compensationAgreement.effectiveTo">Effective To</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('effectiveTo')} />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.compensationAgreement.clinic">Clinic</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.compensationAgreement.doctorMember">Doctor Member</Translate>{' '}
                  <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {compensationAgreementList.map(compensationAgreement => (
                <tr key={`entity-${compensationAgreement.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/compensation-agreement/${compensationAgreement.id}`} variant="link" size="sm">
                      {compensationAgreement.id}
                    </Button>
                  </td>
                  <td>
                    <Translate contentKey={`clinicosApp.CompModel.${compensationAgreement.model}`} />
                  </td>
                  <td>{compensationAgreement.paramsJson}</td>
                  <td>
                    <Translate contentKey={`clinicosApp.CollectionBy.${compensationAgreement.collectionBy}`} />
                  </td>
                  <td>
                    {compensationAgreement.effectiveFrom ? (
                      <TextFormat type="date" value={compensationAgreement.effectiveFrom} format={APP_LOCAL_DATE_FORMAT} />
                    ) : null}
                  </td>
                  <td>
                    {compensationAgreement.effectiveTo ? (
                      <TextFormat type="date" value={compensationAgreement.effectiveTo} format={APP_LOCAL_DATE_FORMAT} />
                    ) : null}
                  </td>
                  <td>
                    {compensationAgreement.clinic ? (
                      <Link to={`/clinic/${compensationAgreement.clinic.id}`}>{compensationAgreement.clinic.name}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {compensationAgreement.doctorMember ? (
                      <Link to={`/clinic-member/${compensationAgreement.doctorMember.id}`}>{compensationAgreement.doctorMember.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button
                        as={Link as any}
                        to={`/compensation-agreement/${compensationAgreement.id}`}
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
                        to={`/compensation-agreement/${compensationAgreement.id}/edit`}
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
                        onClick={() => (globalThis.location.href = `/compensation-agreement/${compensationAgreement.id}/delete`)}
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
              <Translate contentKey="clinicosApp.compensationAgreement.home.notFound">No Compensation Agreements found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default CompensationAgreement;

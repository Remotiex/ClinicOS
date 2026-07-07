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

import { getEntities, searchEntities } from './substitution-offer.reducer';

export const SubstitutionOffer = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const substitutionOfferList = useAppSelector(state => state.substitutionOffer.entities);
  const loading = useAppSelector(state => state.substitutionOffer.loading);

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
      <h2 id="substitution-offer-heading" data-cy="SubstitutionOfferHeading">
        <Translate contentKey="clinicosApp.substitutionOffer.home.title">Substitution Offers</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="clinicosApp.substitutionOffer.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link
            to="/substitution-offer/new"
            className="btn btn-primary jh-create-entity"
            id="jh-create-entity"
            data-cy="entityCreateButton"
          >
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="clinicosApp.substitutionOffer.home.createLabel">Create new Substitution Offer</Translate>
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
                placeholder={translate('clinicosApp.substitutionOffer.home.search')}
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
        {substitutionOfferList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="clinicosApp.substitutionOffer.id">ID</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('priceDelta')}>
                  <Translate contentKey="clinicosApp.substitutionOffer.priceDelta">Price Delta</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('priceDelta')} />
                </th>
                <th className="hand" onClick={sort('response')}>
                  <Translate contentKey="clinicosApp.substitutionOffer.response">Response</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('response')} />
                </th>
                <th className="hand" onClick={sort('respondedAt')}>
                  <Translate contentKey="clinicosApp.substitutionOffer.respondedAt">Responded At</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('respondedAt')} />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.substitutionOffer.clinic">Clinic</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.substitutionOffer.booking">Booking</Translate> <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.substitutionOffer.shiftInstance">Shift Instance</Translate>{' '}
                  <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  <Translate contentKey="clinicosApp.substitutionOffer.substituteMember">Substitute Member</Translate>{' '}
                  <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {substitutionOfferList.map(substitutionOffer => (
                <tr key={`entity-${substitutionOffer.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/substitution-offer/${substitutionOffer.id}`} variant="link" size="sm">
                      {substitutionOffer.id}
                    </Button>
                  </td>
                  <td>{substitutionOffer.priceDelta}</td>
                  <td>
                    <Translate contentKey={`clinicosApp.SubstitutionResponse.${substitutionOffer.response}`} />
                  </td>
                  <td>
                    {substitutionOffer.respondedAt ? (
                      <TextFormat type="date" value={substitutionOffer.respondedAt} format={APP_DATE_FORMAT} />
                    ) : null}
                  </td>
                  <td>
                    {substitutionOffer.clinic ? (
                      <Link to={`/clinic/${substitutionOffer.clinic.id}`}>{substitutionOffer.clinic.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {substitutionOffer.booking ? (
                      <Link to={`/booking/${substitutionOffer.booking.id}`}>{substitutionOffer.booking.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {substitutionOffer.shiftInstance ? (
                      <Link to={`/shift-instance/${substitutionOffer.shiftInstance.id}`}>{substitutionOffer.shiftInstance.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td>
                    {substitutionOffer.substituteMember ? (
                      <Link to={`/clinic-member/${substitutionOffer.substituteMember.id}`}>{substitutionOffer.substituteMember.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button
                        as={Link as any}
                        to={`/substitution-offer/${substitutionOffer.id}`}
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
                        to={`/substitution-offer/${substitutionOffer.id}/edit`}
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
                        onClick={() => (globalThis.location.href = `/substitution-offer/${substitutionOffer.id}/delete`)}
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
              <Translate contentKey="clinicosApp.substitutionOffer.home.notFound">No Substitution Offers found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default SubstitutionOffer;

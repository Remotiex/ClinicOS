import React, { useEffect, useState } from 'react';
import { Link } from 'react-router';
import { Badge, Button, FormControl, InputGroup, Table } from 'react-bootstrap';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getAdminClinics } from './clinics-admin.reducer.ex';

/**
 * Super-admin dashboard: list / search onboarded clinics. Reachable at /ex/admin/clinics
 * (gated to ROLE_ADMIN by the route in app/ex/routes.tsx).
 */
export const ClinicsAdminEx = () => {
  const dispatch = useAppDispatch();
  const clinics = useAppSelector(state => state.clinicsAdminEx.clinics);
  const loading = useAppSelector(state => state.clinicsAdminEx.loading);
  const [search, setSearch] = useState('');

  useEffect(() => {
    dispatch(getAdminClinics(undefined));
  }, [dispatch]);

  const runSearch = () => dispatch(getAdminClinics(search.trim() || undefined));
  const clearSearch = () => {
    setSearch('');
    dispatch(getAdminClinics(undefined));
  };

  return (
    <div>
      <h2 id="clinics-admin-heading" data-cy="ClinicsAdminHeading" className="d-flex justify-content-between align-items-center">
        <span>Onboarded Clinics</span>
        <Button variant="info" onClick={runSearch} disabled={loading}>
          <FontAwesomeIcon icon="sync" spin={loading} /> Refresh
        </Button>
      </h2>

      <InputGroup className="mb-3" style={{ maxWidth: 480 }}>
        <FormControl
          type="text"
          value={search}
          onChange={e => setSearch(e.target.value)}
          onKeyDown={e => e.key === 'Enter' && runSearch()}
          placeholder="Search clinics (name, specialty, address)…"
          data-cy="clinicsAdminSearch"
        />
        <Button variant="primary" onClick={runSearch} disabled={loading}>
          <FontAwesomeIcon icon="search" /> Search
        </Button>
        {search && (
          <Button variant="outline-secondary" onClick={clearSearch}>
            Clear
          </Button>
        )}
      </InputGroup>

      <div className="table-responsive">
        {clinics && clinics.length > 0 ? (
          <Table responsive hover>
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Slug</th>
                <th>Specialty</th>
                <th>Owner</th>
                <th>Owner phone</th>
                <th>Confirmation</th>
                <th>Queue policy</th>
              </tr>
            </thead>
            <tbody>
              {clinics.map(clinic => (
                <tr key={clinic.clinicId} data-cy="entityTable">
                  <td>{clinic.clinicId}</td>
                  <td>
                    <Link to={`/ex/admin/clinics/${clinic.clinicId}`}>{clinic.name}</Link>
                  </td>
                  <td>
                    <code>{clinic.slug}</code>
                  </td>
                  <td>{clinic.specialty ?? '—'}</td>
                  <td>{clinic.ownerFullName ?? '—'}</td>
                  <td dir="ltr">{clinic.ownerPhone ?? '—'}</td>
                  <td>{clinic.confirmationMode ? <Badge bg="secondary">{clinic.confirmationMode}</Badge> : '—'}</td>
                  <td>{clinic.queuePolicy ? <Badge bg="secondary">{clinic.queuePolicy}</Badge> : '—'}</td>
                </tr>
              ))}
            </tbody>
          </Table>
        ) : (
          !loading && <div className="alert alert-warning">No clinics found</div>
        )}
      </div>
    </div>
  );
};

export default ClinicsAdminEx;

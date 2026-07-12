import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router';
import { Badge, Button, Card, Col, Row, Table } from 'react-bootstrap';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getClinicOverview } from './clinic-overview.reducer.ex';

const WEEKDAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
const dash = (v: string | number | null | undefined) => (v === null || v === undefined || v === '' ? '—' : String(v));

/** Super-admin read-only view of one clinic's full configuration. Route: /ex/admin/clinics/:clinicId */
export const ClinicDetailEx = () => {
  const dispatch = useAppDispatch();
  const { clinicId } = useParams<{ clinicId: string }>();
  const overview = useAppSelector(state => state.clinicOverviewEx.overview);
  const loading = useAppSelector(state => state.clinicOverviewEx.loading);

  useEffect(() => {
    if (clinicId) {
      dispatch(getClinicOverview(Number(clinicId)));
    }
  }, [dispatch, clinicId]);

  if (loading && !overview) {
    return <div className="p-3">Loading…</div>;
  }
  if (!overview) {
    return <div className="alert alert-warning">No data</div>;
  }

  const { settings, activePolicy, staff, services, shifts, compensation } = overview;
  const doctorName = (memberId?: number | null) => dash(staff.find(s => s.memberId === memberId)?.fullName ?? memberId ?? null);

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h2 className="mb-0">
          {settings.name} <small className="text-muted">/{settings.slug}</small>
        </h2>
        <Button as={Link as any} to="/ex/admin/clinics" variant="outline-secondary" size="sm">
          <FontAwesomeIcon icon="arrow-left" /> Back to clinics
        </Button>
      </div>

      <Card className="mb-3">
        <Card.Header>Settings</Card.Header>
        <Card.Body>
          <Row>
            <Col md={6}>
              <div>Specialty: {dash(settings.specialty)}</div>
              <div>Address: {dash(settings.address)}</div>
              <div dir="ltr">Phone: {dash(settings.phone)}</div>
              <div dir="ltr">WhatsApp: {dash(settings.whatsappNumber)}</div>
            </Col>
            <Col md={6}>
              <div>Confirmation: {dash(settings.confirmationMode)}</div>
              <div>Queue policy: {dash(settings.queuePolicy)}</div>
              <div>First-visit fee: {dash(settings.firstVisitFeeScope)}</div>
              <div>Pending TTL (min): {dash(settings.pendingTtlMinutes)}</div>
              <div>No-show auto (h): {dash(settings.noShowAutoHours)}</div>
            </Col>
          </Row>
        </Card.Body>
      </Card>

      <Card className="mb-3">
        <Card.Header>Booking policy</Card.Header>
        <Card.Body>
          {activePolicy ? (
            <>
              <div className="mb-2">
                Version {activePolicy.version} <Badge bg="success">active</Badge>
              </div>
              <pre className="bg-light p-2 mb-0" style={{ whiteSpace: 'pre-wrap' }}>
                {activePolicy.contentJson}
              </pre>
            </>
          ) : (
            <span className="text-muted">No policy published</span>
          )}
        </Card.Body>
      </Card>

      <Card className="mb-3">
        <Card.Header>Staff ({staff.length})</Card.Header>
        <Table responsive hover className="mb-0">
          <thead>
            <tr>
              <th>Role</th>
              <th>Name</th>
              <th>Phone</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {staff.map(s => (
              <tr key={s.memberId}>
                <td>
                  <Badge bg="secondary">{s.role}</Badge>
                </td>
                <td>{dash(s.fullName)}</td>
                <td dir="ltr">{dash(s.phone)}</td>
                <td>{s.status === 'ACTIVE' ? <Badge bg="success">ACTIVE</Badge> : <Badge bg="warning">DEACTIVATED</Badge>}</td>
              </tr>
            ))}
          </tbody>
        </Table>
      </Card>

      <Card className="mb-3">
        <Card.Header>Price list ({services.length})</Card.Header>
        <Table responsive hover className="mb-0">
          <thead>
            <tr>
              <th>Kind</th>
              <th>Name</th>
              <th>Price</th>
              <th>Follow-up</th>
              <th>Scope</th>
              <th>Active</th>
            </tr>
          </thead>
          <tbody>
            {services.map(s => (
              <tr key={s.id}>
                <td>{s.kind}</td>
                <td>{dash(s.nameAr)}</td>
                <td>{dash(s.price)}</td>
                <td>{s.followupWindowDays ? `${s.followupWindowDays}d @ ${dash(s.followupPrice)}` : '—'}</td>
                <td>{s.doctorMemberId ? dash(s.doctorName) : <em className="text-muted">Clinic</em>}</td>
                <td>{s.active ? '✓' : '—'}</td>
              </tr>
            ))}
          </tbody>
        </Table>
      </Card>

      <Card className="mb-3">
        <Card.Header>Shifts ({shifts.length})</Card.Header>
        <Table responsive hover className="mb-0">
          <thead>
            <tr>
              <th>Doctor</th>
              <th>Day</th>
              <th>Time</th>
              <th>Capacity</th>
              <th>Mode</th>
              <th>Active</th>
            </tr>
          </thead>
          <tbody>
            {shifts.map(t => (
              <tr key={t.id}>
                <td>{dash(t.doctorName)}</td>
                <td>{WEEKDAYS[t.weekday] ?? t.weekday}</td>
                <td dir="ltr">
                  {t.startTime}–{t.endTime}
                </td>
                <td>{t.capacity}</td>
                <td>{dash(t.bookingMode)}</td>
                <td>{t.active ? '✓' : '—'}</td>
              </tr>
            ))}
          </tbody>
        </Table>
      </Card>

      <Card className="mb-3">
        <Card.Header>Compensation ({compensation.length})</Card.Header>
        <Table responsive hover className="mb-0">
          <thead>
            <tr>
              <th>Doctor</th>
              <th>Model</th>
              <th>Params</th>
              <th>Collection</th>
              <th>From</th>
              <th>To</th>
            </tr>
          </thead>
          <tbody>
            {compensation.map(c => (
              <tr key={c.id}>
                <td>{doctorName(c.doctorMemberId)}</td>
                <td>
                  <Badge bg="secondary">{c.model}</Badge>
                </td>
                <td>
                  <code>{dash(c.paramsJson)}</code>
                </td>
                <td>{dash(c.collectionBy)}</td>
                <td dir="ltr">{c.effectiveFrom}</td>
                <td dir="ltr">{dash(c.effectiveTo)}</td>
              </tr>
            ))}
          </tbody>
        </Table>
      </Card>
    </div>
  );
};

export default ClinicDetailEx;

import React, { useEffect, useRef } from 'react';
import { Button } from 'react-bootstrap';
import { Translate, translate } from 'react-jhipster';
import { Link, NavLink, Navigate, useParams } from 'react-router';

import { faMessage } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppSelector } from 'app/config/store';
import { canSupport } from 'app/ex/console/staff-roles.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PageHeaderEx } from 'app/ex/ui/page-header.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';
import { useFormatEx } from 'app/ex/ui/use-format.ex';

import ClinicActivityEx from './clinic-activity.ex';
import ClinicAuditEx from './clinic-audit.ex';
import ClinicOverviewEx from './clinic-overview.ex';
import ClinicStaffEx from './clinic-staff.ex';
import ClinicSubscriptionEx from './clinic-subscription.ex';
import { IClinicOverviewEx } from './clinic.model.ex';

/** One clinic, in tabs that each have an address. Route: /ex/admin/clinics/:clinicId/:tab? */
export const ClinicEx = () => {
  const { clinicId = '', tab = 'overview' } = useParams();
  // The key drops one clinic's data before another one opens.
  return <Clinic key={clinicId} clinicId={clinicId} tab={tab} />;
};

const Clinic = ({ clinicId, tab }: { clinicId: string; tab: string }) => {
  const { label } = useFormatEx();
  const support = canSupport(useAppSelector(state => state.authentication.account.authorities));
  const address = `/ex/admin/clinics/${clinicId}`;
  const { data, reload, ...state } = useFetchEx<IClinicOverviewEx>(`api/admin/ex/clinics/${encodeURIComponent(clinicId)}/overview`);

  // On a phone the tabs scroll sideways, and the open one may be past the edge.
  const navRef = useRef<HTMLElement>(null);
  const loaded = !!data;
  useEffect(() => {
    navRef.current?.querySelector('.active')?.scrollIntoView?.({ block: 'nearest', inline: 'nearest' });
  }, [tab, loaded]);

  // Management may not read the audit log, and the server refuses it too.
  const tabs = ['overview', 'activity', 'staff', 'subscription', ...(support ? ['audit'] : [])];
  if (!tabs.includes(tab)) {
    return <Navigate to={address} replace />;
  }

  const ownerPhone = data?.summary.ownerPhone?.replace(/\D/g, '');
  return (
    <>
      <Link to="/ex/admin/clinics" className="back-ex">
        <Translate contentKey="exConsole.clinic.back">All clinics</Translate>
      </Link>
      <LoadingEx {...state} reload={reload} hasData={!!data}>
        {data && (
          <>
            <PageHeaderEx
              title={data.settings.name}
              subtitle={
                <>
                  <bdi>{data.summary.ownerFullName ?? '—'}</bdi>
                  {translate('exConsole.common.separator')}
                  <bdi dir="ltr">{data.summary.ownerPhone ?? '—'}</bdi>
                </>
              }
              actions={
                support &&
                ownerPhone && (
                  <Button href={`https://wa.me/${ownerPhone}`} target="_blank" rel="noopener noreferrer" variant="outline-primary">
                    <FontAwesomeIcon icon={faMessage} aria-hidden />{' '}
                    <Translate contentKey="exConsole.clinic.whatsappOwner">WhatsApp the owner</Translate>
                  </Button>
                )
              }
            />
            <nav ref={navRef} className="tabs-ex" aria-label={translate('exConsole.clinic.sections')}>
              {tabs.map(name => (
                <NavLink key={name} to={name === 'overview' ? address : `${address}/${name}`} end>
                  {label('clinic.tab', name)}
                </NavLink>
              ))}
            </nav>
            {tab === 'overview' && <ClinicOverviewEx overview={data} />}
            {tab === 'activity' && <ClinicActivityEx clinicId={clinicId} />}
            {tab === 'staff' && <ClinicStaffEx clinicId={clinicId} staff={data.staff} support={support} onChange={reload} />}
            {tab === 'subscription' && <ClinicSubscriptionEx clinicId={clinicId} support={support} />}
            {tab === 'audit' && <ClinicAuditEx clinicId={clinicId} />}
          </>
        )}
      </LoadingEx>
    </>
  );
};

export default ClinicEx;

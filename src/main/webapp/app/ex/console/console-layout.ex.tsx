import React, { useState } from 'react';
import { Offcanvas } from 'react-bootstrap';
import { Storage, Translate, translate } from 'react-jhipster';
import { NavLink } from 'react-router';

import {
  IconDefinition,
  faBars,
  faBell,
  faBook,
  faBullhorn,
  faChartLine,
  faCogs,
  faHeart,
  faHospital,
  faHourglassHalf,
  faLanguage,
  faLock,
  faMessage,
  faSignOutAlt,
  faTachometerAlt,
  faTags,
  faTasks,
  faToggleOn,
  faUser,
  faUserPlus,
  faUsers,
  faXmark,
} from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { languages, locales } from 'app/config/translation';
import { hasAnyAuthority } from 'app/shared/auth/private-route';
import { Authority } from 'app/shared/jhipster/constants';
import { setLocale } from 'app/shared/reducers/locale';

import { canSeeDashboard, canSupport } from './staff-roles.ex';

interface ILink {
  to: string;
  icon: IconDefinition;
  text: string;
}

const Brand = () => (
  <div className="console-ex-brand">
    <img src="content/images/clinicos-icon.svg" alt="" />
    <span dir="ltr">Clinic OS</span>
  </div>
);

const Links = ({ title, links, onFollow }: { title?: string; links: ILink[]; onFollow: () => void }) => (
  <>
    {title && (
      <h2>
        <Translate contentKey={title}>Group</Translate>
      </h2>
    )}
    <ul>
      {links.map(({ to, icon, text }) => (
        <li key={to}>
          <NavLink to={to} end={to.endsWith('user-management')} onClick={onFollow}>
            <FontAwesomeIcon icon={icon} fixedWidth aria-hidden />
            <Translate contentKey={text}>{to}</Translate>
          </NavLink>
        </li>
      ))}
    </ul>
  </>
);

/** Around every page for the Clinic OS team: the side menu, which is a drawer on phones and tablets. */
export const ConsoleLayoutEx = ({ children }: { children: React.ReactNode }) => {
  const dispatch = useAppDispatch();
  const [open, setOpen] = useState(false);
  const { account } = useAppSelector(state => state.authentication);
  const currentLocale = useAppSelector(state => state.locale.currentLocale);
  const { inProduction, isOpenAPIEnabled } = useAppSelector(state => state.applicationProfile);
  const isAdmin = hasAnyAuthority(account.authorities, [Authority.ADMIN]);
  const close = () => setOpen(false);

  const chooseLanguage = (locale: string) => {
    Storage.session.set('locale', locale);
    dispatch(setLocale(locale));
  };

  const clinicLinks: ILink[] = [{ to: '/ex/admin/clinics', icon: faHospital, text: 'exConsole.menu.clinics' }];
  if (canSeeDashboard(account.authorities)) {
    clinicLinks.unshift({ to: '/ex/admin/dashboard', icon: faChartLine, text: 'exConsole.menu.dashboard' });
  }
  if (canSupport(account.authorities)) {
    clinicLinks.push(
      { to: '/ex/admin/attention', icon: faBell, text: 'exConsole.menu.attention' },
      { to: '/ex/admin/messages', icon: faMessage, text: 'exConsole.menu.messages' },
      { to: '/ex/admin/notices', icon: faBullhorn, text: 'exConsole.menu.notices' },
    );
  }
  const systemLinks: ILink[] = [
    { to: '/admin/metrics', icon: faTachometerAlt, text: 'global.menu.admin.metrics' },
    { to: '/admin/health', icon: faHeart, text: 'global.menu.admin.health' },
    { to: '/admin/configuration', icon: faCogs, text: 'global.menu.admin.configuration' },
    { to: '/admin/logs', icon: faTasks, text: 'global.menu.admin.logs' },
  ];
  if (isOpenAPIEnabled) {
    systemLinks.push({ to: '/admin/docs', icon: faBook, text: 'global.menu.admin.apidocs' });
  }

  return (
    <div className="console-ex">
      <a className="console-ex-skip" href="#console-main" onClick={skipToMain}>
        <Translate contentKey="exConsole.menu.skip">Skip to the content</Translate>
      </a>
      <div className="console-ex-top">
        <button type="button" aria-label={translate('exConsole.menu.open')} aria-expanded={open} onClick={() => setOpen(true)}>
          <FontAwesomeIcon icon={faBars} />
        </button>
        <Brand />
      </div>

      <Offcanvas
        show={open}
        onHide={close}
        responsive="lg"
        placement="start"
        className="console-ex-side"
        aria-label={translate('exConsole.menu.main')}
      >
        <div className="console-ex-side-top">
          <Brand />
          <button type="button" className="d-lg-none" aria-label={translate('exConsole.menu.close')} onClick={close}>
            <FontAwesomeIcon icon={faXmark} />
          </button>
        </div>
        {!inProduction && (
          <p className="console-ex-development">
            <Translate contentKey="exConsole.menu.development">Development</Translate>
          </p>
        )}
        <nav aria-label={translate('exConsole.menu.main')} data-cy="consoleMenu">
          <Links links={clinicLinks} onFollow={close} />
          <Links
            title="exConsole.menu.offer"
            onFollow={close}
            links={[
              { to: '/ex/admin/plans', icon: faTags, text: 'exConsole.menu.plans' },
              { to: '/ex/admin/features', icon: faToggleOn, text: 'exConsole.menu.features' },
              { to: '/ex/admin/trial', icon: faHourglassHalf, text: 'exConsole.menu.trial' },
            ]}
          />
          {isAdmin && (
            <>
              <Links
                title="exConsole.menu.team"
                onFollow={close}
                links={[
                  { to: '/admin/user-management', icon: faUsers, text: 'exConsole.menu.allUsers' },
                  { to: '/ex/admin/staff-accounts/new', icon: faUserPlus, text: 'exConsole.menu.newStaff' },
                ]}
              />
              <Links title="exConsole.menu.system" onFollow={close} links={systemLinks} />
            </>
          )}
          <Links
            title="global.menu.account.main"
            onFollow={close}
            links={[
              { to: '/account/settings', icon: faUser, text: 'global.menu.account.settings' },
              { to: '/account/password', icon: faLock, text: 'global.menu.account.password' },
              { to: '/logout', icon: faSignOutAlt, text: 'global.menu.account.logout' },
            ]}
          />
        </nav>
        <div className="console-ex-foot">
          {locales
            .filter(locale => locale !== currentLocale)
            .map(locale => (
              <button key={locale} type="button" lang={locale} onClick={() => chooseLanguage(locale)}>
                <FontAwesomeIcon icon={faLanguage} fixedWidth aria-hidden /> {languages[locale].name}
              </button>
            ))}
          <span dir="auto">{account.login}</span>
        </div>
      </Offcanvas>

      <main id="console-main" className="console-ex-main" tabIndex={-1}>
        {children}
      </main>
    </div>
  );
};

/** The page has a <base>, so a plain #link would leave the current page. */
const skipToMain = (event: React.MouseEvent) => {
  event.preventDefault();
  document.getElementById('console-main')?.focus();
};

export default ConsoleLayoutEx;

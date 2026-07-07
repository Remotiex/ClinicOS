import React from 'react';
import { Translate } from 'react-jhipster';

import MenuItem from 'app/shared/layout/menus/menu-item';

const EntitiesMenu = () => {
  return (
    <>
      {/* prettier-ignore */}
      <MenuItem icon="asterisk" to="/user-profile">
        <Translate contentKey="global.menu.entities.userProfile" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/clinic">
        <Translate contentKey="global.menu.entities.clinic" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/clinic-member">
        <Translate contentKey="global.menu.entities.clinicMember" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/patient-account">
        <Translate contentKey="global.menu.entities.patientAccount" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/patient-profile">
        <Translate contentKey="global.menu.entities.patientProfile" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/shift-template">
        <Translate contentKey="global.menu.entities.shiftTemplate" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/shift-instance">
        <Translate contentKey="global.menu.entities.shiftInstance" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/booking">
        <Translate contentKey="global.menu.entities.booking" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/booking-event">
        <Translate contentKey="global.menu.entities.bookingEvent" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/waitlist-entry">
        <Translate contentKey="global.menu.entities.waitlistEntry" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/substitution-offer">
        <Translate contentKey="global.menu.entities.substitutionOffer" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/service-item">
        <Translate contentKey="global.menu.entities.serviceItem" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/booking-line">
        <Translate contentKey="global.menu.entities.bookingLine" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/compensation-agreement">
        <Translate contentKey="global.menu.entities.compensationAgreement" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/ledger-account">
        <Translate contentKey="global.menu.entities.ledgerAccount" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/ledger-transaction">
        <Translate contentKey="global.menu.entities.ledgerTransaction" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/ledger-entry">
        <Translate contentKey="global.menu.entities.ledgerEntry" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/day-close">
        <Translate contentKey="global.menu.entities.dayClose" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/payment">
        <Translate contentKey="global.menu.entities.payment" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/receipt">
        <Translate contentKey="global.menu.entities.receipt" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/payment-complaint">
        <Translate contentKey="global.menu.entities.paymentComplaint" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/clinic-policy">
        <Translate contentKey="global.menu.entities.clinicPolicy" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/clinic-message">
        <Translate contentKey="global.menu.entities.clinicMessage" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/external-location">
        <Translate contentKey="global.menu.entities.externalLocation" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/operation">
        <Translate contentKey="global.menu.entities.operation" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/audit-log">
        <Translate contentKey="global.menu.entities.auditLog" />
      </MenuItem>
      {/* jhipster-needle-add-entity-to-menu - JHipster will add entities to the menu here */}
    </>
  );
};

export default EntitiesMenu;

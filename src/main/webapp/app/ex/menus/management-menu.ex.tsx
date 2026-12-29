import React from 'react';
import { Translate, translate } from 'react-jhipster';

import MenuItem from 'app/shared/layout/menus/menu-item';
import { NavDropdown } from 'app/shared/layout/menus/menu-components';

/** Custom ("Ex") navbar dropdown for the console pages under /ex. Shown to the whole ClinicOS team. */
export const ManagementMenu = ({ isAdmin }: { isAdmin: boolean }) => (
  <NavDropdown icon="th-list" name={translate('exConsole.menu.main')} id="management-menu" data-cy="managementMenu">
    <MenuItem icon="list" to="/ex/admin/clinics" data-cy="managementClinicsMenuItem">
      <Translate contentKey="exConsole.menu.clinics">Clinics</Translate>
    </MenuItem>
    {isAdmin && (
      <MenuItem icon="user-plus" to="/ex/admin/staff-accounts/new" data-cy="managementNewStaffMenuItem">
        <Translate contentKey="exConsole.menu.newStaff">New staff account</Translate>
      </MenuItem>
    )}
  </NavDropdown>
);

export default ManagementMenu;

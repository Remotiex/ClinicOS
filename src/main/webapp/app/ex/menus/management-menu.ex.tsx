import React from 'react';

import MenuItem from 'app/shared/layout/menus/menu-item';
import { NavDropdown } from 'app/shared/layout/menus/menu-components';

/**
 * Custom ("Ex") navbar dropdown for super-admin management pages that live under /ex.
 * Rendered from the header only for ROLE_ADMIN. Add future admin pages as more <MenuItem>s.
 */
export const ManagementMenu = () => (
  <NavDropdown icon="th-list" name="Management" id="management-menu" data-cy="managementMenu">
    <MenuItem icon="list" to="/ex/admin/clinics" data-cy="managementClinicsMenuItem">
      Clinics
    </MenuItem>
    {/* ex-needle-management-menu: add future Ex admin menu items here */}
  </NavDropdown>
);

export default ManagementMenu;

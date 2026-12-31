import { useLayoutEffect } from 'react';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { logout } from 'app/shared/reducers/authentication';

export const Logout = () => {
  const authentication = useAppSelector(state => state.authentication);
  const dispatch = useAppDispatch();

  useLayoutEffect(() => {
    dispatch(logout());
  }, [dispatch]);

  useLayoutEffect(() => {
    if (authentication.logoutUrl) {
      globalThis.location.href = authentication.logoutUrl;
    } else if (!authentication.isAuthenticated) {
      globalThis.location.href = '/';
    }
  }, [authentication]);

  return null;
};

export default Logout;

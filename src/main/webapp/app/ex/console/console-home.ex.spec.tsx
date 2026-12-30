import { beforeEach, describe, expect, it, vi } from 'vitest';
import React from 'react';
import { MemoryRouter, Route, Routes } from 'react-router';

import { configureStore } from '@reduxjs/toolkit';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import axios from 'axios';
import { Provider } from 'react-redux';

import sharedReducers from 'app/shared/reducers';
import { initialState } from 'app/shared/reducers/authentication';

import ConsoleHomeEx from './console-home.ex';
import StaffAccountCreateEx from './staff-account-create.ex';

const show = (authorities: string[] | null, entry: any = '/') => {
  const store = configureStore({
    reducer: sharedReducers,
    middleware: getDefault => getDefault({ serializableCheck: false }),
    preloadedState: {
      authentication: {
        ...initialState,
        sessionHasBeenFetched: true,
        isAuthenticated: authorities !== null,
        account: authorities ? { login: 'someone', authorities } : {},
      },
    } as any,
  });
  return render(
    <Provider store={store}>
      <MemoryRouter initialEntries={[entry]}>
        <Routes>
          <Route index element={<ConsoleHomeEx />} />
          <Route path="login" element={<ConsoleHomeEx />} />
          <Route path="ex/admin/clinics" element={<div>clinics list</div>} />
          <Route path="ex/admin/dashboard" element={<div>the figures</div>} />
          <Route path="ex/admin/attention" element={<div>problems</div>} />
          <Route path="ex/admin/clinics/7" element={<div>clinic seven</div>} />
          <Route path="new" element={<StaffAccountCreateEx />} />
        </Routes>
      </MemoryRouter>
    </Provider>,
  );
};

const type = (container: HTMLElement, id: string, value: string) =>
  fireEvent.change(container.querySelector(`#${id}`)!, { target: { value } });

describe('ConsoleHomeEx', () => {
  beforeEach(() => vi.restoreAllMocks());

  it('shows the sign-in form, with no way to register', () => {
    const { container } = show(null);
    expect(container.querySelector('[data-cy="signInForm"]')).not.toBeNull();
    expect(container.innerHTML).not.toMatch(/register|jhipster/i);
  });

  it('sends the login and password', async () => {
    const post = vi.spyOn(axios, 'post').mockRejectedValue(new Error('refused'));
    vi.spyOn(axios, 'get').mockRejectedValue(new Error('refused'));
    const { container } = show(null);
    type(container, 'username', ' someone ');
    type(container, 'password', 'secret');
    fireEvent.submit(container.querySelector('form')!);
    expect(post).toHaveBeenCalledWith('api/authenticate', { username: 'someone', password: 'secret', rememberMe: false });
    await waitFor(() => expect(container.querySelector('[data-cy="loginError"]')).not.toBeNull());
    expect((container.querySelector('#username') as HTMLInputElement).value).toBe(' someone ');
  });

  it.each([
    ['ROLE_ADMIN', 'clinics list'],
    ['ROLE_MANAGEMENT', 'the figures'],
    ['ROLE_OPS', 'problems'],
  ])('takes %s to its start page', (role, page) => {
    show([role]);
    expect(screen.queryByText(page)).not.toBeNull();
  });

  it('returns staff to the page they asked for', () => {
    show(['ROLE_OPS'], { pathname: '/login', state: { from: { pathname: '/ex/admin/clinics/7' } } });
    expect(screen.queryByText('clinic seven')).not.toBeNull();
  });

  it.each(['ROLE_USER', 'ROLE_OPS_PENDING'])('signs %s out through the sign-out page', role => {
    const { container } = show([role]);
    expect(container.querySelector('[data-cy="signOut"]')!.getAttribute('href')).toBe('/logout');
  });

  it('points a clinic account to the app', () => {
    const { container } = show(['ROLE_USER']);
    expect(container.querySelector('[data-cy="clinicAccount"]')).not.toBeNull();
  });

  it('asks a new staff account for a password, and checks it before sending', async () => {
    const post = vi.spyOn(axios, 'post').mockResolvedValue({ headers: {} });
    vi.spyOn(axios, 'get').mockRejectedValue(new Error('refused'));
    const { container } = show(['ROLE_OPS_PENDING']);
    const form = container.querySelector('[data-cy="firstPasswordForm"]')!;

    type(container, 'newPassword', 'short');
    type(container, 'repeatedPassword', 'short');
    fireEvent.submit(form);
    type(container, 'newPassword', 'long-enough-password');
    fireEvent.submit(form);
    expect(post).not.toHaveBeenCalled();

    type(container, 'repeatedPassword', 'long-enough-password');
    fireEvent.submit(form);
    await waitFor(() => expect(post).toHaveBeenCalledTimes(2));
    expect(post.mock.calls[0]).toEqual(['api/ex/staff-account/password', { newPassword: 'long-enough-password' }]);
    expect(post.mock.calls[1][0]).toBe('api/authenticate');
  });
});

describe('StaffAccountCreateEx', () => {
  it('shows the temporary password once', async () => {
    vi.spyOn(axios, 'post').mockResolvedValue({ data: { login: 'new.one', temporaryPassword: 'Temp123' } });
    const { container } = show(['ROLE_ADMIN'], '/new');
    type(container, 'staff-name', 'New One');
    type(container, 'staff-login', 'new.one');
    fireEvent.submit(container.querySelector('form')!);
    await waitFor(() => expect(container.querySelector('[data-cy="temporaryPassword"]')?.textContent).toContain('Temp123'));
    fireEvent.click(container.querySelector('button')!);
    expect(container.innerHTML).not.toContain('Temp123');
  });
});

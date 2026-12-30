import React, { useState } from 'react';
import { Alert, Button } from 'react-bootstrap';
import { Translate, translate } from 'react-jhipster';
import { Link } from 'react-router';

import axios from 'axios';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { login } from 'app/shared/reducers/authentication';

import { serverErrorEx } from './server-error.ex';

const MIN_LENGTH = 12;

/** First sign-in: the temporary password must be replaced before the account's role starts. */
export const FirstPasswordEx = () => {
  const dispatch = useAppDispatch();
  const account = useAppSelector(state => state.authentication.account);
  const [password, setPassword] = useState('');
  const [repeated, setRepeated] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  // Kept in this component, not in the store: the store logs its actions in development.
  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    if (password.length < MIN_LENGTH) {
      setError(translate('exConsole.firstPassword.tooShort', { min: MIN_LENGTH }));
      return;
    }
    if (password !== repeated) {
      setError(translate('exConsole.firstPassword.different'));
      return;
    }
    setError('');
    setSaving(true);
    try {
      await axios.post('api/ex/staff-account/password', { newPassword: password });
    } catch (e) {
      setError(serverErrorEx(e, ['error.samepassword']));
      setSaving(false);
      return;
    }
    // The current token still says "pending". A new one carries the real role.
    dispatch(login(account.login, password));
  };

  return (
    <form onSubmit={submit} data-cy="firstPasswordForm">
      <h1>
        <Translate contentKey="exConsole.firstPassword.title">Choose your password</Translate>
      </h1>
      <p>
        <Translate contentKey="exConsole.firstPassword.intro" interpolate={{ min: MIN_LENGTH }}>
          It replaces the temporary one.
        </Translate>
      </p>
      {error && <Alert variant="danger">{error}</Alert>}
      <input type="hidden" name="username" autoComplete="username" value={account.login} />
      <div className="entry-ex-field">
        <label htmlFor="newPassword">
          <Translate contentKey="exConsole.field.newPassword">New password</Translate>
        </label>
        <input
          id="newPassword"
          type="password"
          className="form-control"
          autoComplete="new-password"
          maxLength={72}
          required
          value={password}
          onChange={event => setPassword(event.target.value)}
        />
      </div>
      <div className="entry-ex-field">
        <label htmlFor="repeatedPassword">
          <Translate contentKey="exConsole.field.repeatPassword">Repeat the new password</Translate>
        </label>
        <input
          id="repeatedPassword"
          type="password"
          className="form-control"
          autoComplete="new-password"
          maxLength={72}
          required
          value={repeated}
          onChange={event => setRepeated(event.target.value)}
        />
      </div>
      <Button type="submit" className="entry-ex-submit" disabled={saving}>
        <Translate contentKey="exConsole.firstPassword.submit">Save and continue</Translate>
      </Button>
      <Button as={Link as any} to="/logout" variant="link" className="entry-ex-secondary" data-cy="signOut">
        <Translate contentKey="exConsole.signOut">Sign out</Translate>
      </Button>
    </form>
  );
};

export default FirstPasswordEx;

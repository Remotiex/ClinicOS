import React, { useState } from 'react';
import { Alert, Button } from 'react-bootstrap';
import { Translate } from 'react-jhipster';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { login as signIn } from 'app/shared/reducers/authentication';

export const SignInEx = () => {
  const dispatch = useAppDispatch();
  const failed = useAppSelector(state => state.authentication.loginError);
  const loading = useAppSelector(state => state.authentication.loading);
  const [login, setLogin] = useState('');
  const [password, setPassword] = useState('');
  const [remember, setRemember] = useState(false);

  const submit = (event: React.FormEvent) => {
    event.preventDefault();
    dispatch(signIn(login.trim(), password, remember));
  };

  return (
    <form onSubmit={submit} data-cy="signInForm">
      <h1>
        <Translate contentKey="exConsole.signIn.title">Sign in</Translate>
      </h1>
      {failed && !loading && (
        <Alert variant="danger" data-cy="loginError">
          <Translate contentKey="exConsole.signIn.failed">Couldn&apos;t sign in.</Translate>
        </Alert>
      )}
      <div className="entry-ex-field">
        <label htmlFor="username">
          <Translate contentKey="exConsole.field.login">Login</Translate>
        </label>
        <input
          id="username"
          className="form-control"
          dir="auto"
          autoComplete="username"
          autoCapitalize="none"
          spellCheck={false}
          required
          value={login}
          onChange={event => setLogin(event.target.value)}
        />
      </div>
      <div className="entry-ex-field">
        <label htmlFor="password">
          <Translate contentKey="exConsole.field.password">Password</Translate>
        </label>
        <input
          id="password"
          type="password"
          className="form-control"
          autoComplete="current-password"
          required
          value={password}
          onChange={event => setPassword(event.target.value)}
        />
      </div>
      <label className="entry-ex-check">
        <input type="checkbox" checked={remember} onChange={event => setRemember(event.target.checked)} />
        <Translate contentKey="exConsole.signIn.remember">Keep me signed in</Translate>
      </label>
      <Button type="submit" className="entry-ex-submit" disabled={loading}>
        <Translate contentKey="exConsole.signIn.submit">Sign in</Translate>
      </Button>
      <p className="entry-ex-note">
        <Translate contentKey="exConsole.signIn.help">Forgot your password? Ask an admin.</Translate>
      </p>
    </form>
  );
};

export default SignInEx;

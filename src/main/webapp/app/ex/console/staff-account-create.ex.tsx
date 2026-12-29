import React, { useState } from 'react';
import { Alert, Button } from 'react-bootstrap';
import { Translate, translate } from 'react-jhipster';
import { Link } from 'react-router';

import axios from 'axios';

import { PageHeaderEx } from 'app/ex/ui/page-header.ex';

import { serverErrorEx } from './server-error.ex';
import { STAFF_ROLES, StaffRole } from './staff-roles.ex';

interface ICreatedAccount {
  login: string;
  temporaryPassword: string;
}

/** Admins only. The temporary password is shown once, here, and passed on by hand. Route: /ex/admin/staff-accounts/new */
export const StaffAccountCreateEx = () => {
  const [login, setLogin] = useState('');
  const [name, setName] = useState('');
  const [role, setRole] = useState<StaffRole>('OPS');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);
  const [created, setCreated] = useState<ICreatedAccount | null>(null);

  // Kept in this component, not in the store: the store logs its actions in development.
  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    setError('');
    setSaving(true);
    try {
      const { data } = await axios.post<ICreatedAccount>('api/admin/ex/staff-accounts', { login, name, role });
      setCreated(data);
    } catch (e) {
      setError(serverErrorEx(e, ['error.userexists']));
    }
    setSaving(false);
  };

  const startOver = () => {
    setCreated(null);
    setLogin('');
    setName('');
  };

  if (created) {
    return (
      <div className="staff-account-ex" data-cy="staffAccountCreated">
        <PageHeaderEx title={<Translate contentKey="exConsole.staffAccount.created">Account created</Translate>} />
        <Alert variant="warning">
          <Translate contentKey="exConsole.staffAccount.once">Copy the password now. It is not shown again.</Translate>
        </Alert>
        <dl>
          <dt>
            <Translate contentKey="exConsole.field.login">Login</Translate>
          </dt>
          <dd>
            <code dir="ltr">{created.login}</code>
          </dd>
          <dt>
            <Translate contentKey="exConsole.staffAccount.temporaryPassword">Temporary password</Translate>
          </dt>
          <dd>
            <code dir="ltr" data-cy="temporaryPassword">
              {created.temporaryPassword}
            </code>
          </dd>
        </dl>
        <Button onClick={startOver}>
          <Translate contentKey="exConsole.staffAccount.another">Create another</Translate>
        </Button>{' '}
        <Button as={Link as any} to="/admin/user-management" variant="outline-secondary">
          <Translate contentKey="exConsole.staffAccount.allUsers">All users</Translate>
        </Button>
      </div>
    );
  }

  return (
    <form className="staff-account-ex" onSubmit={submit}>
      <PageHeaderEx
        title={<Translate contentKey="exConsole.staffAccount.title">New staff account</Translate>}
        subtitle={<Translate contentKey="exConsole.staffAccount.intro">You get a temporary password to pass on.</Translate>}
      />
      {error && <Alert variant="danger">{error}</Alert>}
      <div className="entry-ex-field">
        <label htmlFor="staff-name">
          <Translate contentKey="exConsole.field.name">Name</Translate>
        </label>
        <input
          id="staff-name"
          className="form-control"
          dir="auto"
          maxLength={50}
          required
          autoComplete="off"
          value={name}
          onChange={e => setName(e.target.value)}
        />
      </div>
      <div className="entry-ex-field">
        <label htmlFor="staff-login">
          <Translate contentKey="exConsole.field.login">Login</Translate>
        </label>
        <input
          id="staff-login"
          className="form-control"
          dir="ltr"
          minLength={3}
          maxLength={50}
          pattern="[a-zA-Z][a-zA-Z0-9._\-]*"
          title={translate('exConsole.staffAccount.loginHint')}
          aria-describedby="staff-login-hint"
          required
          autoComplete="off"
          autoCapitalize="none"
          spellCheck={false}
          value={login}
          onChange={e => setLogin(e.target.value)}
        />
        <small id="staff-login-hint">
          <Translate contentKey="exConsole.staffAccount.loginHint">Starts with an English letter.</Translate>
        </small>
      </div>
      <fieldset className="entry-ex-field">
        <legend>
          <Translate contentKey="exConsole.field.role">Role</Translate>
        </legend>
        {STAFF_ROLES.map(option => (
          <label key={option} className="entry-ex-check">
            <input type="radio" name="role" value={option} checked={role === option} onChange={() => setRole(option)} />
            <span>
              <Translate contentKey={`exConsole.role.${option}`}>{option}</Translate>
            </span>
          </label>
        ))}
      </fieldset>
      <Button type="submit" disabled={saving}>
        <Translate contentKey="exConsole.staffAccount.submit">Create account</Translate>
      </Button>
    </form>
  );
};

export default StaffAccountCreateEx;

import React from 'react';
import { Button } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link } from 'react-router';

/** Someone from a clinic signed in here by mistake. Their work is in the Clinic OS app. */
export const ClinicAccountEx = () => (
  <div data-cy="clinicAccount">
    <h1>
      <Translate contentKey="exConsole.clinicAccount.title">This site is for the Clinic OS team</Translate>
    </h1>
    <p>
      <Translate contentKey="exConsole.clinicAccount.body">Your clinic is in the Clinic OS app.</Translate>
    </p>
    <Button as={Link as any} to="/logout" className="entry-ex-submit" data-cy="signOut">
      <Translate contentKey="exConsole.signOut">Sign out</Translate>
    </Button>
  </div>
);

export default ClinicAccountEx;

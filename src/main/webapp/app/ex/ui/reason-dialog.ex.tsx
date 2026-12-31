import React, { useState } from 'react';
import { Alert, Button, Modal } from 'react-bootstrap';
import { Translate } from 'react-jhipster';

import { serverErrorEx } from 'app/ex/console/server-error.ex';

interface IProps {
  title: string;
  /** What will happen, in plain words. */
  body: string;
  /** Says what the button does, never "OK". */
  confirm: string;
  destructive?: boolean;
  /** Server refusals that have a text of their own. */
  knownErrors: string[];
  /** More fields, above the reason. */
  children?: React.ReactNode;
  /** Off for a step that explains itself. The reason is then empty. */
  askReason?: boolean;
  onConfirm: (reason: string) => Promise<void>;
  onClose: () => void;
}

/** The gate in front of every support action. The reason goes to the clinic's audit log. */
export const ReasonDialogEx = ({
  title,
  body,
  confirm,
  destructive,
  knownErrors,
  children,
  askReason = true,
  onConfirm,
  onClose,
}: IProps) => {
  const [reason, setReason] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    if (askReason && !reason.trim()) {
      return;
    }
    setError('');
    setSaving(true);
    try {
      await onConfirm(reason.trim());
    } catch (e) {
      setError(serverErrorEx(e, knownErrors));
      setSaving(false);
    }
  };

  return (
    <Modal show centered onHide={saving ? undefined : onClose} contentClassName="dialog-ex" aria-labelledby="reason-dialog-title">
      <form onSubmit={submit} data-cy="reasonDialog">
        <h2 id="reason-dialog-title">{title}</h2>
        <p>{body}</p>
        {error && <Alert variant="danger">{error}</Alert>}
        {children}
        {askReason && (
          <>
            <label htmlFor="support-reason">
              <Translate contentKey="exConsole.staff.reason">Reason</Translate>
            </label>
            <input
              id="support-reason"
              className="form-control"
              dir="auto"
              maxLength={200}
              required
              autoFocus={!children}
              autoComplete="off"
              aria-describedby="support-reason-hint"
              value={reason}
              onChange={event => setReason(event.target.value)}
            />
            <small id="support-reason-hint">
              <Translate contentKey="exConsole.staff.reasonHint">Saved in the audit log.</Translate>
            </small>
          </>
        )}
        <div className="dialog-ex-actions">
          <Button variant="outline-primary" onClick={onClose} disabled={saving}>
            <Translate contentKey="exConsole.common.cancel">Cancel</Translate>
          </Button>
          <Button type="submit" variant={destructive ? 'danger' : 'primary'} disabled={saving}>
            {confirm}
          </Button>
        </div>
      </form>
    </Modal>
  );
};

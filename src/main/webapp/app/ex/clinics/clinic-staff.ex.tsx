import React, { useState } from 'react';
import { Badge, Button, Modal } from 'react-bootstrap';
import { Translate, translate } from 'react-jhipster';

import axios from 'axios';

import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { ReasonDialogEx } from 'app/ex/ui/reason-dialog.ex';
import { useFormatEx } from 'app/ex/ui/use-format.ex';

import { IStaffEx } from './clinic.model.ex';

interface IProps {
  clinicId: string;
  staff: IStaffEx[];
  /** Whether to offer the support actions. The server checks the role again. */
  support: boolean;
  onChange: () => void;
}

type Action = 'reset' | 'deactivate' | 'activate';

export const ClinicStaffEx = ({ clinicId, staff, support, onChange }: IProps) => {
  const { label } = useFormatEx();
  const [asking, setAsking] = useState<{ action: Action; member: IStaffEx } | null>(null);
  // Kept in this component, not in the store: the store logs its actions in development.
  const [reset, setReset] = useState<{ phone: string; temporaryPassword: string } | null>(null);
  const t = (key: string, values?: Record<string, unknown>) => translate(`exConsole.staff.${key}`, values);

  const confirm = async (reason: string) => {
    if (!asking) {
      return;
    }
    const url = `api/admin/ex/clinics/${encodeURIComponent(clinicId)}/staff/${asking.member.memberId}`;
    if (asking.action === 'reset') {
      const { data } = await axios.post(`${url}/password-reset`, { reason });
      setReset(data);
    } else {
      await axios.put(`${url}/status`, { status: asking.action === 'activate' ? 'ACTIVE' : 'DEACTIVATED', reason });
      onChange();
    }
    setAsking(null);
  };

  const actions = (member: IStaffEx) => {
    const active = member.status === 'ACTIVE';
    return (
      <div className="row-actions-ex">
        <Button variant="outline-primary" onClick={() => setAsking({ action: 'reset', member })}>
          {t('reset')}
        </Button>
        {member.role !== 'OWNER' && (
          <Button
            variant={active ? 'outline-danger' : 'outline-primary'}
            onClick={() => setAsking({ action: active ? 'deactivate' : 'activate', member })}
          >
            {t(active ? 'deactivate' : 'activate')}
          </Button>
        )}
      </div>
    );
  };

  return (
    <>
      <DataTableEx
        caption={label('clinic.tab', 'staff')}
        empty=""
        rows={staff}
        rowKey={member => member.memberId}
        columns={[
          { key: 'name', header: t('name'), render: member => <span dir="auto">{member.fullName ?? '—'}</span> },
          { key: 'role', header: t('role'), render: member => label('value.role', member.role) },
          { key: 'phone', header: t('phone'), render: member => <bdi dir="ltr">{member.phone ?? '—'}</bdi> },
          {
            key: 'status',
            header: t('status'),
            render: member => (
              <Badge className={member.status === 'ACTIVE' ? 'badge-ex-good' : 'badge-ex-off'}>
                {label('value.status', member.status)}
              </Badge>
            ),
          },
          ...(support ? [{ key: 'actions', header: t('actions'), render: actions }] : []),
        ]}
      />

      {asking && (
        <ReasonDialogEx
          title={t(`${asking.action}Title`, { name: asking.member.fullName ?? asking.member.phone })}
          body={t(`${asking.action}Body`)}
          confirm={t(asking.action)}
          destructive={asking.action === 'deactivate'}
          knownErrors={['error.teamaccount', 'error.noaccount', 'error.cannotchangeowner']}
          onConfirm={confirm}
          onClose={() => setAsking(null)}
        />
      )}

      {/* Closes only with its button: a click beside it would lose the password. */}
      <Modal show={!!reset} centered backdrop="static" keyboard={false} contentClassName="dialog-ex" aria-labelledby="new-password-title">
        <h2 id="new-password-title">
          <Translate contentKey="exConsole.staff.newPassword">New temporary password</Translate>
        </h2>
        <p>
          <Translate contentKey="exConsole.staff.passOn">Pass it on. It is not shown again.</Translate>
        </p>
        <p>
          <bdi dir="ltr">{reset?.phone}</bdi>
        </p>
        <p>
          <code dir="ltr" data-cy="temporaryPassword">
            {reset?.temporaryPassword}
          </code>
        </p>
        <div className="dialog-ex-actions">
          <Button onClick={() => setReset(null)}>
            <Translate contentKey="exConsole.common.done">Done</Translate>
          </Button>
        </div>
      </Modal>
    </>
  );
};

export default ClinicStaffEx;

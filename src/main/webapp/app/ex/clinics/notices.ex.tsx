import React, { useState } from 'react';
import { Badge, Button } from 'react-bootstrap';
import { Translate, translate } from 'react-jhipster';

import axios from 'axios';

import { DataTableEx } from 'app/ex/ui/data-table.ex';
import { LoadingEx } from 'app/ex/ui/loading.ex';
import { PageHeaderEx } from 'app/ex/ui/page-header.ex';
import { ReasonDialogEx } from 'app/ex/ui/reason-dialog.ex';
import { useFetchEx } from 'app/ex/ui/use-fetch.ex';
import { useFormatEx } from 'app/ex/ui/use-format.ex';

import { INoticeEx } from './clinic.model.ex';

const ADDRESS = 'api/admin/ex/notices';
const KINDS = ['INFO', 'TERMS'] as const;
const AUDIENCES = ['OWNERS', 'EVERYONE'] as const;
const TEXTS = [
  { title: 'titleAr', body: 'bodyAr', dir: 'rtl' },
  { title: 'titleEn', body: 'bodyEn', dir: 'ltr' },
] as const;
const EMPTY = { kind: 'INFO', audience: 'OWNERS', titleAr: '', titleEn: '', bodyAr: '', bodyEn: '', lastDay: '' };

/** What clinics read in the app from the Clinic OS team. Route: /ex/admin/notices */
export const NoticesEx = () => {
  const { label, number, day, date } = useFormatEx();
  const { data, reload, ...state } = useFetchEx<INoticeEx[]>(ADDRESS);
  const [draft, setDraft] = useState<typeof EMPTY | null>(null);
  const [publishing, setPublishing] = useState(false);
  const [withdrawing, setWithdrawing] = useState<INoticeEx | null>(null);

  const change = (field: keyof typeof EMPTY) => (event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) =>
    setDraft(old => ({ ...(old ?? EMPTY), [field]: event.target.value }));

  const publish = async () => {
    await axios.post(ADDRESS, { ...draft, lastDay: draft?.lastDay || null });
    setPublishing(false);
    setDraft(null);
    reload();
  };

  const withdraw = async () => {
    await axios.post(`${ADDRESS}/${withdrawing?.id}/withdraw`);
    setWithdrawing(null);
    reload();
  };

  const choice = (field: 'kind' | 'audience', options: readonly string[]) => (
    <fieldset className="entry-ex-field">
      <legend>{label('notices', field)}</legend>
      {options.map(option => (
        <label key={option} className="entry-ex-check">
          <input type="radio" name={field} value={option} checked={draft?.[field] === option} onChange={change(field)} />
          <span>{label('notices', option)}</span>
        </label>
      ))}
    </fieldset>
  );

  return (
    <>
      <PageHeaderEx
        title={<Translate contentKey="exConsole.notices.title">Notices</Translate>}
        subtitle={<Translate contentKey="exConsole.notices.subtitle">Shown to clinics in the Clinic OS app.</Translate>}
        actions={
          draft ? null : (
            <Button onClick={() => setDraft(EMPTY)}>
              <Translate contentKey="exConsole.notices.new">New notice</Translate>
            </Button>
          )
        }
      />

      {draft && (
        <form
          className="section-ex notice-form-ex"
          data-cy="noticeForm"
          onSubmit={event => {
            event.preventDefault();
            setPublishing(true);
          }}
        >
          {choice('audience', AUDIENCES)}
          {choice('kind', KINDS)}
          {TEXTS.map(({ title, body, dir }) => (
            <React.Fragment key={title}>
              <div className="entry-ex-field">
                <label htmlFor={title}>{label('notices', title)}</label>
                <input
                  id={title}
                  className="form-control"
                  dir={dir}
                  maxLength={120}
                  required
                  pattern=".*\S.*"
                  autoComplete="off"
                  value={draft[title]}
                  onChange={change(title)}
                />
              </div>
              <div className="entry-ex-field">
                <label htmlFor={body}>{label('notices', body)}</label>
                <textarea
                  id={body}
                  className="form-control"
                  dir={dir}
                  rows={4}
                  maxLength={1500}
                  required
                  value={draft[body]}
                  onChange={change(body)}
                />
              </div>
            </React.Fragment>
          ))}
          <div className="entry-ex-field">
            <label htmlFor="lastDay">{label('notices', 'lastDay')}</label>
            <input
              id="lastDay"
              type="date"
              className="form-control"
              aria-describedby="lastDay-hint"
              value={draft.lastDay}
              onChange={change('lastDay')}
            />
            <small id="lastDay-hint">
              <Translate contentKey="exConsole.notices.lastDayHint">Leave empty to show it until you withdraw it.</Translate>
            </small>
          </div>
          <div className="row-actions-ex">
            <Button type="submit">
              <Translate contentKey="exConsole.notices.publish">Publish</Translate>
            </Button>
            <Button variant="outline-primary" onClick={() => setDraft(null)}>
              <Translate contentKey="exConsole.common.cancel">Cancel</Translate>
            </Button>
          </div>
        </form>
      )}

      <LoadingEx {...state} reload={reload} hasData={!!data}>
        <DataTableEx
          caption={translate('exConsole.notices.title')}
          empty={translate('exConsole.notices.empty')}
          rows={data ?? []}
          rowKey={row => row.id}
          columns={[
            {
              key: 'notice',
              header: translate('exConsole.notices.notice'),
              render: row => (
                <details>
                  <summary>
                    <bdi>{translate('exConsole.notices.language') === 'ar' ? row.titleAr : row.titleEn}</bdi>
                  </summary>
                  <div dir="rtl" lang="ar" className="notice-ex-text">
                    <strong>{row.titleAr}</strong>
                    <p>{row.bodyAr}</p>
                  </div>
                  <div dir="ltr" lang="en" className="notice-ex-text">
                    <strong>{row.titleEn}</strong>
                    <p>{row.bodyEn}</p>
                  </div>
                </details>
              ),
            },
            { key: 'kind', header: label('notices', 'kind'), render: row => label('notices', row.kind) },
            { key: 'audience', header: label('notices', 'audience'), render: row => label('notices', row.audience) },
            {
              key: 'published',
              header: translate('exConsole.notices.published'),
              render: row => (
                <>
                  {date(row.publishedAt)}
                  <br />
                  <bdi>{row.publishedBy}</bdi>
                </>
              ),
            },
            {
              key: 'state',
              header: translate('exConsole.notices.state'),
              render: row => (
                <>
                  <Badge className={row.state === 'SHOWN' ? 'badge-ex-good' : 'badge-ex-off'}>{label('notices', row.state)}</Badge>
                  {row.state === 'SHOWN' && row.lastDay && (
                    <div>
                      <Translate contentKey="exConsole.notices.until" interpolate={{ day: day(row.lastDay) }}>
                        Until
                      </Translate>
                    </div>
                  )}
                </>
              ),
            },
            { key: 'readers', header: translate('exConsole.notices.readers'), numeric: true, render: row => number(row.readers) },
            {
              key: 'actions',
              header: translate('exConsole.notices.actions'),
              render: row =>
                row.state === 'SHOWN' ? (
                  <Button variant="outline-primary" onClick={() => setWithdrawing(row)}>
                    <Translate contentKey="exConsole.notices.withdraw">Withdraw</Translate>
                  </Button>
                ) : (
                  '—'
                ),
            },
          ]}
        />
      </LoadingEx>

      {publishing && draft && (
        <ReasonDialogEx
          title={translate('exConsole.notices.publishTitle')}
          body={translate(`exConsole.notices.publishBody_${draft.audience}`)}
          confirm={translate('exConsole.notices.publish')}
          askReason={false}
          knownErrors={['error.noticelastday']}
          onConfirm={publish}
          onClose={() => setPublishing(false)}
        />
      )}
      {withdrawing && (
        <ReasonDialogEx
          title={translate('exConsole.notices.withdrawTitle')}
          body={translate('exConsole.notices.withdrawBody')}
          confirm={translate('exConsole.notices.withdraw')}
          askReason={false}
          knownErrors={[]}
          onConfirm={withdraw}
          onClose={() => setWithdrawing(null)}
        />
      )}
    </>
  );
};

export default NoticesEx;

import React from 'react';
import { Button } from 'react-bootstrap';
import { Translate } from 'react-jhipster';

import { useFormatEx } from './use-format.ex';

/** The page size of the server, see AdminClinicResourceEx. */
const PAGE_SIZE = 20;

interface IProps {
  /** Counted from 0. */
  page: number;
  total: number;
  onChange: (page: number) => void;
}

export const PagerEx = ({ page, total, onChange }: IProps) => {
  const { number } = useFormatEx();
  const pages = Math.max(1, Math.ceil(total / PAGE_SIZE));
  return (
    <div className="pager-ex">
      <span>
        <Translate contentKey="exConsole.common.total" interpolate={{ total: number(total) }}>
          Total
        </Translate>
      </span>
      {(pages > 1 || page > 0) && (
        <>
          <Button variant="outline-primary" disabled={page === 0} onClick={() => onChange(page - 1)}>
            <Translate contentKey="exConsole.common.previous">Previous</Translate>
          </Button>
          <span>
            <Translate contentKey="exConsole.common.page" interpolate={{ page: number(page + 1), pages: number(pages) }}>
              Page
            </Translate>
          </span>
          <Button variant="outline-primary" disabled={page + 1 >= pages} onClick={() => onChange(page + 1)}>
            <Translate contentKey="exConsole.common.next">Next</Translate>
          </Button>
        </>
      )}
    </div>
  );
};

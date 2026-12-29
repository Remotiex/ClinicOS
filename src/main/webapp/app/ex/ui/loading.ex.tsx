import React from 'react';
import { Alert, Button, Spinner } from 'react-bootstrap';
import { Translate } from 'react-jhipster';

interface IProps {
  loading: boolean;
  error: string;
  reload: () => void;
  /** Dims the page's old data while the new data loads. */
  hasData: boolean;
  children: React.ReactNode;
}

/** The loading and error states around anything from useFetchEx. */
export const LoadingEx = ({ loading, error, reload, hasData, children }: IProps) => {
  if (loading && !hasData) {
    return (
      <div className="loading-ex" role="status">
        <Spinner size="sm" aria-hidden /> <Translate contentKey="exConsole.common.loading">Loading</Translate>
      </div>
    );
  }
  if (error && !loading) {
    return (
      <Alert variant="danger" className="loading-ex-error">
        <span>{error}</span>
        <Button variant="outline-danger" onClick={reload}>
          <Translate contentKey="exConsole.common.retry">Try again</Translate>
        </Button>
      </Alert>
    );
  }
  return (
    <div aria-busy={loading} className={loading ? 'loading-ex-stale' : undefined}>
      {children}
    </div>
  );
};

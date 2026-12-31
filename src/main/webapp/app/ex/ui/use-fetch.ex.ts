import { useEffect, useState } from 'react';

import axios from 'axios';

import { serverErrorEx } from 'app/ex/console/server-error.ex';

interface Loaded<T> {
  request: string;
  data?: T;
  total: number;
  error: string;
}

/** Loads one address and reloads when it changes. The previous data stays until the new data arrives. */
export const useFetchEx = <T>(url: string) => {
  const [attempt, setAttempt] = useState(0);
  const request = `${attempt} ${url}`;
  const [loaded, setLoaded] = useState<Loaded<T>>({ request: '', total: 0, error: '' });

  useEffect(() => {
    const controller = new AbortController();
    axios
      .get<T>(url, { signal: controller.signal })
      .then(({ data, headers }) => setLoaded({ request, data, total: Number(headers?.['x-total-count'] ?? 0), error: '' }))
      .catch(e => {
        if (!controller.signal.aborted) {
          setLoaded({ request, total: 0, error: serverErrorEx(e, []) });
        }
      });
    return () => controller.abort();
  }, [url, request]);

  return {
    data: loaded.data,
    total: loaded.total,
    error: loaded.error,
    loading: loaded.request !== request,
    reload: () => setAttempt(count => count + 1),
  };
};

import { translate } from 'react-jhipster';

import { isAxiosError } from 'axios';

/** The server's reason in the current language, or a general one when it gave none we can translate. */
export const serverErrorEx = (error: unknown, knownKeys: string[]): string => {
  const answer = isAxiosError(error) ? error.response?.data : undefined;
  const key = answer?.message;
  if (knownKeys.includes(key)) {
    // Some name a person or a feature.
    return translate(key, { name: answer?.params });
  }
  if (isAxiosError(error) && error.response?.status === 404) {
    return translate('exConsole.error.notFound');
  }
  return translate(isAxiosError(error) && !error.response ? 'exConsole.error.offline' : 'exConsole.error.general');
};

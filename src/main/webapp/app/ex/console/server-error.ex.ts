import { translate } from 'react-jhipster';

import { isAxiosError } from 'axios';

/** The server's reason in the current language, or a general one when it gave none we can translate. */
export const serverErrorEx = (error: unknown, knownKeys: string[]): string => {
  const key = isAxiosError(error) ? error.response?.data?.message : undefined;
  if (knownKeys.includes(key)) {
    return translate(key);
  }
  if (isAxiosError(error) && error.response?.status === 404) {
    return translate('exConsole.error.notFound');
  }
  return translate(isAxiosError(error) && !error.response ? 'exConsole.error.offline' : 'exConsole.error.general');
};

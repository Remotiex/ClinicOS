import { translate } from 'react-jhipster';

import { useAppSelector } from 'app/config/store';

const CLINIC_TIME_ZONE = 'Africa/Cairo';

/** Numbers, dates and labels in the current language. Using it also redraws the component when the language changes. */
export const useFormatEx = () => {
  const arabic = useAppSelector(state => state.locale.currentLocale) !== 'en';
  const locale = arabic ? 'ar-EG' : 'en-GB';

  const number = (value: number) => new Intl.NumberFormat(locale, { maximumFractionDigits: 2 }).format(value);

  return {
    arabic,
    number,
    /** 0.125 as 12.5%. */
    percent: (value: number) => new Intl.NumberFormat(locale, { style: 'percent', maximumFractionDigits: 1 }).format(value),
    money: (value: number) => translate('exConsole.common.currency', { amount: number(value) }),
    /** A server day such as 2026-12-29. */
    day: (value: string) =>
      new Intl.DateTimeFormat(locale, { dateStyle: 'medium', timeZone: 'UTC' }).format(new Date(`${value}T00:00:00Z`)),
    /** A server day without its year. */
    shortDay: (value: string) =>
      new Intl.DateTimeFormat(locale, { day: 'numeric', month: 'short', timeZone: 'UTC' }).format(new Date(`${value}T00:00:00Z`)),
    /** A moment, shown as the day it was in Egypt. */
    date: (value: string) => new Intl.DateTimeFormat(locale, { dateStyle: 'medium', timeZone: CLINIC_TIME_ZONE }).format(new Date(value)),
    dateTime: (value: string) =>
      new Intl.DateTimeFormat(locale, { dateStyle: 'medium', timeStyle: 'short', timeZone: CLINIC_TIME_ZONE }).format(new Date(value)),
    /** 0 is Sunday, as on the server. 4 January 1970 was one. */
    weekday: (value: number) =>
      new Intl.DateTimeFormat(locale, { weekday: 'long', timeZone: 'UTC' }).format(new Date(Date.UTC(1970, 0, 4 + value))),
    /** The text for a server value, or the value itself when we have none yet. */
    label(group: string, value?: string | null) {
      if (!value) {
        return '—';
      }
      const text = translate(`exConsole.${group}.${value}`);
      return typeof text === 'string' && !text.startsWith('translation-not-found') ? text : value;
    },
  };
};

import { translate } from 'react-jhipster';

import { useAppSelector } from 'app/config/store';

const CLINIC_TIME_ZONE = 'Africa/Cairo';
const DAY: Intl.DateTimeFormatOptions = { day: 'numeric', month: 'short', year: 'numeric' };
const TIME: Intl.DateTimeFormatOptions = { hour: 'numeric', minute: '2-digit', hourCycle: 'h12' };

/** Numbers, dates and labels in the current language. Using it also redraws the component when the language changes. */
export const useFormatEx = () => {
  const arabic = useAppSelector(state => state.locale.currentLocale) !== 'en';
  const locale = arabic ? 'ar-EG' : 'en-GB';

  const number = (value: number) => new Intl.NumberFormat(locale, { maximumFractionDigits: 2 }).format(value);
  /** With no-break spaces, so a narrow column can't split a date over two lines. */
  const format = (value: Date, options: Intl.DateTimeFormatOptions, timeZone = CLINIC_TIME_ZONE) =>
    new Intl.DateTimeFormat(locale, { ...options, timeZone }).format(value).replace(/ /g, '\u00a0');

  return {
    arabic,
    number,
    /** 0.125 as 12.5%. */
    percent: (value: number) => new Intl.NumberFormat(locale, { style: 'percent', maximumFractionDigits: 1 }).format(value),
    money: (value: number) => translate('exConsole.common.currency', { amount: number(value) }),
    /** A server day such as 2026-12-29. */
    day: (value: string) => format(new Date(`${value}T00:00:00Z`), DAY, 'UTC'),
    /** A server day without its year. */
    shortDay: (value: string) => format(new Date(`${value}T00:00:00Z`), { day: 'numeric', month: 'short' }, 'UTC'),
    /** The month of a server day. */
    month: (value: string, length: 'long' | 'short' = 'long') =>
      format(new Date(`${value}T00:00:00Z`), length === 'long' ? { month: 'long', year: 'numeric' } : { month: 'short' }, 'UTC'),
    /** A moment, shown as the day it was in Egypt. */
    date: (value: string) => format(new Date(value), DAY),
    dateTime: (value: string) =>
      `${format(new Date(value), DAY)}${translate('exConsole.common.separator')}${format(new Date(value), TIME)}`,
    /** A server time of day such as 14:05, on the 12-hour clock that the app uses too. */
    time: (value: string) => format(new Date(`1970-01-01T${value}Z`), TIME, 'UTC'),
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

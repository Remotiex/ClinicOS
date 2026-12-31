import { translate } from 'react-jhipster';

import { useAppSelector } from 'app/config/store';
import { useFormatEx } from 'app/ex/ui/use-format.ex';
import { hasAnyAuthority } from 'app/shared/auth/private-route';
import { Authority } from 'app/shared/jhipster/constants';

import { IPlanValueEx } from './plan.model.ex';

/** Texts that the plan pages share, and whether this person may change anything. */
export const usePlanTextEx = () => {
  const format = useFormatEx();
  const admin = useAppSelector(state => hasAnyAuthority(state.authentication.account.authorities, [Authority.ADMIN]));
  const t = (key: string, values?: Record<string, unknown>) => translate(`exConsole.plans.${key}`, values);
  return {
    ...format,
    admin,
    t,
    name: (item: { nameAr: string; nameEn: string }) => (format.arabic ? item.nameAr : item.nameEn),
    priced: (item: { billingInterval: string; price: number }) =>
      translate(`exConsole.subscription.per.${item.billingInterval}`, { amount: format.money(item.price) }),
    value(item?: Pick<IPlanValueEx, 'enabled' | 'maximum' | 'counted'>) {
      if (!item?.enabled) {
        return t('off');
      }
      if (!item.counted) {
        return t('on');
      }
      return item.maximum === null || item.maximum === undefined ? t('noLimit') : format.number(item.maximum);
    },
  };
};

import React from 'react';
import { Storage, Translate } from 'react-jhipster';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { languages, locales } from 'app/config/translation';
import { setLocale } from 'app/shared/reducers/locale';

/** The page around everything shown before someone is inside the console: brand, language switch, one card. */
export const EntryLayoutEx = ({ children }: { children: React.ReactNode }) => {
  const dispatch = useAppDispatch();
  const currentLocale = useAppSelector(state => state.locale.currentLocale);

  const chooseLanguage = (locale: string) => {
    Storage.session.set('locale', locale);
    dispatch(setLocale(locale));
  };

  return (
    <div className="entry-ex">
      <div className="entry-ex-brand">
        <div className="entry-ex-name">
          <img src="content/images/clinicos-icon.svg" alt="" />
          <span dir="ltr">Clinic OS</span>
        </div>
        <p>
          <Translate contentKey="exConsole.forTeam">For the Clinic OS team.</Translate>
        </p>
      </div>
      <main className="entry-ex-main">
        <nav className="entry-ex-languages">
          {locales
            .filter(locale => locale !== currentLocale)
            .map(locale => (
              <button key={locale} type="button" lang={locale} onClick={() => chooseLanguage(locale)}>
                {languages[locale].name}
              </button>
            ))}
        </nav>
        <div className="entry-ex-content">{children}</div>
      </main>
    </div>
  );
};

export default EntryLayoutEx;

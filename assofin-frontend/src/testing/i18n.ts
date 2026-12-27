import { EnvironmentProviders, importProvidersFrom } from '@angular/core';
import { TranslocoTestingModule } from '@jsverse/transloco';
import { APP_LANGUAGES, DEFAULT_LANGUAGE } from '@core/i18n/languages';
import ar from '../../public/i18n/ar.json';
import en from '../../public/i18n/en.json';
import fr from '../../public/i18n/fr.json';

/** The app's real translations, loaded synchronously: specs read the English texts users see. */
export const TRANSLATIONS = { en, fr, ar };

/** Transloco with the real files and no HTTP, English active (FE-07). */
export function provideTestI18n(): EnvironmentProviders {
  return importProvidersFrom(
    TranslocoTestingModule.forRoot({
      langs: TRANSLATIONS,
      translocoConfig: {
        availableLangs: [...APP_LANGUAGES],
        defaultLang: DEFAULT_LANGUAGE,
        fallbackLang: DEFAULT_LANGUAGE,
        missingHandler: { useFallbackTranslation: true },
        // As in provideI18n: templates follow a language change.
        reRenderOnLangChange: true,
      },
      preloadLangs: true,
    }),
  );
}

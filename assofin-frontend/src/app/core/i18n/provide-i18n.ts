import {
  EnvironmentProviders,
  inject,
  isDevMode,
  provideAppInitializer,
  Provider,
} from '@angular/core';
import { TitleStrategy } from '@angular/router';
import { provideTransloco } from '@jsverse/transloco';
import { LanguageService } from './language.service';
import { APP_LANGUAGES, DEFAULT_LANGUAGE } from './languages';
import { TranslatedTitleStrategy } from './translated-title-strategy';
import { TranslationLoader } from './translation-loader';

/**
 * Translations (FE-07): Transloco, the files in public/i18n, the starting language loaded before
 * the app is shown, and translated page titles.
 */
export function provideI18n(): (EnvironmentProviders | Provider)[] {
  return [
    ...provideTransloco({
      config: {
        availableLangs: [...APP_LANGUAGES],
        defaultLang: DEFAULT_LANGUAGE,
        // A key missing in fr or ar shows the English text, not the key.
        fallbackLang: DEFAULT_LANGUAGE,
        missingHandler: { useFallbackTranslation: true },
        reRenderOnLangChange: true,
        prodMode: !isDevMode(),
      },
      loader: TranslationLoader,
    }),
    provideAppInitializer(() => inject(LanguageService).init()),
    { provide: TitleStrategy, useExisting: TranslatedTitleStrategy },
  ];
}

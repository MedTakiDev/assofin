/**
 * The app's languages (FE-07). Adding one: its file in public/i18n/<code>.json with the same keys
 * as en.json (i18n-files.spec.ts checks it), then its code here.
 */
export const APP_LANGUAGES = ['en', 'fr', 'ar'] as const;
export type AppLanguage = (typeof APP_LANGUAGES)[number];

/** Used when the browser asks for none of the above, and for any key a language lacks. */
export const DEFAULT_LANGUAGE: AppLanguage = 'en';

/** Written right to left: the whole page is mirrored (`dir="rtl"` on <html>). */
export const RTL_LANGUAGES: readonly AppLanguage[] = ['ar'];

/**
 * Where the user's choice is kept between visits. Only the language code: localStorage never
 * holds a token or anything personal (AUTH-02).
 */
export const LANGUAGE_STORAGE_KEY = 'assofin.language';

export function isAppLanguage(value: unknown): value is AppLanguage {
  return typeof value === 'string' && (APP_LANGUAGES as readonly string[]).includes(value);
}

/** The text direction of a language. */
export function directionOf(language: AppLanguage): 'ltr' | 'rtl' {
  return RTL_LANGUAGES.includes(language) ? 'rtl' : 'ltr';
}

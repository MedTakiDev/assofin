import { DOCUMENT } from '@angular/common';
import { inject, Injectable, signal } from '@angular/core';
import { TranslocoService } from '@jsverse/transloco';
import { firstValueFrom } from 'rxjs';
import {
  AppLanguage,
  DEFAULT_LANGUAGE,
  directionOf,
  isAppLanguage,
  LANGUAGE_STORAGE_KEY,
} from './languages';

/**
 * The language the app is shown in (FE-07). Changing it also sets `lang` and `dir` on <html>, so
 * screen readers pronounce the text correctly and Arabic is laid out right to left.
 */
@Injectable({ providedIn: 'root' })
export class LanguageService {
  private readonly transloco = inject(TranslocoService);
  private readonly document = inject(DOCUMENT);
  private readonly language = signal<AppLanguage>(DEFAULT_LANGUAGE);

  /** The current language. */
  readonly current = this.language.asReadonly();

  /**
   * Called once before the app starts (provideI18n): the language chosen last time, else the
   * browser's, else English. Its file is loaded first, so no text appears as a raw key.
   */
  async init(): Promise<void> {
    await this.use(this.initialLanguage());
  }

  /** Shows the app in this language, now and on the next visits. */
  async use(language: AppLanguage): Promise<void> {
    await firstValueFrom(this.transloco.load(language));
    this.transloco.setActiveLang(language);
    this.language.set(language);
    const html = this.document.documentElement;
    html.lang = language;
    html.dir = directionOf(language);
    this.storage()?.setItem(LANGUAGE_STORAGE_KEY, language);
  }

  private initialLanguage(): AppLanguage {
    const saved = this.storage()?.getItem(LANGUAGE_STORAGE_KEY);
    if (isAppLanguage(saved)) {
      return saved;
    }
    // 'fr-FR' → 'fr'. The first of the browser's languages that the app has.
    const browser = this.document.defaultView?.navigator.languages ?? [];
    return browser.map((tag) => tag.split('-')[0]).find(isAppLanguage) ?? DEFAULT_LANGUAGE;
  }

  /** localStorage, or null where it is unavailable (some private modes throw on access). */
  private storage(): Storage | null {
    try {
      return this.document.defaultView?.localStorage ?? null;
    } catch {
      return null;
    }
  }
}

import { inject } from '@angular/core';
import { TranslocoService } from '@jsverse/transloco';

/** A translation function: a key (and its parameters) to the text in the current language. */
export type Translate = (key: string, params?: Record<string, unknown>) => string;

/** The current language's translate function, for code outside templates (FE-07). */
export function injectTranslate(): Translate {
  const transloco = inject(TranslocoService);
  return (key, params) => transloco.translate(key, params);
}

import { Component, inject } from '@angular/core';
import { TranslocoPipe } from '@jsverse/transloco';
import { LanguageService } from '../language.service';
import { APP_LANGUAGES, AppLanguage, isAppLanguage } from '../languages';

/**
 * Chooses the app's language (FE-07). A native select: keyboard and screen readers work without
 * extra code. Each language is named in itself ("Français"), so anyone can find their own.
 */
@Component({
  imports: [TranslocoPipe],
  selector: 'app-language-switcher',
  styleUrl: './language-switcher.css',
  templateUrl: './language-switcher.html',
})
export class LanguageSwitcher {
  protected readonly languages = APP_LANGUAGES;
  protected readonly language = inject(LanguageService);

  protected choose(value: string): void {
    if (isAppLanguage(value)) {
      void this.language.use(value as AppLanguage);
    }
  }
}

import { TestBed } from '@angular/core/testing';
import { provideTestI18n } from '../../../../testing/i18n';
import { LanguageService } from '../language.service';
import { LanguageSwitcher } from './language-switcher';

/** FE-07: every language listed in its own name, the current one selected, a choice applied. */
describe('LanguageSwitcher', () => {
  afterEach(() => {
    localStorage.clear();
    document.documentElement.dir = 'ltr';
    document.documentElement.lang = 'en';
  });

  it('lists the languages, each in itself, and applies a choice', async () => {
    TestBed.configureTestingModule({ imports: [LanguageSwitcher], providers: [provideTestI18n()] });
    const fixture = TestBed.createComponent(LanguageSwitcher);
    fixture.detectChanges();
    const select = (fixture.nativeElement as HTMLElement).querySelector('select')!;

    expect([...select.options].map((o) => o.textContent?.trim())).toEqual([
      'English',
      'Français',
      'العربية',
    ]);
    expect([...select.options].map((o) => o.lang)).toEqual(['en', 'fr', 'ar']);
    expect(select.value).toBe('en');

    select.value = 'ar';
    select.dispatchEvent(new Event('change'));
    await vi.waitFor(() => expect(TestBed.inject(LanguageService).current()).toBe('ar'));
    fixture.detectChanges();
    expect(document.documentElement.dir).toBe('rtl');
    expect(fixture.nativeElement.textContent).toContain('اللغة');
  });
});

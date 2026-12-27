import { DOCUMENT } from '@angular/common';
import { TestBed } from '@angular/core/testing';
import { TranslocoService } from '@jsverse/transloco';
import { provideTestI18n } from '../../../testing/i18n';
import { LanguageService } from './language.service';
import { LANGUAGE_STORAGE_KEY } from './languages';

/** FE-07: which language the app starts in, and what changing it does to the page. */
describe('LanguageService', () => {
  let browserLanguages: string[];

  function create(): LanguageService {
    TestBed.configureTestingModule({ providers: [provideTestI18n()] });
    const document = TestBed.inject(DOCUMENT);
    vi.spyOn(document.defaultView!.navigator, 'languages', 'get').mockReturnValue(browserLanguages);
    return TestBed.inject(LanguageService);
  }

  const html = () => TestBed.inject(DOCUMENT).documentElement;

  beforeEach(() => {
    localStorage.clear();
    browserLanguages = ['en-US'];
  });

  afterEach(() => {
    localStorage.clear();
    html().lang = 'en';
    html().dir = 'ltr';
  });

  it("starts in the browser's language when the app has it ('fr-CA' → fr)", async () => {
    browserLanguages = ['de-DE', 'fr-CA', 'en'];
    const service = create();
    await service.init();
    expect(service.current()).toBe('fr');
    expect(TestBed.inject(TranslocoService).getActiveLang()).toBe('fr');
  });

  it('English when the browser asks for none of the app languages', async () => {
    browserLanguages = ['de-DE', 'ja'];
    const service = create();
    await service.init();
    expect(service.current()).toBe('en');
  });

  it('the choice made last time wins over the browser', async () => {
    localStorage.setItem(LANGUAGE_STORAGE_KEY, 'ar');
    browserLanguages = ['fr-FR'];
    const service = create();
    await service.init();
    expect(service.current()).toBe('ar');
  });

  it('a saved value that is not an app language is ignored', async () => {
    localStorage.setItem(LANGUAGE_STORAGE_KEY, '<script>');
    const service = create();
    await service.init();
    expect(service.current()).toBe('en');
  });

  it('Arabic: <html lang="ar" dir="rtl">, remembered; back to French: ltr', async () => {
    const service = create();
    await service.use('ar');
    expect(html().lang).toBe('ar');
    expect(html().dir).toBe('rtl');
    expect(localStorage.getItem(LANGUAGE_STORAGE_KEY)).toBe('ar');

    await service.use('fr');
    expect(html().dir).toBe('ltr');
    expect(TestBed.inject(TranslocoService).translate('nav.home')).toBe('Accueil');
  });
});

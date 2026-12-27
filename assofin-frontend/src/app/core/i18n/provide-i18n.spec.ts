import { ApplicationInitStatus } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { TranslocoService } from '@jsverse/transloco';
import { APP_CONFIG } from '@core/config/app.config';
import { provideApiHttpClient } from '@core/interceptors/api-interceptors';
import { TEST_APP_CONFIG } from '../../../testing/test-providers';
import { mockNotifications } from '../../../testing/auth-fixtures';
import { TRANSLATIONS } from '../../../testing/i18n';
import { LANGUAGE_STORAGE_KEY } from './languages';
import { provideI18n } from './provide-i18n';

/**
 * FE-07, the real start: provideI18n with the app's HTTP setup (interceptors included). The
 * translation file is fetched from /i18n/ before the app is shown, without going through the
 * API handling, and without a circular dependency on TranslocoService.
 */
describe('provideI18n', () => {
  afterEach(() => {
    localStorage.clear();
    document.documentElement.dir = 'ltr';
    document.documentElement.lang = 'en';
  });

  it('loads the starting language from /i18n/ before the app starts', async () => {
    localStorage.setItem(LANGUAGE_STORAGE_KEY, 'fr');
    TestBed.configureTestingModule({
      providers: [
        provideApiHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: APP_CONFIG, useValue: TEST_APP_CONFIG },
        mockNotifications(),
        ...provideI18n(),
      ],
    });
    const http = TestBed.inject(HttpTestingController);
    const started = TestBed.inject(ApplicationInitStatus).donePromise;

    // French, and English with it: the fallback for any key French lacks (missingHandler).
    const french = await vi.waitFor(() => http.expectOne('/i18n/fr.json'));
    const english = http.expectOne('/i18n/en.json');
    expect(french.request.withCredentials).toBe(false); // not an API call: no cookies
    french.flush(TRANSLATIONS.fr);
    english.flush(TRANSLATIONS.en);
    await started;

    const transloco = TestBed.inject(TranslocoService);
    expect(transloco.getActiveLang()).toBe('fr');
    expect(transloco.translate('nav.home')).toBe('Accueil');
    http.verify();
  });
});

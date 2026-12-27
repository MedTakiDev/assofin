import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { providePrimeNG } from 'primeng/config';
import Aura from '@primeuix/themes/aura';
import { APP_CONFIG, buildAppConfig } from '@core/config/app.config';
import { provideApiHttpClient } from '@core/interceptors/api-interceptors';
import { MessageService } from 'primeng/api';
import { provideI18n } from '@core/i18n/provide-i18n';
import { provideLogging } from '@core/logging/provide-logging';

// Read and checked once, when the app loads: a wrong NG_APP_* value stops the start with a message
// naming it (FE-06).
const config = buildAppConfig({
  apiBaseUrl: import.meta.env.NG_APP_API_BASE_URL,
  apiTimeout: import.meta.env.NG_APP_API_TIMEOUT,
  primeNgKey: import.meta.env.NG_APP_PRIMEUI_LICENSE_KEY,
  logLevel: import.meta.env.NG_APP_LOG_LEVEL,
});

export const appConfig: ApplicationConfig = {
  providers: [
    // 1. Core Engine
    // Window errors and unhandled rejections go to the ErrorHandler, which provideLogging
    // replaces: every uncaught error is logged (LOG-01).
    provideBrowserGlobalErrorListeners(),
    ...provideLogging(config.logLevel),
    provideRouter(routes),
    // 2. HTTP: the interceptors in the order documented in API_INTERCEPTORS, and the CSRF header.
    provideApiHttpClient(),
    // Translations, loaded before the app is shown; translated page titles (FE-07).
    ...provideI18n(),

    // 3. The configuration. Elsewhere, read it through APP_CONFIG; providePrimeNG below is static
    //    configuration, so it takes the value directly.
    { provide: APP_CONFIG, useValue: config },

    // 3. UI Presentation Layer
    MessageService,
    providePrimeNG({
      theme: {
        preset: Aura,
        options: {
          darkModeSelector: false,
        },
      },

      // Public, not a secret: it ends up in the JavaScript sent to the browser.
      license: config.primeNgKey,
    }),
  ],
};

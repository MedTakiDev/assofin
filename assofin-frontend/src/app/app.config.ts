import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { providePrimeNG } from 'primeng/config';
import Aura from '@primeuix/themes/aura';
import { APP_CONFIG, buildAppConfig } from '@core/config/app.config';
import { API_INTERCEPTORS } from '@core/interceptors/api-interceptors';
import { MessageService } from 'primeng/api';

// Read and checked once, when the app loads: a wrong NG_APP_* value stops the start with a message
// naming it (FE-06).
const config = buildAppConfig({
  apiBaseUrl: import.meta.env.NG_APP_API_BASE_URL,
  apiTimeout: import.meta.env.NG_APP_API_TIMEOUT,
  primeNgKey: import.meta.env.NG_APP_PRIMEUI_LICENSE_KEY,
});

export const appConfig: ApplicationConfig = {
  providers: [
    // 1. Core Engine
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    // 2. HTTP, through the interceptors in the order documented in API_INTERCEPTORS.
    provideHttpClient(withInterceptors(API_INTERCEPTORS)),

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

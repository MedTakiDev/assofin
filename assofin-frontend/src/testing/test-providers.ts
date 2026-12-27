import { EnvironmentProviders, Provider } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { MessageService } from 'primeng/api';
import { APP_CONFIG, AppConfig } from '@core/config/app.config';
import { provideTestI18n } from './i18n';

/** A configuration for tests: same origin, short timeout. No .env is read. */
export const TEST_APP_CONFIG: AppConfig = {
  apiUrl: '/api/v1',
  timeout: 1000,
  primeNgKey: '',
  logLevel: 'debug',
};

/**
 * What most specs need to create the app's services and components without a server: HTTP backed
 * by HttpTestingController, the configuration, a router, PrimeNG's MessageService (OPS-02) and the
 * real translations (FE-07).
 */
export function provideTestApp(): (Provider | EnvironmentProviders)[] {
  return [
    provideHttpClient(),
    provideHttpClientTesting(),
    provideRouter([]),
    MessageService,
    { provide: APP_CONFIG, useValue: TEST_APP_CONFIG },
    provideTestI18n(),
  ];
}

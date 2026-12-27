import { TestBed } from '@angular/core/testing';
import { TranslocoService } from '@jsverse/transloco';
import { injectTranslate, Translate } from '@core/i18n/translate';
import { ApiProblem } from '@core/models/api-problem';
import { provideTestI18n } from '../../../testing/i18n';
import { supportReference, userMessage } from './error-messages';

const problem = (status: number, code: string, extra: Partial<ApiProblem> = {}): ApiProblem => ({
  type: 'about:blank',
  title: 'Title',
  status,
  detail: 'The detail',
  code,
  timestamp: '2026-12-26T12:00:00Z',
  ...extra,
});

/** FE-03 texts, FE-07 translations: the real files in public/i18n. */
describe('userMessage', () => {
  let t: Translate;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideTestI18n()] });
    t = TestBed.runInInjectionContext(injectTranslate);
  });

  it('a known code: its own text, never the API title', () => {
    expect(userMessage(problem(401, 'BAD_CREDENTIALS'), t)).toBe(
      'Invalid email or password. Please try again.',
    );
  });

  it.each([
    [30, 'Too many attempts. Please wait a minute and try again.'],
    [60, 'Too many attempts. Please wait a minute and try again.'],
    [61, 'Too many attempts. Please wait 2 minutes and try again.'],
    [900, 'Too many attempts. Please wait 15 minutes and try again.'],
  ])('429 with Retry-After %is: %s', (seconds, text) => {
    expect(userMessage(problem(429, 'TOO_MANY_ATTEMPTS', { retryAfterSeconds: seconds }), t)).toBe(
      text,
    );
  });

  it('an unknown 5xx: the generic server text', () => {
    expect(userMessage(problem(500, 'SOMETHING_NEW'), t)).toBe(
      'Something went wrong on our side. Please try again later.',
    );
  });

  it("an unknown 4xx: the API's detail, written for the user; the generic text without one", () => {
    expect(userMessage(problem(409, 'PROTECTED_RESOURCE'), t)).toBe('The detail');
    expect(userMessage(problem(400, 'SOMETHING_NEW', { detail: '' }), t)).toBe(
      'Something went wrong. Please try again.',
    );
  });

  it('follows the language (FE-07)', () => {
    TestBed.inject(TranslocoService).setActiveLang('fr');
    expect(userMessage(problem(401, 'BAD_CREDENTIALS'), t)).toBe(
      'Adresse e-mail ou mot de passe incorrect. Veuillez réessayer.',
    );
    expect(userMessage(problem(429, 'TOO_MANY_ATTEMPTS', { retryAfterSeconds: 120 }), t)).toBe(
      'Trop de tentatives. Patientez 2 minutes, puis réessayez.',
    );
  });
});

describe('supportReference', () => {
  let t: Translate;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideTestI18n()] });
    t = TestBed.runInInjectionContext(injectTranslate);
  });

  it('a server error: the request id, or else the error id', () => {
    expect(supportReference(problem(500, 'SERVER_ERROR', { requestId: 'r-1' }), t)).toBe(
      'Reference: r-1',
    );
    expect(supportReference(problem(500, 'SERVER_ERROR', { errorId: 'e-1' }), t)).toBe(
      'Reference: e-1',
    );
  });

  it('nothing for a client error, even with an id', () => {
    expect(
      supportReference(problem(404, 'ENTITY_NOT_FOUND', { requestId: 'r-1' }), t),
    ).toBeUndefined();
  });
});

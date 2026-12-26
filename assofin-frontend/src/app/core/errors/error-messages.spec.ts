import { ApiProblem } from '@core/models/api-problem';
import { GENERIC_ERROR, SERVER_ERROR, supportReference, userMessage } from './error-messages';

const problem = (status: number, code: string, extra: Partial<ApiProblem> = {}): ApiProblem => ({
  type: 'about:blank',
  title: 'Title',
  status,
  detail: 'The detail',
  code,
  timestamp: '2026-12-26T12:00:00Z',
  ...extra,
});

describe('userMessage (FE-03)', () => {
  it('uses the text for a known code', () => {
    expect(userMessage(problem(401, 'BAD_CREDENTIALS'))).toBe(
      'Invalid email or password. Please try again.',
    );
  });

  it('turns Retry-After into minutes', () => {
    const throttled = (seconds: number) =>
      userMessage(problem(429, 'TOO_MANY_ATTEMPTS', { retryAfterSeconds: seconds }));
    expect(throttled(30)).toBe('Too many attempts. Please wait a minute and try again.');
    expect(throttled(600)).toBe('Too many attempts. Please wait 10 minutes and try again.');
  });

  it('never repeats a server error detail', () => {
    expect(userMessage(problem(500, 'SOMETHING_NEW'))).toBe(SERVER_ERROR);
  });

  it("shows the API's detail for an unknown client error, else a generic sentence", () => {
    expect(userMessage(problem(409, 'PROTECTED_RESOURCE'))).toBe('The detail');
    expect(userMessage(problem(400, 'SOMETHING_NEW', { detail: '' }))).toBe(GENERIC_ERROR);
  });
});

describe('supportReference (FE-03)', () => {
  it('quotes the request id of a server error only', () => {
    expect(supportReference(problem(500, 'SERVER_ERROR', { requestId: 'r-1' }))).toBe(
      'Reference: r-1',
    );
    expect(supportReference(problem(500, 'SERVER_ERROR', { errorId: 'e-1' }))).toBe(
      'Reference: e-1',
    );
    expect(
      supportReference(problem(404, 'ENTITY_NOT_FOUND', { requestId: 'r-1' })),
    ).toBeUndefined();
  });
});

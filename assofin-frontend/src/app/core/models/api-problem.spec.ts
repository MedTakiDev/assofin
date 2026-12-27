import { HttpErrorResponse } from '@angular/common/http';
import { HttpHeaders } from '@angular/common/http';
import { fieldErrors, isApiProblem, problemFrom, toApiProblem } from './api-problem';

const problem = {
  type: 'about:blank',
  title: 'Entity does not exist',
  status: 404,
  detail: 'Role with id 5 not found',
  instance: '/api/v1/roles/5',
  code: 'ENTITY_NOT_FOUND',
  timestamp: '2026-12-23T21:00:00Z',
};

describe('ApiProblem', () => {
  it('recognizes a problem body', () => {
    expect(isApiProblem(problem)).toBe(true);
    expect(isApiProblem({ message: 'old format' })).toBe(false);
    expect(isApiProblem(null)).toBe(false);
  });

  it('reads the problem from an HttpErrorResponse or from an unwrapped body', () => {
    expect(toApiProblem(new HttpErrorResponse({ status: 404, error: problem }))?.code).toBe(
      'ENTITY_NOT_FOUND',
    );
    expect(toApiProblem(problem)?.detail).toBe('Role with id 5 not found');
  });

  it('returns null when there is no problem body (network error)', () => {
    expect(
      toApiProblem(new HttpErrorResponse({ status: 0, error: new ProgressEvent('error') })),
    ).toBeNull();
  });
});

describe('problemFrom (FE-03)', () => {
  it('keeps the API problem and adds Retry-After when there is one', () => {
    const error = new HttpErrorResponse({
      status: 429,
      error: { ...problem, status: 429, code: 'TOO_MANY_ATTEMPTS' },
      headers: new HttpHeaders({ 'Retry-After': '120' }),
    });
    expect(problemFrom(error)).toMatchObject({ code: 'TOO_MANY_ATTEMPTS', retryAfterSeconds: 120 });
  });

  it('ignores a Retry-After that is not a positive number of seconds', () => {
    const error = new HttpErrorResponse({
      status: 404,
      error: problem,
      headers: new HttpHeaders({ 'Retry-After': 'Wed, 21 Oct 2026 07:28:00 GMT' }),
    });
    expect(problemFrom(error).retryAfterSeconds).toBeUndefined();
  });
});

describe('fieldErrors (FE-03)', () => {
  it('maps each field to its first message and keeps rules on the whole object apart', () => {
    const validation = {
      ...problem,
      status: 400,
      code: 'VALIDATION_FAILED',
      errors: [
        { field: 'name', message: 'must not be blank' },
        { field: 'name', message: 'size must be between 3 and 50' },
        { field: 'permissions', message: 'must not be empty' },
        { message: 'passwords must match' },
      ],
    };
    expect(fieldErrors(validation)).toEqual({
      fields: { name: 'must not be blank', permissions: 'must not be empty' },
      other: ['passwords must match'],
    });
  });

  it('is empty for a problem without errors', () => {
    expect(fieldErrors(problem)).toEqual({ fields: {}, other: [] });
  });
});

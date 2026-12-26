import { HttpErrorResponse } from '@angular/common/http';
import { isApiProblem, toApiProblem } from './api-problem';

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

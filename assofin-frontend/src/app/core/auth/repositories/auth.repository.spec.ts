import { TestBed } from '@angular/core/testing';
import { provideTestApp } from '../../../../testing/test-providers';
import { AuthRepository } from './auth.repository';

describe('Auth', () => {
  let service: AuthRepository;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: provideTestApp() });
    service = TestBed.inject(AuthRepository);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

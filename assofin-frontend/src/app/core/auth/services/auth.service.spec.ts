import { TestBed } from '@angular/core/testing';
import { provideTestApp } from '../../../../testing/test-providers';
import { AuthService } from './auth.service';

describe('Auth', () => {
  let service: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: provideTestApp() });
    service = TestBed.inject(AuthService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

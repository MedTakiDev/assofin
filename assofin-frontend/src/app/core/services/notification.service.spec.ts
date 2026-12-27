import { TestBed } from '@angular/core/testing';
import { MessageService } from 'primeng/api';
import { provideTestApp } from '../../../testing/test-providers';
import { messageSeverity, NotificationService } from './notification.service';

/** TST-01: a toast goes to PrimeNG's MessageService, and goes away by itself. */
describe('NotificationService', () => {
  let add: ReturnType<typeof vi.spyOn>;
  let service: NotificationService;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: provideTestApp() });
    add = vi.spyOn(TestBed.inject(MessageService), 'add');
    service = TestBed.inject(NotificationService);
  });

  it('passes severity, summary and detail, and closes after 4 seconds by default', () => {
    service.show({ severity: messageSeverity.error, summary: 'Failed', detail: 'Reference: r-1' });
    expect(add).toHaveBeenCalledWith({
      severity: 'error',
      summary: 'Failed',
      detail: 'Reference: r-1',
      life: 4000,
    });
  });

  it('keeps a life the caller chose', () => {
    service.show({ severity: messageSeverity.warning, summary: 'Wait', life: 10_000 });
    expect(add).toHaveBeenCalledWith(expect.objectContaining({ severity: 'warn', life: 10_000 }));
  });
});

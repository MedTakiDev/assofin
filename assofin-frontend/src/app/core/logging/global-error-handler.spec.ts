import { Component, ErrorHandler } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { LogEntry } from './log-entry';
import { LOG_SINKS } from './log-sink';
import { provideLogging } from './provide-logging';
import { ConsoleLogSink } from './console-log.sink';

@Component({ template: '<button (click)="fail()">Fail</button>' })
class Failing {
  fail(): void {
    throw new Error('click handler broke');
  }
}

/** LOG-01: uncaught errors reach the logger, and the console through provideLogging. */
describe('GlobalErrorHandler', () => {
  let entries: LogEntry[];

  afterEach(() => vi.restoreAllMocks());

  function setUp(threshold: 'debug' | 'off' = 'debug'): void {
    entries = [];
    TestBed.configureTestingModule({
      providers: [...provideLogging(threshold)],
      rethrowApplicationErrors: false,
    });
    // The real console sink, its output caught: the test checks what reaches the console.
    vi.spyOn(TestBed.inject(ConsoleLogSink), 'write').mockImplementation((e) => entries.push(e));
  }

  it('provideLogging makes it the ErrorHandler, and the console the sink', () => {
    setUp();
    TestBed.inject(ErrorHandler).handleError(new Error('boom'));
    expect(entries).toEqual([
      expect.objectContaining({
        level: 'error',
        message: 'Uncaught error',
        context: 'app',
        data: { error: expect.objectContaining({ name: 'Error', message: 'boom' }) },
      }),
    ]);
    expect(TestBed.inject(LOG_SINKS)).toHaveLength(1);
  });

  it('an error thrown in a component reaches it', () => {
    setUp();
    const fixture = TestBed.createComponent(Failing);
    fixture.detectChanges();
    (fixture.nativeElement as HTMLElement).querySelector('button')!.click();
    expect(entries.map((e) => (e.data?.['error'] as { message: string }).message)).toEqual([
      'click handler broke',
    ]);
  });

  it('an unhandled API problem: logged with its request id, never thrown again', () => {
    setUp();
    const problem = { status: 500, code: 'SERVER_ERROR', requestId: 'req-7', detail: 'd' };
    expect(() => TestBed.inject(ErrorHandler).handleError(problem)).not.toThrow();
    expect(entries[0]?.requestId).toBe('req-7');
  });

  it("at 'off', nothing", () => {
    setUp('off');
    TestBed.inject(ErrorHandler).handleError(new Error('quiet'));
    expect(entries).toEqual([]);
  });
});

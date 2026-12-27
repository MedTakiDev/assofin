import { TestBed } from '@angular/core/testing';
import { LogEntry } from './log-entry';
import { LogThreshold } from './log-level';
import { LOG_SINKS, LogSink } from './log-sink';
import { LOG_THRESHOLD, LoggerService } from './logger.service';

/** LOG-01: levels, entries, sinks. */
describe('LoggerService', () => {
  let entries: LogEntry[];

  function logger(threshold: LogThreshold, extraSinks: LogSink[] = []): LoggerService {
    entries = [];
    TestBed.configureTestingModule({
      providers: [
        { provide: LOG_THRESHOLD, useValue: threshold },
        { provide: LOG_SINKS, useValue: { write: (e: LogEntry) => entries.push(e) }, multi: true },
        ...extraSinks.map((sink) => ({ provide: LOG_SINKS, useValue: sink, multi: true })),
      ],
    });
    return TestBed.inject(LoggerService);
  }

  const logAll = (service: LoggerService) => {
    service.debug('d');
    service.info('i');
    service.warn('w');
    service.error('e');
  };

  it.each<[LogThreshold, string[]]>([
    ['debug', ['d', 'i', 'w', 'e']],
    ['info', ['i', 'w', 'e']],
    ['warn', ['w', 'e']],
    ['error', ['e']],
    ['off', []],
  ])('at %s, logs %j', (threshold, expected) => {
    logAll(logger(threshold));
    expect(entries.map((e) => e.message)).toEqual(expected);
  });

  it('an entry: level, message, context, ISO timestamp, request id, cleaned data', () => {
    logger('debug').warn('Saving failed', {
      context: 'roles',
      requestId: 'req-42',
      data: { roleId: 3, password: 'never' },
    });
    expect(entries).toEqual([
      {
        level: 'warn',
        message: 'Saving failed',
        context: 'roles',
        timestamp: expect.stringMatching(/^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d\.\d{3}Z$/),
        requestId: 'req-42',
        data: { roleId: 3, password: '[removed]' },
      },
    ]);
  });

  it("without details: context 'app', no request id, no data", () => {
    logger('debug').info('Started');
    expect(entries[0]).toEqual({
      level: 'info',
      message: 'Started',
      context: 'app',
      timestamp: expect.any(String),
    });
  });

  it('a sink that throws breaks neither the caller nor the other sinks', () => {
    const broken: LogSink = {
      write: () => {
        throw new Error('sink down');
      },
    };
    const after = { write: vi.fn() };
    const service = logger('debug', [broken, after]);
    expect(() => service.error('still logged')).not.toThrow();
    expect(entries).toHaveLength(1);
    expect(after.write).toHaveBeenCalledTimes(1);
  });

  it('with no sink at all (most specs), logging does nothing and costs nothing', () => {
    TestBed.configureTestingModule({});
    expect(() => TestBed.inject(LoggerService).error('nowhere', { data: { a: 1 } })).not.toThrow();
  });
});

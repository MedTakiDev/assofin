import { ConsoleLogSink } from './console-log.sink';
import { LogEntry } from './log-entry';

/** LOG-01: the console sink uses the console method of each level. */
describe('ConsoleLogSink', () => {
  afterEach(() => vi.restoreAllMocks());

  const entry = (level: LogEntry['level'], extra: Partial<LogEntry> = {}): LogEntry => ({
    level,
    message: 'Something',
    context: 'http',
    timestamp: '2026-12-27T10:00:00.000Z',
    ...extra,
  });

  it.each(['debug', 'info', 'warn', 'error'] as const)('%s goes to console.%s', (level) => {
    const method = vi.spyOn(console, level).mockImplementation(() => undefined);
    new ConsoleLogSink().write(entry(level));
    expect(method).toHaveBeenCalledWith('[http] Something');
  });

  it('adds the request id to the line, and the data as an object to inspect', () => {
    const error = vi.spyOn(console, 'error').mockImplementation(() => undefined);
    new ConsoleLogSink().write(entry('error', { requestId: 'req-9', data: { status: 500 } }));
    expect(error).toHaveBeenCalledWith('[http] Something (request req-9)', { status: 500 });
  });
});

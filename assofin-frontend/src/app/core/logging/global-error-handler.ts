import { ErrorHandler, inject, Injectable } from '@angular/core';
import { isApiProblem } from '@core/models/api-problem';
import { LoggerService } from './logger.service';

/**
 * Every error nobody caught: in a component, a subscription without an error callback, or (through
 * provideBrowserGlobalErrorListeners) a window error or an unhandled promise rejection. Replaces
 * Angular's default handler, which only wrote to the console.
 */
@Injectable()
export class GlobalErrorHandler implements ErrorHandler {
  private readonly logger = inject(LoggerService);

  handleError(error: unknown): void {
    // A failed API call nobody handled: the error interceptor logged it already, with its details.
    const requestId = isApiProblem(error) ? error.requestId : undefined;
    this.logger.error('Uncaught error', { context: 'app', requestId, data: { error } });
  }
}

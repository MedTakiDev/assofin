import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';

bootstrapApplication(App, appConfig)
  // Only for this line, not the whole file: any other console call here still fails lint.
  // eslint-disable-next-line no-console -- a failed start: the app, and its logger, don't exist yet.
  .catch((err) => console.error(err));

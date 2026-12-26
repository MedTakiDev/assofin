import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';

bootstrapApplication(App, appConfig)
  // Nothing else can report a failed start: the app, and its logger, don't exist yet.
  // eslint-disable-next-line no-console
  .catch((err) => console.error(err));

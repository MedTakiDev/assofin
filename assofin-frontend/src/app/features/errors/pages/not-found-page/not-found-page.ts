import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslocoPipe } from '@jsverse/transloco';
import { APP_PATHS } from '@core/routing/app-paths';

/** Shown for an address that matches no page (the '**' route, FE-04). */
@Component({
  imports: [RouterLink, TranslocoPipe],
  selector: 'app-not-found-page',
  styleUrl: './not-found-page.css',
  templateUrl: './not-found-page.html',
})
export class NotFoundPage {
  protected readonly home = APP_PATHS.home;
}

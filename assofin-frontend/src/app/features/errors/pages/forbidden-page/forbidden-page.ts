import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslocoPipe } from '@jsverse/transloco';
import { APP_PATHS } from '@core/routing/app-paths';

/** Shown when the signed-in user lacks a page's permissions (permissionGuard, FE-04). */
@Component({
  imports: [RouterLink, TranslocoPipe],
  selector: 'app-forbidden-page',
  styleUrl: './forbidden-page.css',
  templateUrl: './forbidden-page.html',
})
export class ForbiddenPage {
  protected readonly home = APP_PATHS.home;
}

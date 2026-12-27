import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Title } from '@angular/platform-browser';
import { provideRouter, TitleStrategy } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { TranslocoService } from '@jsverse/transloco';
import { provideTestI18n } from '../../../testing/i18n';
import { TranslatedTitleStrategy } from './translated-title-strategy';

@Component({ template: '' })
class Page {}

/** FE-07: the tab title is the page's, translated, and follows the language. */
describe('TranslatedTitleStrategy', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideTestI18n(),
        provideRouter([
          { path: '', title: 'titles.home', component: Page },
          { path: 'untitled', component: Page },
        ]),
        { provide: TitleStrategy, useExisting: TranslatedTitleStrategy },
      ],
    });
  });

  const title = () => TestBed.inject(Title).getTitle();

  it("a route's title key, translated, with the app's name", async () => {
    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/');
    expect(title()).toBe('Home · Assofin');
  });

  it('translated again when the language changes, without navigating', async () => {
    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/');
    TestBed.inject(TranslocoService).setActiveLang('fr');
    expect(title()).toBe('Accueil · Assofin');
  });

  it("a route without a title: the app's name", async () => {
    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/untitled');
    expect(title()).toBe('Assofin');
  });
});

import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { App } from './app';
import { provideTestApp } from '../testing/test-providers';

@Component({ template: '<p>page</p>' })
class Page {}

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: provideTestApp(),
    }).compileComponents();
  });

  it('has the toast layer, so notifications can show on every page', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    expect((fixture.nativeElement as HTMLElement).querySelector('p-toast')).not.toBeNull();
  });

  it('moves focus to the page after a navigation, not on the first load (FE-08)', async () => {
    TestBed.resetTestingModule();
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        ...provideTestApp(),
        provideRouter([
          { path: '', component: Page },
          { path: 'next', component: Page },
        ]),
      ],
    }).compileComponents();
    const fixture = TestBed.createComponent(App);
    document.body.appendChild(fixture.nativeElement);
    try {
      const router = TestBed.inject(Router);
      const main = (fixture.nativeElement as HTMLElement).querySelector('main')!;
      await router.navigateByUrl('/');
      await fixture.whenStable();
      expect(document.activeElement).not.toBe(main);

      await router.navigateByUrl('/next');
      await fixture.whenStable();
      expect(document.activeElement).toBe(main);
    } finally {
      fixture.nativeElement.remove();
    }
  });

  it('renders the pages inside a main region that can take focus (FE-08)', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const main = (fixture.nativeElement as HTMLElement).querySelector('main#main-content');
    expect(main?.getAttribute('tabindex')).toBe('-1');
    expect(main?.querySelector('router-outlet')).not.toBeNull();
  });
});

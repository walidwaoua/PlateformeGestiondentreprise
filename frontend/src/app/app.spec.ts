import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { AuthService } from './core/auth/auth.service';
import { routes } from './app.routes';

describe('Smart Enterprise', () => {
  beforeEach(() => TestBed.configureTestingModule({
    providers: [
      provideRouter(routes),
      {
        provide: AuthService,
        useValue: {
          isAuthenticated: signal(true).asReadonly(),
          initials: signal('AD').asReadonly(),
          displayName: signal('Admin Demo').asReadonly(),
          username: signal('admin').asReadonly(),
          hasAnyRole: () => true,
          login: async () => undefined,
          logout: async () => undefined,
        },
      },
    ],
  }));

  it('renders the dashboard and filters the inventory from the toolbar', async () => {
    const harness = await RouterTestingHarness.create('/');
    const page = harness.routeNativeElement!;
    expect(page.querySelector('h1')?.textContent).toBe('Tableau de bord');
    expect(page.querySelectorAll('#inventaire tbody tr')).toHaveLength(6);

    const search = page.querySelector<HTMLInputElement>('input[type="search"]')!;
    search.value = 'ecran';
    search.dispatchEvent(new Event('input'));
    harness.detectChanges();
    expect(page.querySelectorAll('#inventaire tbody tr')).toHaveLength(1);
    expect(page.querySelector('#inventaire tbody')?.textContent).toContain('Écran 27 pouces');
  });

  it('loads the orders feature at its own route', async () => {
    const harness = await RouterTestingHarness.create('/commandes');
    expect(harness.routeNativeElement?.querySelector('h1')?.textContent).toBe('Commandes');
    expect(harness.routeNativeElement?.textContent).toContain('Historique des commandes');
  });
});

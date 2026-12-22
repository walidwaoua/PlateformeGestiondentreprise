import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { AuthService } from './core/auth/auth.service';
import { StockStore } from './features/stock/data-access/stock.store';
import { routes } from './app.routes';

describe('Smart Enterprise', () => {
  let loginDestination: string | undefined;
  let registrationStarted: boolean;

  beforeEach(() => {
    loginDestination = undefined;
    registrationStarted = false;
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        {
          provide: AuthService,
          useValue: {
            isAuthenticated: signal(true).asReadonly(),
            initials: signal('AD').asReadonly(),
            displayName: signal('Admin Demo').asReadonly(),
            username: signal('admin').asReadonly(),
            unavailable: signal(null).asReadonly(),
            hasAnyRole: () => true,
            login: async (returnUrl: string) => { loginDestination = returnUrl; },
            register: async () => { registrationStarted = true; },
            logout: async () => undefined,
          },
        },
      ],
    });
  });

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

  it('updates the stock health and the selected day on the dashboard', async () => {
    const harness = await RouterTestingHarness.create('/');
    const page = harness.routeNativeElement!;
    expect(page.querySelector('.ring-center strong')?.textContent).toContain('50');

    TestBed.inject(StockStore).adjust('PRD-002', 17);
    harness.detectChanges();
    expect(page.querySelector('.ring-center strong')?.textContent).toContain('67');

    page.querySelector<HTMLButtonElement>('.days button')!.click();
    harness.detectChanges();
    expect(page.querySelector('.day-summary')?.textContent).toContain('24 entrée(s)');
    expect(page.querySelector('.days button')?.getAttribute('aria-pressed')).toBe('true');
  });

  it('preserves the login return URL and the registration action', async () => {
    const harness = await RouterTestingHarness.create('/auth/login?returnUrl=%2Fstocks');
    expect(harness.routeNativeElement?.querySelector('h1')?.textContent).toBe('Sign in');
    harness.routeNativeElement?.querySelector<HTMLButtonElement>('.auth-cta')?.click();
    await harness.fixture.whenStable();
    expect(loginDestination).toBe('/stocks');

    await harness.navigateByUrl('/auth/register');
    expect(harness.routeNativeElement?.querySelector('h1')?.textContent).toBe('Sign up');
    harness.routeNativeElement?.querySelector<HTMLButtonElement>('.auth-cta')?.click();
    await harness.fixture.whenStable();
    expect(registrationStarted).toBe(true);
  });
});

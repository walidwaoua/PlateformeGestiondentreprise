import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './core/auth/auth.service';
import { StockStore } from './features/stock/data-access/stock.store';
import { DashboardDataStore, DashboardSnapshot } from './features/dashboard/data-access/dashboard-data.store';
import { routes } from './app.routes';

describe('Smart Enterprise', () => {
  let loginDestination: string | undefined;
  let registrationStarted: boolean;
  const loggingOut = signal(false);

  const snapshot = (mouseQuantity = 8): DashboardSnapshot => {
    const products = [
      { sku: 'PRD-001', name: 'Clavier mécanique', category: 'Périphériques', quantity: 42, threshold: 20 },
      { sku: 'PRD-002', name: 'Souris sans fil', category: 'Périphériques', quantity: mouseQuantity, threshold: 25 },
      { sku: 'PRD-003', name: 'Écran 27 pouces', category: 'Écrans', quantity: 15, threshold: 10 },
      { sku: 'PRD-004', name: 'Casque audio', category: 'Audio', quantity: 3, threshold: 12 },
      { sku: 'PRD-005', name: 'Dock USB-C', category: 'Connectique', quantity: 60, threshold: 15 },
      { sku: 'PRD-006', name: 'Webcam HD', category: 'Vidéo', quantity: 11, threshold: 15 },
    ];
    return {
      products: products.map((product, index) => ({ ...product, active: true, positions: [{
        id: index + 1, productId: index + 1, sku: product.sku, warehouseId: 1,
        warehouseName: 'Entrepôt principal', quantity: product.quantity, reservedQuantity: 0, minQuantity: product.threshold,
      }] })),
      movements: [24, 18, 32, 12, 28, 40, 22].map((incoming, index) => ({
        date: '2026-12-' + String(index + 1).padStart(2, '0'), incoming, outgoing: index + 1,
      })),
      orders: [], generatedAt: '2026-12-07T10:00:00Z',
    };
  };

  const respond = (data = snapshot(), force = false) => TestBed.inject(HttpTestingController)
    .expectOne(force ? '/api/analytics/dashboard?refresh=true' : '/api/analytics/dashboard').flush(data);

  beforeEach(() => {
    loginDestination = undefined;
    registrationStarted = false;
    loggingOut.set(false);
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: AuthService,
          useValue: {
            isAuthenticated: signal(true).asReadonly(),
            loggingOut: loggingOut.asReadonly(),
            initials: signal('AD').asReadonly(),
            displayName: signal('Admin Demo').asReadonly(),
            username: signal('admin').asReadonly(),
            unavailable: signal(null).asReadonly(),
            hasAnyRole: () => true,
            login: async (returnUrl: string) => { loginDestination = returnUrl; },
            register: async () => { registrationStarted = true; },
            logout: async () => { loggingOut.set(true); },
          },
        },
      ],
    });
  });

  afterEach(() => {
    TestBed.inject(DashboardDataStore).stop();
    TestBed.inject(HttpTestingController).verify();
  });

  it('renders the dashboard and filters the inventory from the toolbar', async () => {
    const harness = await RouterTestingHarness.create('/');
    const loading = harness.routeNativeElement!;
    expect(loading.querySelector('app-loading-screen [role="status"]')?.textContent).toContain('Préparation du tableau de bord');
    expect(loading.querySelector('.workspace')?.hasAttribute('inert')).toBe(true);
    respond();
    await harness.fixture.whenStable();
    harness.detectChanges();
    const page = harness.routeNativeElement!;
    expect(page.querySelector('app-loading-screen')).toBeNull();
    expect(page.querySelector('.workspace')?.hasAttribute('inert')).toBe(false);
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
    respond();
    await harness.fixture.whenStable();
    harness.detectChanges();
    expect(harness.routeNativeElement?.querySelector('h1')?.textContent).toBe('Commandes');
    expect(harness.routeNativeElement?.textContent).toContain('Historique des commandes');
  });

  it('sends stock assistant questions to the authenticated backend', async () => {
    const harness = await RouterTestingHarness.create('/agent-stock');
    respond();
    await harness.fixture.whenStable();
    harness.detectChanges();
    const page = harness.routeNativeElement!;
    const input = page.querySelector<HTMLInputElement>('app-stock-assistant input')!;
    input.value = 'Quel est le stock de DEMO-001 ?';
    input.dispatchEvent(new Event('input'));
    harness.detectChanges();
    page.querySelector<HTMLButtonElement>('app-stock-assistant button[type="submit"]')!.click();
    harness.detectChanges();
    const request = TestBed.inject(HttpTestingController).expectOne('/api/agents/stock/ask');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ question: 'Quel est le stock de DEMO-001 ?' });
    expect(page.querySelector('.message.pending')).not.toBeNull();
    request.flush({ answer: 'DEMO-001 dispose de 23 unités disponibles.' });
    await harness.fixture.whenStable();
    harness.detectChanges();
    expect(page.querySelector('.log')?.textContent).toContain('23 unités disponibles');
    expect(page.querySelector('.message.pending')).toBeNull();
  });

  it('shows the logout loading screen while the session closes', async () => {
    const harness = await RouterTestingHarness.create('/');
    respond();
    await harness.fixture.whenStable();
    harness.detectChanges();
    const page = harness.routeNativeElement!;

    page.querySelector<HTMLButtonElement>('.nav-button')!.click();
    harness.detectChanges();

    expect(page.querySelector('app-loading-screen [role="status"]')?.textContent).toContain('Déconnexion en cours');
    expect(page.querySelector('.workspace')?.hasAttribute('inert')).toBe(true);
  });

  it('updates the stock health and the selected day on the dashboard', async () => {
    const harness = await RouterTestingHarness.create('/');
    respond();
    await harness.fixture.whenStable();
    harness.detectChanges();
    const page = harness.routeNativeElement!;
    expect(page.querySelector('.ring-center strong')?.textContent).toContain('50');

    const register = TestBed.inject(StockStore).registerEntry(2, 17);
    const entry = TestBed.inject(HttpTestingController).expectOne('/api/stock/entries');
    expect(entry.request.body).toEqual({ stockId: 2, quantity: 17 });
    entry.flush(null, { status: 201, statusText: 'Created' });
    await Promise.resolve();
    respond(snapshot(25), true);
    await register;
    harness.detectChanges();
    expect(page.querySelector('.ring-center strong')?.textContent).toContain('67');

    page.querySelector<HTMLButtonElement>('.days button')!.click();
    harness.detectChanges();
    expect(page.querySelector('.day-summary')?.textContent).toContain('24 entrée(s)');
    expect(page.querySelector('.days button')?.getAttribute('aria-pressed')).toBe('true');
  });

  it('shows the empty database without inventing products or orders', async () => {
    const harness = await RouterTestingHarness.create('/');
    respond({ ...snapshot(), products: [], orders: [], movements: snapshot().movements.map(day => ({ ...day, incoming: 0, outgoing: 0 })) });
    await harness.fixture.whenStable();
    harness.detectChanges();
    const page = harness.routeNativeElement!;
    expect(page.querySelector('#inventaire tbody')?.textContent).toContain('Aucun produit enregistré');
    expect(page.textContent).toContain('Aucune commande enregistrée');
    expect(TestBed.inject(StockStore).total()).toBe(0);
  });

  it('allows a retry if the initial dashboard request fails without blocking the workspace', async () => {
    const harness = await RouterTestingHarness.create('/');
    const http = TestBed.inject(HttpTestingController);
    const page = harness.routeNativeElement!;
    http.expectOne('/api/analytics/dashboard').flush(null, { status: 503, statusText: 'Unavailable' });
    await harness.fixture.whenStable();
    harness.detectChanges();
    expect(page.querySelector('app-loading-screen')).toBeNull();
    expect(page.querySelector('.workspace')?.hasAttribute('inert')).toBe(false);
    expect(page.querySelector('.data-notice')?.textContent).toContain('Les services métier ne répondent pas');

    page.querySelector<HTMLButtonElement>('.data-notice button')!.click();
    harness.detectChanges();
    expect(page.querySelector('app-loading-screen')).not.toBeNull();
    respond(snapshot(), true);
    await harness.fixture.whenStable();
    harness.detectChanges();
    expect(page.querySelector('app-loading-screen')).toBeNull();
    expect(page.querySelector('.data-notice')).toBeNull();

    const refresh = TestBed.inject(DashboardDataStore).refresh();
    harness.detectChanges();
    expect(page.querySelector('app-loading-screen')).toBeNull();
    respond(snapshot(), true);
    await refresh;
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

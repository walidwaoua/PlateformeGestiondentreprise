import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { authTokenInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';

describe('authTokenInterceptor', () => {
  let http: HttpClient;
  let requests: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authTokenInterceptor])),
        provideHttpClientTesting(),
        {
          provide: AuthService,
          useValue: { isAuthenticated: () => true, ensureActiveToken: async () => 'test-token' },
        },
      ],
    });
    http = TestBed.inject(HttpClient);
    requests = TestBed.inject(HttpTestingController);
  });

  afterEach(() => requests.verify());

  it('attaches tokens to the configured API path', async () => {
    const pending = firstValueFrom(http.get('/api/stock/DEMO-001'));
    await Promise.resolve();
    const request = requests.expectOne('/api/stock/DEMO-001');
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
    request.flush({});
    await pending;
  });

  it('does not attach tokens to similar paths or other origins', async () => {
    for (const url of ['/api-external', '/api/../external', 'https://example.invalid/api/stock']) {
      const pending = firstValueFrom(http.get(url));
      const request = requests.expectOne(url);
      expect(request.request.headers.has('Authorization')).toBe(false);
      request.flush({});
      await pending;
    }
  });
});

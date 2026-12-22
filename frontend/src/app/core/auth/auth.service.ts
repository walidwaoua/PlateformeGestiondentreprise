import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import Keycloak, { KeycloakProfile } from 'keycloak-js';
import { firstValueFrom } from 'rxjs';

import { authConfig, keycloakRealmUrl } from './auth.config';

interface ProvisionPayload {
  username: string;
  email: string;
  firstName: string;
  lastName: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly returnUrlKey = 'smart-enterprise.auth.returnUrl';
  private readonly logoutLoadingKey = 'smart-enterprise.auth.loggingOut';
  private readonly router = inject(Router);
  private readonly http = inject(HttpClient);
  private readonly keycloak = new Keycloak({
    url: authConfig.authority,
    realm: authConfig.realm,
    clientId: authConfig.clientId,
  });
  private readonly authenticated = signal(false);
  private readonly loggingOutState = signal(false);
  private readonly roleState = signal<readonly string[]>([]);
  private readonly profile = signal<KeycloakProfile | null>(null);
  private readonly unavailableMessage = signal<string | null>(null);
  private refreshHandle: ReturnType<typeof setInterval> | null = null;
  private initialized = false;

  readonly isAuthenticated = this.authenticated.asReadonly();
  readonly loggingOut = this.loggingOutState.asReadonly();
  readonly unavailable = this.unavailableMessage.asReadonly();
  readonly userProfile = this.profile.asReadonly();
  readonly username = computed(() => this.profile()?.username ?? this.profile()?.email ?? '');
  readonly displayName = computed(() => {
    const p = this.profile();
    if (!p) return '';
    const fullName = `${p.firstName ?? ''} ${p.lastName ?? ''}`.trim();
    return fullName || p.username || p.email || '';
  });
  readonly initials = computed(() => {
    const p = this.profile();
    if (!p) return '??';
    const first = p.firstName?.trim().charAt(0) ?? '';
    const last = p.lastName?.trim().charAt(0) ?? '';
    const fallback = p.username?.trim().charAt(0) ?? p.email?.trim().charAt(0) ?? '?';
    return (first + last || fallback).toUpperCase();
  });
  readonly roles = this.roleState.asReadonly();

  async initialize(): Promise<void> {
    if (this.initialized) return;
    this.initialized = true;

    this.keycloak.onTokenExpired = () => {
      void this.refreshToken();
    };

    let authenticated: boolean;
    try {
      authenticated = await this.keycloak.init({
        onLoad: 'check-sso',
        pkceMethod: 'S256',
        checkLoginIframe: false,
        responseMode: 'query',
        redirectUri: `${window.location.origin}/auth/callback`,
        silentCheckSsoRedirectUri: `${window.location.origin}/silent-check-sso.html`,
      });
      this.unavailableMessage.set(null);
    } catch (error) {
      this.authenticated.set(false);
      this.unavailableMessage.set('Keycloak is unavailable. Start the Keycloak container, then refresh this page.');
      console.error('Keycloak initialization failed.', error);
      return;
    } finally {
      sessionStorage.removeItem(this.logoutLoadingKey);
    }

    this.authenticated.set(authenticated);
    this.syncRoles();
    if (authenticated) {
      const claims = this.keycloak.tokenParsed;
      this.profile.set({
        id: claims?.sub ?? '',
        username: claims?.['preferred_username'] as string | undefined,
        email: claims?.['email'] as string | undefined,
        firstName: claims?.['given_name'] as string | undefined,
        lastName: claims?.['family_name'] as string | undefined,
      });
      this.startRefreshTimer();
      await this.provisionCurrentUser();
    }
  }

  async login(returnUrl = '/'): Promise<void> {
    sessionStorage.setItem(this.returnUrlKey, returnUrl);
    await this.startAuthentication(() => this.keycloak.login({ redirectUri: `${window.location.origin}/auth/callback` }));
  }

  async register(returnUrl = '/'): Promise<void> {
    sessionStorage.setItem(this.returnUrlKey, returnUrl);
    await this.startAuthentication(() => this.keycloak.register({ redirectUri: `${window.location.origin}/auth/callback` }));
  }

  async logout(): Promise<void> {
    if (this.loggingOut()) return;
    sessionStorage.setItem(this.logoutLoadingKey, 'true');
    this.loggingOutState.set(true);
    this.stopRefreshTimer();
    this.profile.set(null);
    this.authenticated.set(false);
    this.roleState.set([]);
    try {
      await this.keycloak.logout({ redirectUri: `${window.location.origin}/auth/login` });
    } catch (error) {
      sessionStorage.removeItem(this.logoutLoadingKey);
      this.loggingOutState.set(false);
      throw error;
    }
  }

  async ensureActiveToken(): Promise<string | null> {
    if (!this.authenticated()) return null;
    try {
      await this.keycloak.updateToken(30);
      this.syncRoles();
      return this.keycloak.token ?? null;
    } catch {
      await this.handleSessionExpired();
      return null;
    }
  }

  hasAnyRole(expected: readonly string[]): boolean {
    const currentRoles = this.roles().map(role => role.toUpperCase());
    return expected.some(role => currentRoles.includes(role.toUpperCase()));
  }

  async completeAuthenticationRedirect(returnUrl: string | null): Promise<void> {
    if (!this.authenticated()) {
      await this.initialize();
    }
    if (!this.authenticated()) {
      await this.router.navigateByUrl('/unauthorized');
      return;
    }
    const storedReturnUrl = sessionStorage.getItem(this.returnUrlKey);
    sessionStorage.removeItem(this.returnUrlKey);
    const destination = returnUrl ?? storedReturnUrl;
    await this.router.navigateByUrl(destination && destination.startsWith('/') && !destination.startsWith('//') ? destination : '/');
  }

  private async refreshToken(): Promise<void> {
    try {
      await this.keycloak.updateToken(30);
      this.syncRoles();
    } catch {
      await this.handleSessionExpired();
    }
  }

  private startRefreshTimer(): void {
    this.stopRefreshTimer();
    this.refreshHandle = setInterval(() => {
      void this.refreshToken();
    }, 20_000);
  }

  private stopRefreshTimer(): void {
    if (this.refreshHandle) {
      clearInterval(this.refreshHandle);
      this.refreshHandle = null;
    }
  }

  private async handleSessionExpired(): Promise<void> {
    this.stopRefreshTimer();
    this.authenticated.set(false);
    this.profile.set(null);
    this.roleState.set([]);
    await this.router.navigateByUrl('/unauthorized');
  }

  private syncRoles(): void {
    this.roleState.set(this.authenticated() ? [...(this.keycloak.tokenParsed?.realm_access?.roles ?? [])] : []);
  }

  private async provisionCurrentUser(): Promise<void> {
    const parsed = this.keycloak.tokenParsed;
    const payload: ProvisionPayload = {
      username: (parsed?.['preferred_username'] as string | undefined) ?? '',
      email: (parsed?.['email'] as string | undefined) ?? '',
      firstName: (parsed?.['given_name'] as string | undefined) ?? '',
      lastName: (parsed?.['family_name'] as string | undefined) ?? '',
    };

    if (!payload.username || !payload.email || !payload.firstName || !payload.lastName) {
      return;
    }

    try {
      await firstValueFrom(this.http.put(`${authConfig.trustedApiBaseUrls[0]}/utilisateurs/me/provision`, payload));
    } catch (error) {
      // Authentication and registration can be tested without the optional user microservice.
      console.warn('User profile provisioning is unavailable.', error);
    }
  }

  private async startAuthentication(action: () => Promise<void>): Promise<void> {
    this.unavailableMessage.set(null);
    try {
      await action();
    } catch (error) {
      sessionStorage.removeItem(this.returnUrlKey);
      this.unavailableMessage.set('Could not reach Keycloak. Start the Keycloak container, then try again.');
      console.error('Keycloak authentication could not start.', error);
    }
  }

  get issuer(): string {
    return keycloakRealmUrl;
  }
}

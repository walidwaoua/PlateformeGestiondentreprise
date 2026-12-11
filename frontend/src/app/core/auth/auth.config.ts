export interface AuthRuntimeConfig {
  authority: string;
  realm: string;
  clientId: string;
  audience: string;
  trustedApiBaseUrls: readonly string[];
}

const runtime = globalThis as typeof globalThis & {
  __SMART_ENTERPRISE_AUTH__?: Partial<AuthRuntimeConfig>;
};

const defaults: AuthRuntimeConfig = {
  authority: 'http://localhost:9000',
  realm: 'smart-enterprise',
  clientId: 'smart-enterprise-spa',
  audience: 'smart-enterprise-api',
  trustedApiBaseUrls: ['/api', 'http://localhost:8080/api'],
};

export const authConfig: AuthRuntimeConfig = {
  ...defaults,
  ...runtime.__SMART_ENTERPRISE_AUTH__,
};

export const keycloakRealmUrl = `${authConfig.authority}/realms/${authConfig.realm}`;

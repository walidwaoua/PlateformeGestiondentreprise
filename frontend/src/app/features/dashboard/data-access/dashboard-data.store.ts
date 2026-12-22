import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom, timeout } from 'rxjs';
import { authConfig } from '../../../core/auth/auth.config';

export interface StockPosition {
  id: number;
  productId: number | null;
  sku: string;
  warehouseId: number;
  warehouseName: string;
  quantity: number;
  reservedQuantity: number;
  minQuantity: number;
}

export interface DashboardProduct {
  sku: string;
  name: string;
  category: string;
  active: boolean;
  quantity: number;
  threshold: number;
  positions: readonly StockPosition[];
}

export interface MovementDay {
  date: string;
  incoming: number;
  outgoing: number;
}

export type OrderStatus = 'PENDING' | 'STOCK_RESERVED' | 'CONFIRMED' | 'PROCESSING' |
  'SHIPPED' | 'DELIVERED' | 'CANCELLED' | 'RETURNED';

export interface OrderSummary {
  id: number;
  orderNumber: string;
  customer: string;
  product: string;
  quantity: number;
  status: OrderStatus;
}

export interface DashboardSnapshot {
  products: readonly DashboardProduct[];
  movements: readonly MovementDay[];
  orders: readonly OrderSummary[];
  generatedAt: string;
}

@Injectable({ providedIn: 'root' })
export class DashboardDataStore {
  private readonly http = inject(HttpClient);
  private readonly current = signal<DashboardSnapshot | null>(null);
  private readonly refreshing = signal(false);
  private readonly failure = signal('');
  private requestVersion = 0;
  private interval: ReturnType<typeof setInterval> | undefined;
  private active = false;

  readonly snapshot = this.current.asReadonly();
  readonly loading = this.refreshing.asReadonly();
  readonly error = this.failure.asReadonly();

  start(): void {
    if (this.interval !== undefined) return;
    this.active = true;
    void this.refresh(false);
    this.interval = setInterval(() => {
      if (!this.loading() && !document.hidden) void this.refresh(false);
    }, 30_000);
  }

  stop(): void {
    this.active = false;
    if (this.interval !== undefined) clearInterval(this.interval);
    this.interval = undefined;
    this.requestVersion++;
    this.current.set(null);
    this.refreshing.set(false);
    this.failure.set('');
  }

  async refresh(force = true): Promise<boolean> {
    if (!this.active) return false;
    const version = ++this.requestVersion;
    this.refreshing.set(true);
    try {
      const result = await firstValueFrom(
        this.http.get<DashboardSnapshot>(`${authConfig.trustedApiBaseUrls[0]}/analytics/dashboard`, {
          params: force ? { refresh: 'true' } : {},
        }).pipe(timeout(25_000)),
      );
      if (version === this.requestVersion) {
        this.current.set(result);
        this.failure.set('');
      }
      return true;
    } catch (error: unknown) {
      if (version === this.requestVersion) {
        if (error instanceof HttpErrorResponse && (error.status === 401 || error.status === 403)) {
          this.failure.set('L’accès aux données est refusé. Vérifiez votre session et les droits de votre compte.');
        } else {
          this.failure.set('Les services métier ne répondent pas. Réessayez pour actualiser les données.');
        }
      }
      return false;
    } finally {
      if (version === this.requestVersion) this.refreshing.set(false);
    }
  }
}

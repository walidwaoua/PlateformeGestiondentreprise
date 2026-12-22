import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { authConfig } from '../../../core/auth/auth.config';
import { DashboardDataStore, DashboardProduct } from '../../dashboard/data-access/dashboard-data.store';

export type Product = DashboardProduct;

export function productStatus(product: Product) {
  if (product.quantity === 0 || product.quantity < product.threshold / 2) return { label: 'Critique', tone: 'danger' };
  if (product.quantity < product.threshold) return { label: 'Sous seuil', tone: 'warning' };
  return { label: 'En stock', tone: 'success' };
}

@Injectable({ providedIn: 'root' })
export class StockStore {
  private readonly http = inject(HttpClient);
  readonly data = inject(DashboardDataStore);
  readonly products = computed(() => this.data.snapshot()?.products ?? []);
  readonly movements = computed(() => this.data.snapshot()?.movements ?? []);
  readonly belowThreshold = computed(() => this.products().filter(product => productStatus(product).tone !== 'success'));
  readonly total = computed(() => this.products().reduce((sum, product) => sum + product.quantity, 0));

  async registerEntry(stockId: number, quantity: number): Promise<void> {
    if (!Number.isSafeInteger(stockId) || stockId < 1 || !Number.isSafeInteger(quantity) || quantity < 1) {
      throw new Error('Vérifiez le stock et la quantité.');
    }
    await firstValueFrom(this.http.post<void>(`${authConfig.trustedApiBaseUrls[0]}/stock/entries`, { stockId, quantity }));
    await this.data.refresh();
  }
}

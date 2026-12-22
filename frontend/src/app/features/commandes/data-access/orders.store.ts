import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { authConfig } from '../../../core/auth/auth.config';
import { DashboardDataStore, OrderStatus } from '../../dashboard/data-access/dashboard-data.store';

export interface StockVerification {
  sku: string;
  quantiteDemandee: number;
  quantiteEnStock: number;
  disponible: boolean;
}

export const orderStatusLabels: Record<OrderStatus, string> = {
  PENDING: 'En attente',
  STOCK_RESERVED: 'Stock réservé',
  CONFIRMED: 'Confirmée',
  PROCESSING: 'En préparation',
  SHIPPED: 'Expédiée',
  DELIVERED: 'Livrée',
  CANCELLED: 'Annulée',
  RETURNED: 'Retournée',
};

@Injectable({ providedIn: 'root' })
export class OrdersStore {
  private readonly http = inject(HttpClient);
  readonly data = inject(DashboardDataStore);
  readonly orders = computed(() => this.data.snapshot()?.orders ?? []);
  readonly pending = computed(() => this.orders().filter(order =>
    order.status === 'PENDING' || order.status === 'STOCK_RESERVED').length);

  verifyAvailability(sku: string, quantity: number): Promise<StockVerification> {
    return firstValueFrom(this.http.post<StockVerification>(
      `${authConfig.trustedApiBaseUrls[0]}/commandes/verification-stock`, { sku, quantite: quantity },
    ));
  }
}

import { computed, inject, Injectable, signal } from '@angular/core';
import { StockStore } from '../../stock/data-access/stock.store';

export type OrderStatus = 'En attente' | 'Confirmée' | 'Bloquée';

interface Order {
  id: number;
  customer: string;
  product: string;
  quantity: number;
  status: OrderStatus;
}

@Injectable({ providedIn: 'root' })
export class OrdersStore {
  private readonly stock = inject(StockStore);
  private readonly data = signal<readonly Order[]>([
    { id: 1042, customer: 'Atlas SARL', product: 'Écran 27 pouces', quantity: 4, status: 'En attente' },
    { id: 1041, customer: 'Nova Tech', product: 'Clavier mécanique', quantity: 10, status: 'Confirmée' },
    { id: 1040, customer: 'Média Plus', product: 'Casque audio', quantity: 6, status: 'Bloquée' },
    { id: 1039, customer: 'Atlas SARL', product: 'Dock USB-C', quantity: 12, status: 'Confirmée' },
  ]);
  readonly orders = this.data.asReadonly();
  readonly pending = computed(() => this.orders().filter(order => order.status === 'En attente').length);

  confirm(sku: string, quantity: number): number | null {
    const product = this.stock.products().find(p => p.sku === sku);
    if (!product || !Number.isSafeInteger(quantity) || quantity < 1 || !this.stock.adjust(sku, -quantity)) {
      return null;
    }

    const id = this.orders()[0].id + 1;
    this.data.update(orders => [
      { id, customer: 'Commande interne', product: product.name, quantity, status: 'Confirmée' },
      ...orders,
    ]);
    return id;
  }
}

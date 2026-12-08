import { Component, computed, inject, signal } from '@angular/core';
import { StockStore } from '../../../stock/data-access/stock.store';
import { Icon } from '../../../../shared/ui/icon/icon';
import { OrdersStore } from '../../data-access/orders.store';

@Component({
  selector: 'app-availability',
  imports: [Icon],
  templateUrl: './availability.html',
  styleUrl: './availability.scss',
})
export class Availability {
  protected readonly stock = inject(StockStore);
  private readonly orders = inject(OrdersStore);
  protected readonly sku = signal(this.stock.products()[0].sku);
  protected readonly quantity = signal(10);
  protected readonly notice = signal('');
  protected readonly product = computed(() => this.stock.products().find(p => p.sku === this.sku()));
  protected readonly validQuantity = computed(() => Number.isSafeInteger(this.quantity()) && this.quantity() > 0);
  protected readonly canConfirm = computed(() => this.validQuantity() && (this.product()?.quantity ?? 0) >= this.quantity());

  protected confirm(event: Event) {
    event.preventDefault();
    if (!this.canConfirm()) return;
    const id = this.orders.confirm(this.sku(), this.quantity());
    this.notice.set(id === null ? 'Le stock disponible a changé. Réessayez.' : 'Commande de démonstration #' + id + ' confirmée.');
  }
}

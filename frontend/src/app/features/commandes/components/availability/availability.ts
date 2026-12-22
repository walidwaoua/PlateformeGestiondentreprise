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
  protected readonly selectedSku = signal('');
  protected readonly sku = computed(() => this.stock.products().some(product => product.sku === this.selectedSku())
    ? this.selectedSku() : this.stock.products()[0]?.sku ?? '');
  protected readonly quantity = signal(10);
  protected readonly notice = signal('');
  protected readonly pending = signal(false);
  protected readonly resultAvailable = signal<boolean | null>(null);
  protected readonly product = computed(() => this.stock.products().find(p => p.sku === this.sku()));
  protected readonly validQuantity = computed(() => Number.isSafeInteger(this.quantity()) && this.quantity() > 0 && this.quantity() <= 2147483647);
  protected readonly canVerify = computed(() => this.validQuantity() && Boolean(this.product()?.positions.length) && !this.pending());

  protected resetNotice(): void {
    this.notice.set('');
    this.resultAvailable.set(null);
  }

  protected async verify(event: Event) {
    event.preventDefault();
    if (!this.canVerify()) return;
    this.pending.set(true);
    this.resetNotice();
    try {
      const result = await this.orders.verifyAvailability(this.sku(), this.quantity());
      this.resultAvailable.set(result.disponible);
      this.notice.set(result.disponible ? `Stock suffisant : ${result.quantiteEnStock} unités disponibles.` :
        `Stock insuffisant : ${result.quantiteEnStock} unités disponibles pour ${result.quantiteDemandee} demandées.`);
      void this.stock.data.refresh();
    } catch {
      this.notice.set('La disponibilité n’a pas pu être vérifiée. Réessayez après actualisation.');
      this.resultAvailable.set(false);
    } finally {
      this.pending.set(false);
    }
  }
}

import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { productStatus, StockStore } from '../../../stock/data-access/stock.store';
import { Icon } from '../../../../shared/ui/icon/icon';

@Component({
  selector: 'app-stock-health',
  imports: [RouterLink, Icon],
  templateUrl: './stock-health.html',
  styleUrl: './stock-health.scss',
})
export class StockHealth {
  private readonly stock = inject(StockStore);
  protected readonly ready = computed(() => this.stock.data.snapshot() !== null);
  protected readonly summary = computed(() => {
    const products = this.stock.products();
    const healthy = products.filter(product => productStatus(product).tone === 'success').length;
    const critical = products.filter(product => productStatus(product).tone === 'danger').length;
    const warning = products.length - healthy - critical;
    const total = products.length;
    const healthyPercent = total ? healthy / total * 100 : 0;
    const warningEnd = total ? (healthy + warning) / total * 100 : 0;

    return { total, healthy, warning, critical, healthyPercent, warningEnd };
  });
}

import { Component, computed, inject } from '@angular/core';
import { StockAssistant } from '../../../agent-stock/components/stock-assistant/stock-assistant';
import { Availability } from '../../../commandes/components/availability/availability';
import { RecentOrders } from '../../../commandes/components/recent-orders/recent-orders';
import { OrdersStore } from '../../../commandes/data-access/orders.store';
import { Inventory } from '../../../stock/components/inventory/inventory';
import { StockEntry } from '../../../stock/components/stock-entry/stock-entry';
import { StockStore } from '../../../stock/data-access/stock.store';
import { Icon, IconName } from '../../../../shared/ui/icon/icon';
import { StockMovements } from '../../components/stock-movements/stock-movements';
import { StockHealth } from '../../components/stock-health/stock-health';

interface Metric {
  label: string;
  value: number;
  hint: string;
  tone: string;
  icon: IconName;
  series: readonly number[];
  seriesLabel: string;
}

@Component({
  imports: [Icon, StockMovements, StockHealth, Availability, Inventory, StockEntry, RecentOrders, StockAssistant],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export default class Dashboard {
  private readonly stock = inject(StockStore);
  private readonly orders = inject(OrdersStore);
  protected readonly metrics = computed<readonly Metric[]>(() => {
    const products = this.stock.products();
    const categories = [...new Set(products.map(product => product.category))];
    const orders = this.orders.orders();
    const alerts = this.stock.belowThreshold().length;
    return [
      { label: 'Produits actifs', value: products.length, hint: categories.length + ' catégories', tone: 'blue', icon: 'box',
        series: categories.map(category => products.filter(product => product.category === category).length), seriesLabel: 'Références par catégorie' },
      { label: 'Unités en stock', value: this.stock.total(), hint: 'Toutes références', tone: 'success', icon: 'stock',
        series: products.map(product => product.quantity), seriesLabel: 'Quantités par référence' },
      { label: 'Sous seuil d’alerte', value: alerts, hint: 'Sur ' + products.length + ' références', tone: 'warning', icon: 'warning',
        series: products.map(product => product.quantity < product.threshold ? 1 : 0), seriesLabel: 'Références sous seuil' },
      { label: 'Commandes en attente', value: this.orders.pending(), hint: 'Sur ' + orders.length + ' commandes', tone: 'violet', icon: 'clock',
        series: ['En attente', 'Confirmée', 'Bloquée'].map(status => orders.filter(order => order.status === status).length), seriesLabel: 'Commandes par statut' },
    ];
  });

  protected barHeight(value: number, series: readonly number[]): number {
    return value / Math.max(1, ...series) * 100;
  }
}

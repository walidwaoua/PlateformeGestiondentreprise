import { Component, computed, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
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
import { DashboardDataStore } from '../../data-access/dashboard-data.store';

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
  imports: [DatePipe, Icon, StockMovements, StockHealth, Availability, Inventory, StockEntry, RecentOrders, StockAssistant],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export default class Dashboard {
  private readonly stock = inject(StockStore);
  private readonly orders = inject(OrdersStore);
  protected readonly data = inject(DashboardDataStore);
  protected readonly metrics = computed<readonly Metric[]>(() => {
    const products = this.stock.products();
    const activeProducts = products.filter(product => product.active);
    const categories = [...new Set(activeProducts.map(product => product.category))];
    const orders = this.orders.orders();
    const alertSkus = new Set(this.stock.belowThreshold().map(product => product.sku));
    return [
      { label: 'Produits actifs', value: activeProducts.length, hint: categories.length + ' catégories', tone: 'blue', icon: 'box',
        series: categories.map(category => activeProducts.filter(product => product.category === category).length).sort((a, b) => b - a).slice(0, 8), seriesLabel: 'Principales catégories' },
      { label: 'Unités en stock', value: this.stock.total(), hint: 'Toutes références', tone: 'success', icon: 'stock',
        series: products.map(product => product.quantity).sort((a, b) => b - a).slice(0, 8), seriesLabel: 'Principales quantités disponibles' },
      { label: 'Alertes de stock', value: alertSkus.size, hint: 'Sur ' + products.length + ' références', tone: 'warning', icon: 'warning',
        series: products.map(product => alertSkus.has(product.sku) ? 1 : 0).sort((a, b) => b - a).slice(0, 8), seriesLabel: 'Références en alerte' },
      { label: 'Commandes en attente', value: this.orders.pending(), hint: 'Sur ' + orders.length + ' commandes', tone: 'violet', icon: 'clock',
        series: ['PENDING', 'STOCK_RESERVED', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'RETURNED'].map(status => orders.filter(order => order.status === status).length), seriesLabel: 'Commandes par statut' },
    ];
  });

  protected barHeight(value: number, series: readonly number[]): number {
    return value / Math.max(1, ...series) * 100;
  }
}

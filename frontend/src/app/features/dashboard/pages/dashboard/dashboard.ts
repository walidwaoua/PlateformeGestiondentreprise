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

@Component({
  imports: [Icon, StockMovements, Availability, Inventory, StockEntry, RecentOrders, StockAssistant],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export default class Dashboard {
  private readonly stock = inject(StockStore);
  private readonly orders = inject(OrdersStore);
  protected readonly metrics = computed<readonly { label: string; value: number; hint: string; tone: string; icon: IconName }[]>(() => [
    { label: 'Produits actifs', value: this.stock.products().length, hint: 'Références dans l’inventaire', tone: 'blue', icon: 'box' },
    { label: 'Unités en stock', value: this.stock.total(), hint: 'Toutes références confondues', tone: 'success', icon: 'stock' },
    { label: 'Sous seuil d’alerte', value: this.stock.belowThreshold().length, hint: 'À réapprovisionner', tone: 'warning', icon: 'warning' },
    { label: 'Commandes en attente', value: this.orders.pending(), hint: 'À confirmer', tone: 'violet', icon: 'clock' },
  ]);
}

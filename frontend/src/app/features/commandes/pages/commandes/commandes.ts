import { Component } from '@angular/core';
import { Availability } from '../../components/availability/availability';
import { RecentOrders } from '../../components/recent-orders/recent-orders';

@Component({
  imports: [Availability, RecentOrders],
  template: `
    <header class="page-heading"><div><h1>Commandes</h1><p>Vérifiez les quantités et retrouvez les commandes de démonstration.</p></div></header>
    <div class="order-layout"><app-recent-orders [compact]="false" /><app-availability /></div>
  `,
  styles: [`
    .order-layout { display: grid; grid-template-columns: minmax(0, 1.6fr) minmax(280px, 1fr); gap: 16px; align-items: start; }
    @media (max-width: 950px) and (min-width: 851px), (max-width: 690px) {
      .order-layout { grid-template-columns: minmax(0, 1fr); }
    }
  `],
})
export default class Commandes {}

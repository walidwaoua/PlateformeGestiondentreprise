import { Component } from '@angular/core';
import { Icon } from '../../../../shared/ui/icon/icon';
import { Inventory } from '../../components/inventory/inventory';
import { StockEntry } from '../../components/stock-entry/stock-entry';

@Component({
  imports: [Icon, Inventory, StockEntry],
  template: `
    <header class="page-heading">
      <div><h1>Stocks</h1><p>Consultez les quantités disponibles et les seuils d’alerte.</p></div>
      <div class="actions">
        <button class="button" type="button" (click)="inventory.exportCsv()"><app-icon name="download" /> Exporter</button>
        <button class="button primary" type="button" (click)="entry.open()"><app-icon name="plus" /> Entrée de stock</button>
      </div>
    </header>
    <app-stock-entry #entry />
    @if (entry.message()) { <p class="stock-notice" role="status">{{ entry.message() }}</p> }
    <app-inventory #inventory />
  `,
  styles: ['.stock-notice { margin-bottom: 14px; color: var(--success); }'],
})
export default class StockPage {}

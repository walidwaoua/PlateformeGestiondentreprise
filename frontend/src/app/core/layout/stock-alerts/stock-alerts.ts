import { Component, inject, model } from '@angular/core';
import { RouterLink } from '@angular/router';
import { StockStore } from '../../../features/stock/data-access/stock.store';
import { Icon } from '../../../shared/ui/icon/icon';

@Component({
  selector: 'app-stock-alerts',
  imports: [RouterLink, Icon],
  templateUrl: './stock-alerts.html',
  styleUrl: './stock-alerts.scss',
})
export class StockAlerts {
  protected readonly stock = inject(StockStore);
  readonly open = model(false);
}

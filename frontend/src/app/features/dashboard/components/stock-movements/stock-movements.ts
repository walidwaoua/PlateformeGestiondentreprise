import { Component, computed, inject } from '@angular/core';
import { StockStore } from '../../../stock/data-access/stock.store';

@Component({
  selector: 'app-stock-movements',
  templateUrl: './stock-movements.html',
  styleUrl: './stock-movements.scss',
})
export class StockMovements {
  private readonly stock = inject(StockStore);
  protected readonly days = computed(() => {
    const { entries, exits } = this.stock.today();
    return [
      { day: 'Lun', incoming: 24, outgoing: 14 }, { day: 'Mar', incoming: 18, outgoing: 22 },
      { day: 'Mer', incoming: 32, outgoing: 18 }, { day: 'Jeu', incoming: 12, outgoing: 20 },
      { day: 'Ven', incoming: 28, outgoing: 16 }, { day: 'Sam', incoming: 40, outgoing: 26 },
      { day: 'Dim', incoming: 22 + entries, outgoing: 30 + exits },
    ];
  });
  protected readonly max = computed(() => Math.ceil(Math.max(40, ...this.days().flatMap(d => [d.incoming, d.outgoing])) / 4) * 4);
  protected readonly ticks = computed(() => [this.max(), this.max() * .75, this.max() * .5, this.max() * .25, 0]);
}

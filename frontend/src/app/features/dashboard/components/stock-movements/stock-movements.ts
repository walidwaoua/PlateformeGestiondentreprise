import { Component, computed, inject, signal } from '@angular/core';
import { StockStore } from '../../../stock/data-access/stock.store';

interface Point {
  x: number;
  y: number;
}

@Component({
  selector: 'app-stock-movements',
  templateUrl: './stock-movements.html',
  styleUrl: './stock-movements.scss',
})
export class StockMovements {
  private readonly stock = inject(StockStore);
  private readonly chartWidth = 640;
  private readonly chartHeight = 176;
  protected readonly selected = signal(6);
  protected readonly days = computed(() => {
    const observed = this.stock.movements();
    const days = observed.length === 7 ? observed : Array.from({ length: 7 }, (_, index) => {
      const date = new Date();
      date.setUTCDate(date.getUTCDate() - 6 + index);
      return { date: date.toISOString().slice(0, 10), incoming: 0, outgoing: 0 };
    });
    const label = new Intl.DateTimeFormat('fr-FR', { weekday: 'short', timeZone: 'UTC' });
    return days.map(day => ({ ...day, day: label.format(new Date(day.date + 'T00:00:00Z')) }));
  });
  protected readonly ready = computed(() => this.stock.data.snapshot() !== null);
  protected readonly max = computed(() => Math.ceil(Math.max(4, ...this.days().flatMap(day => [day.incoming, day.outgoing])) / 4) * 4);
  protected readonly ticks = computed(() => [this.max(), this.max() * .75, this.max() * .5, this.max() * .25, 0]);

  protected readonly totals = computed(() => this.days().reduce((total, day) => ({
    incoming: total.incoming + day.incoming,
    outgoing: total.outgoing + day.outgoing,
  }), { incoming: 0, outgoing: 0 }));
  protected readonly selectedDay = computed(() => this.days()[this.selected()]);
  protected readonly incomingPoints = computed(() => this.points('incoming'));
  protected readonly outgoingPoints = computed(() => this.points('outgoing'));
  protected readonly incomingLine = computed(() => this.line(this.incomingPoints()));
  protected readonly outgoingLine = computed(() => this.line(this.outgoingPoints()));
  protected readonly incomingArea = computed(() => this.area(this.incomingPoints(), this.incomingLine()));
  protected readonly outgoingArea = computed(() => this.area(this.outgoingPoints(), this.outgoingLine()));

  private points(series: 'incoming' | 'outgoing'): Point[] {
    const days = this.days();
    return days.map((day, index) => ({
      x: (index + .5) * this.chartWidth / days.length,
      y: this.chartHeight - day[series] / this.max() * this.chartHeight,
    }));
  }

  // A horizontal tangent at each point keeps the curve within the observed values.
  private line(points: readonly Point[]): string {
    const [first, ...rest] = points;
    let path = `M ${first.x} ${first.y}`;
    for (let index = 0; index < rest.length; index++) {
      const previous = points[index];
      const current = rest[index];
      const middle = (previous.x + current.x) / 2;
      path += ` C ${middle} ${previous.y}, ${middle} ${current.y}, ${current.x} ${current.y}`;
    }
    return path;
  }

  private area(points: readonly Point[], line: string): string {
    const first = points[0];
    const last = points[points.length - 1];
    return `${line} L ${last.x} ${this.chartHeight} L ${first.x} ${this.chartHeight} Z`;
  }
}

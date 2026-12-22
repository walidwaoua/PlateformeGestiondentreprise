import { Component, computed, inject, input, signal } from '@angular/core';
import { WorkspaceStore } from '../../../../core/layout/workspace.store';
import { productStatus, StockStore } from '../../data-access/stock.store';

@Component({
  selector: 'app-inventory',
  templateUrl: './inventory.html',
  styleUrl: './inventory.scss',
})
export class Inventory {
  protected readonly stock = inject(StockStore);
  private readonly workspace = inject(WorkspaceStore);
  readonly title = input('Inventaire');
  protected readonly productStatus = productStatus;
  protected readonly filter = signal<'all' | 'low' | 'ok'>('all');
  protected readonly filters = [
    { value: 'all', label: 'Tous' }, { value: 'low', label: 'Sous seuil' }, { value: 'ok', label: 'En stock' },
  ] as const;
  protected readonly products = computed(() => {
    const query = this.normalize(this.workspace.search().trim());
    return this.stock.products().filter(product => {
      const matches = this.normalize(product.name + ' ' + product.sku + ' ' + product.category).includes(query);
      const belowThreshold = productStatus(product).tone !== 'success';
      return matches && (this.filter() === 'all' || (this.filter() === 'low' ? belowThreshold : !belowThreshold));
    });
  });

  private normalize(value: string) {
    return value.toLocaleLowerCase('fr').normalize('NFD').replace(/\p{Diacritic}/gu, '');
  }

  exportCsv() {
    const escape = (value: string | number) => {
      const text = String(value);
      const safe = /^[=+@\-]/.test(text) ? "'" + text : text;
      return '"' + safe.replaceAll('"', '""') + '"';
    };
    const rows = this.products().map(product => [
      product.sku, product.name, product.category, product.quantity, product.threshold,
    ].map(escape).join(';'));
    const file = new Blob(['\uFEFF' + ['Référence;Produit;Catégorie;Stock;Seuil', ...rows].join('\r\n')], { type: 'text/csv;charset=utf-8' });
    const url = URL.createObjectURL(file);
    const download = document.createElement('a');
    download.href = url;
    download.download = 'inventaire-smart-enterprise.csv';
    download.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
  }
}

import { Component, ElementRef, computed, inject, signal, viewChild } from '@angular/core';
import { StockStore } from '../../data-access/stock.store';
import { Icon } from '../../../../shared/ui/icon/icon';

@Component({
  selector: 'app-stock-entry',
  imports: [Icon],
  template: `
    <dialog #dialog aria-labelledby="entry-title">
      <form (submit)="save($event, units.valueAsNumber)">
        <div class="dialog-heading">
          <h2 id="entry-title">Entrée de stock</h2>
          <button class="icon-button" type="button" aria-label="Fermer" (click)="dialog.close()" [disabled]="saving()"><app-icon name="close" /></button>
        </div>
        <label class="field">Produit
          <select #product required [value]="selectedSku()" (change)="selectProduct(product.value)" [disabled]="saving()">
            @for (item of availableProducts(); track item.sku) {
              <option [value]="item.sku">{{ item.name }} · {{ item.sku }}</option>
            } @empty {
              <option value="">Aucun stock configuré</option>
            }
          </select>
        </label>
        <label class="field">Entrepôt
          <select #warehouse required [value]="selectedStockId() ?? ''" (change)="selectedStockId.set(warehouse.value ? +warehouse.value : null)" [disabled]="saving()">
            @for (position of positions(); track position.id) {
              <option [value]="position.id">{{ position.warehouseName }} · {{ position.quantity - position.reservedQuantity }} disponibles</option>
            } @empty { <option value="">Aucun entrepôt disponible</option> }
          </select>
        </label>
        <label class="field">Quantité à ajouter <input #units type="number" min="1" max="2147483647" step="1" value="1" required [disabled]="saving()"></label>
        @if (error()) { <p role="alert">{{ error() }}</p> }
        <button class="button primary" type="submit" [disabled]="saving() || selectedStockId() === null">{{ saving() ? 'Enregistrement…' : 'Enregistrer l’entrée' }}</button>
      </form>
    </dialog>
  `,
  styles: [`
    dialog { width: min(410px, calc(100% - 28px)); padding: 20px; border: 1px solid var(--line); border-radius: 14px; background: var(--surface); color: var(--ink); box-shadow: var(--overlay-shadow); }
    dialog::backdrop { background: #0d152b80; }
    form { display: grid; gap: 13px; }
    .dialog-heading { display: flex; align-items: center; justify-content: space-between; gap: 10px; }
    h2 { font-size: 18px; }
    p { color: var(--danger); }
  `],
})
export class StockEntry {
  protected readonly stock = inject(StockStore);
  protected readonly error = signal('');
  protected readonly saving = signal(false);
  protected readonly selectedSku = signal('');
  protected readonly selectedStockId = signal<number | null>(null);
  protected readonly availableProducts = computed(() => this.stock.products().filter(product => product.positions.length));
  protected readonly positions = computed(() => this.availableProducts().find(product => product.sku === this.selectedSku())?.positions ?? []);
  readonly message = signal('');
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  open() {
    this.error.set('');
    this.message.set('');
    const panel = this.dialog().nativeElement;
    panel.querySelector('form')?.reset();
    this.selectProduct(this.availableProducts()[0]?.sku ?? '');
    if (!this.availableProducts().length) {
      this.error.set('Aucun stock associé à un entrepôt. Configurez d’abord une référence de stock.');
    }
    panel.showModal();
  }

  protected selectProduct(sku: string) {
    this.selectedSku.set(sku);
    this.selectedStockId.set(this.positions()[0]?.id ?? null);
  }

  protected async save(event: Event, quantity: number) {
    event.preventDefault();
    if (this.saving()) return;
    const stockId = this.selectedStockId();
    if (stockId === null || !Number.isSafeInteger(quantity) || quantity < 1 || quantity > 2147483647) {
      this.error.set('Vérifiez le produit et saisissez une quantité entière positive.');
      return;
    }
    this.saving.set(true);
    this.error.set('');
    try {
      await this.stock.registerEntry(stockId, quantity);
      this.message.set(`Entrée enregistrée · +${quantity} unités.`);
      this.dialog().nativeElement.close();
    } catch {
      this.error.set('L’entrée n’a pas pu être confirmée. Actualisez les données avant de réessayer.');
    } finally {
      this.saving.set(false);
    }
  }
}

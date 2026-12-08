import { Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { StockStore } from '../../data-access/stock.store';
import { Icon } from '../../../../shared/ui/icon/icon';

@Component({
  selector: 'app-stock-entry',
  imports: [Icon],
  template: `
    <dialog #dialog aria-labelledby="entry-title">
      <form (submit)="save($event, product.value, units.valueAsNumber)">
        <div class="dialog-heading">
          <h2 id="entry-title">Entrée de stock</h2>
          <button class="icon-button" type="button" aria-label="Fermer" (click)="dialog.close()"><app-icon name="close" /></button>
        </div>
        <label class="field">Produit
          <select #product required>
            @for (item of stock.products(); track item.sku) {
              <option [value]="item.sku">{{ item.name }} · {{ item.sku }}</option>
            }
          </select>
        </label>
        <label class="field">Quantité à ajouter <input #units type="number" min="1" step="1" value="1" required></label>
        @if (error()) { <p role="alert">{{ error() }}</p> }
        <button class="button primary" type="submit">Enregistrer l’entrée</button>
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
  readonly message = signal('');
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  open() {
    this.error.set('');
    this.message.set('');
    const panel = this.dialog().nativeElement;
    panel.querySelector('form')?.reset();
    panel.showModal();
  }

  protected save(event: Event, sku: string, quantity: number) {
    event.preventDefault();
    if (quantity < 1 || !this.stock.adjust(sku, quantity)) {
      this.error.set('Vérifiez le produit et saisissez une quantité entière positive.');
      return;
    }
    this.message.set(`Entrée enregistrée dans la démonstration · +${quantity} unités.`);
    this.dialog().nativeElement.close();
  }
}

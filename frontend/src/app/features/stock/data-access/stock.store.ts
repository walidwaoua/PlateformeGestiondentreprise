import { computed, Injectable, signal } from '@angular/core';

export interface Product {
  sku: string;
  name: string;
  category: string;
  quantity: number;
  threshold: number;
}

const initialProducts: readonly Product[] = [
  { sku: 'PRD-001', name: 'Clavier mécanique', category: 'Périphériques', quantity: 42, threshold: 20 },
  { sku: 'PRD-002', name: 'Souris sans fil', category: 'Périphériques', quantity: 8, threshold: 25 },
  { sku: 'PRD-003', name: 'Écran 27 pouces', category: 'Écrans', quantity: 15, threshold: 10 },
  { sku: 'PRD-004', name: 'Casque audio', category: 'Audio', quantity: 3, threshold: 12 },
  { sku: 'PRD-005', name: 'Dock USB-C', category: 'Connectique', quantity: 60, threshold: 15 },
  { sku: 'PRD-006', name: 'Webcam HD', category: 'Vidéo', quantity: 11, threshold: 15 },
];

export function productStatus(product: Product) {
  if (product.quantity < product.threshold / 2) return { label: 'Critique', tone: 'danger' };
  if (product.quantity < product.threshold) return { label: 'Sous seuil', tone: 'warning' };
  return { label: 'En stock', tone: 'success' };
}

@Injectable({ providedIn: 'root' })
export class StockStore {
  private readonly inventory = signal(initialProducts);
  private readonly movements = signal({ entries: 0, exits: 0 });
  readonly products = this.inventory.asReadonly();
  readonly today = this.movements.asReadonly();
  readonly belowThreshold = computed(() => this.products().filter(p => p.quantity < p.threshold));
  readonly total = computed(() => this.products().reduce((sum, p) => sum + p.quantity, 0));

  adjust(sku: string, change: number): boolean {
    const product = this.inventory().find(p => p.sku === sku);
    if (!product || !Number.isSafeInteger(change) || change === 0) return false;
    const quantity = product.quantity + change;
    if (!Number.isSafeInteger(quantity) || quantity < 0) return false;

    this.inventory.update(products => products.map(p => p.sku === sku ? { ...p, quantity } : p));
    this.movements.update(({ entries, exits }) => ({
      entries: entries + Math.max(change, 0),
      exits: exits + Math.max(-change, 0),
    }));
    return true;
  }
}

import { Component } from '@angular/core';
import { Inventory } from '../../../stock/components/inventory/inventory';

@Component({
  imports: [Inventory],
  template: `
    <header class="page-heading"><div><h1>Catalogue</h1><p>Retrouvez les références de produit et leurs catégories.</p></div></header>
    <app-inventory title="Références du catalogue" />
  `,
})
export default class Catalogue {}

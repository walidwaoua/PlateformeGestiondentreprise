import { Component } from '@angular/core';
import { StockAssistant } from '../../components/stock-assistant/stock-assistant';

@Component({
  imports: [StockAssistant],
  template: `
    <header class="page-heading"><div><h1>Agent de stock</h1><p>Interrogez l’inventaire de démonstration sur les seuils d’alerte et les risques de rupture.</p></div></header>
    <app-stock-assistant />
  `,
  styles: [':host { display: block; max-width: 720px; }'],
})
export default class AgentStock {}

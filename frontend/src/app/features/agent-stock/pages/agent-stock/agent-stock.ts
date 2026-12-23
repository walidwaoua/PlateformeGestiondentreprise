import { Component } from '@angular/core';
import { StockAssistant } from '../../components/stock-assistant/stock-assistant';

@Component({
  imports: [StockAssistant],
  template: `
    <header class="page-heading"><div><h1>Agent de stock</h1><p>Consultez les quantités disponibles, les alertes et les entrepôts avec votre assistant IA.</p></div></header>
    <app-stock-assistant />
  `,
  styles: [':host { display: block; max-width: 720px; }'],
})
export default class AgentStock {}

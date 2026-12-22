import { afterNextRender, Component, ElementRef, inject, Injector, signal, viewChild } from '@angular/core';
import { productStatus, StockStore } from '../../../stock/data-access/stock.store';
import { Icon } from '../../../../shared/ui/icon/icon';

@Component({
  selector: 'app-stock-assistant',
  imports: [Icon],
  templateUrl: './stock-assistant.html',
  styleUrl: './stock-assistant.scss',
})
export class StockAssistant {
  private readonly stock = inject(StockStore);
  private readonly injector = inject(Injector);
  private readonly log = viewChild.required<ElementRef<HTMLDivElement>>('log');
  protected readonly suggestions = ['Produits sous seuil ?', 'Ruptures imminentes ?'];
  protected readonly question = signal('');
  protected readonly messages = signal([{ role: 'assistant', body: 'Quels produits veux-tu vérifier ? Je peux résumer les alertes ou repérer les risques de rupture.' }]);

  protected send(event: Event) {
    event.preventDefault();
    this.ask(this.question());
  }

  protected ask(rawQuestion: string) {
    const question = rawQuestion.trim();
    if (!question) return;
    const answer = this.answer(question);
    this.messages.update(messages => [...messages, { role: 'user', body: question }, { role: 'assistant', body: answer }]);
    this.question.set('');
    afterNextRender(() => {
      const element = this.log().nativeElement;
      element.scrollTop = element.scrollHeight;
    }, { injector: this.injector });
  }

  private answer(question: string) {
    if (!this.stock.data.snapshot() || this.stock.data.error()) {
      return 'Les données de stock doivent être actualisées avant de pouvoir analyser les alertes.';
    }
    if (!this.stock.products().length) return 'Aucun produit n’est encore enregistré dans l’inventaire.';
    if (/rupture|imminent/i.test(question)) {
      const critical = this.stock.belowThreshold().filter(product => productStatus(product).tone === 'danger');
      return critical.length
        ? 'Risques de rupture · ' + critical.map(p => p.name + ' (' + p.quantity + ' unités)').join(', ') + '.'
        : 'Aucun produit en stock critique.';
    }
    if (/seuil|alerte|réappro/i.test(question)) {
      const low = this.stock.belowThreshold();
      return low.length
        ? 'Références sous seuil · ' + low.map(p => p.name + ' (' + p.quantity + '/' + p.threshold + ')').join(', ') + '.'
        : 'Tous les produits sont au-dessus de leur seuil ou à leur seuil.';
    }
    return 'Je peux répondre aux questions sur les seuils de stock et les risques de rupture.';
  }
}

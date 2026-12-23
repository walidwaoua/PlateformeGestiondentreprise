import { HttpErrorResponse } from '@angular/common/http';
import { afterNextRender, Component, DestroyRef, ElementRef, inject, Injector, signal, viewChild } from '@angular/core';
import { StockAgentApi } from '../../data-access/stock-agent.api';
import { Icon } from '../../../../shared/ui/icon/icon';

@Component({
  selector: 'app-stock-assistant',
  imports: [Icon],
  templateUrl: './stock-assistant.html',
  styleUrl: './stock-assistant.scss',
})
export class StockAssistant {
  private readonly agent = inject(StockAgentApi);
  private readonly injector = inject(Injector);
  private readonly destroyRef = inject(DestroyRef);
  private readonly log = viewChild.required<ElementRef<HTMLDivElement>>('log');
  protected readonly suggestions = ['Produits sous seuil ?', 'Quels produits sont en rupture ?', 'Où se trouve DEMO-001 ?'];
  protected readonly question = signal('');
  protected readonly pending = signal(false);
  protected readonly error = signal('');
  protected readonly messages = signal([{ role: 'assistant', body: 'Quels produits veux-tu vérifier ? Je peux consulter leurs quantités disponibles, les alertes et les entrepôts.' }]);

  protected send(event: Event) {
    event.preventDefault();
    void this.ask(this.question());
  }

  protected async ask(rawQuestion: string): Promise<void> {
    const question = rawQuestion.trim();
    if (!question || question.length > 2000 || this.pending()) return;
    this.messages.update(messages => [...messages, { role: 'user', body: question }]);
    this.question.set('');
    this.error.set('');
    this.pending.set(true);
    this.scrollToLatest();
    try {
      const response = await this.agent.ask(question);
      if (!this.destroyRef.destroyed) {
        this.messages.update(messages => [...messages, { role: 'assistant', body: response.answer }]);
      }
    } catch (error: unknown) {
      if (!this.destroyRef.destroyed) {
        const denied = error instanceof HttpErrorResponse && (error.status === 401 || error.status === 403);
        this.error.set(denied ? 'Vérifiez votre session et vos droits d’accès.' :
          'L’agent IA est indisponible. Vérifiez Ollama, le modèle local et le service Agents IA, puis réessayez.');
        this.question.set(question);
      }
    } finally {
      if (!this.destroyRef.destroyed) {
        this.pending.set(false);
        this.scrollToLatest();
      }
    }
  }

  private scrollToLatest(): void {
    afterNextRender(() => {
      const element = this.log().nativeElement;
      element.scrollTop = element.scrollHeight;
    }, { injector: this.injector });
  }
}

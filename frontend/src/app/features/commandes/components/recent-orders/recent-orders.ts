import { Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Icon } from '../../../../shared/ui/icon/icon';
import { OrdersStore } from '../../data-access/orders.store';

@Component({
  selector: 'app-recent-orders',
  imports: [RouterLink, Icon],
  template: `
    <section class="panel">
      <div class="panel-heading">
        <div><h2>{{ compact() ? 'Commandes récentes' : 'Historique des commandes' }}</h2><p>{{ orders().length }} commandes affichées</p></div>
        @if (compact()) { <a class="button" routerLink="/commandes">Tout voir <app-icon name="arrow" /></a> }
      </div>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th scope="col">Commande</th><th scope="col">Client</th><th scope="col">Produit</th><th scope="col">Qté</th><th scope="col">Statut</th></tr></thead>
          <tbody>
            @for (order of orders(); track order.id) {
              <tr>
                <td class="muted">#{{ order.id }}</td><td><strong>{{ order.customer }}</strong></td><td>{{ order.product }}</td><td>{{ order.quantity }}</td>
                <td><span class="chip status" [class.success]="order.status === 'Confirmée'" [class.danger]="order.status === 'Bloquée'">{{ order.status }}</span></td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    </section>
  `,
  styles: [':host { display: block; min-width: 0; }'],
})
export class RecentOrders {
  private readonly store = inject(OrdersStore);
  readonly compact = input(true);
  protected readonly orders = computed(() => this.compact() ? this.store.orders().slice(0, 4) : this.store.orders());
}

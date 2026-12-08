import { Component, inject } from '@angular/core';
import { WorkspaceStore } from '../../../../core/layout/workspace.store';
import { Icon } from '../../../../shared/ui/icon/icon';

@Component({
  imports: [Icon],
  template: `
    <header class="page-heading"><div><h1>Paramètres</h1><p>Personnalisez l’affichage de votre espace de travail.</p></div></header>
    <section class="panel panel-heading" aria-label="Apparence">
      <div><h2>Apparence</h2><p>Thème actuel · {{ workspace.dark() ? 'Sombre' : 'Clair' }}</p></div>
      <button class="button" type="button" (click)="workspace.toggleTheme()">
        <app-icon [name]="workspace.dark() ? 'sun' : 'moon'" />
        {{ workspace.dark() ? 'Utiliser le thème clair' : 'Utiliser le thème sombre' }}
      </button>
    </section>
  `,
  styles: [':host { display: block; max-width: 720px; } .panel { padding-bottom: 17px; }'],
})
export default class Parametres {
  protected readonly workspace = inject(WorkspaceStore);
}

import { Routes } from '@angular/router';
import { Workspace } from './core/layout/workspace';

export const routes: Routes = [
  {
    path: '',
    component: Workspace,
    children: [
      { path: '', title: 'Tableau de bord · Smart Enterprise', loadComponent: () => import('./features/dashboard/pages/dashboard/dashboard') },
      { path: 'catalogue', title: 'Catalogue · Smart Enterprise', loadComponent: () => import('./features/catalogue/pages/catalogue/catalogue') },
      { path: 'stocks', title: 'Stocks · Smart Enterprise', loadComponent: () => import('./features/stock/pages/stock/stock') },
      { path: 'commandes', title: 'Commandes · Smart Enterprise', loadComponent: () => import('./features/commandes/pages/commandes/commandes') },
      { path: 'agent-stock', title: 'Agent de stock · Smart Enterprise', loadComponent: () => import('./features/agent-stock/pages/agent-stock/agent-stock') },
      { path: 'parametres', title: 'Paramètres · Smart Enterprise', loadComponent: () => import('./features/parametres/pages/parametres/parametres') },
      { path: '**', redirectTo: '' },
    ],
  },
];

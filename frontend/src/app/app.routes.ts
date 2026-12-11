import { Routes } from '@angular/router';
import { Workspace } from './core/layout/workspace';
import { authGuard, roleGuard } from './core/auth/auth.guards';

export const routes: Routes = [
  { path: 'auth/login', title: 'Sign In · Smart Enterprise', loadComponent: () => import('./features/auth/pages/login/login') },
  { path: 'auth/register', title: 'Sign Up · Smart Enterprise', loadComponent: () => import('./features/auth/pages/register/register') },
  { path: 'auth/callback', title: 'Authenticating · Smart Enterprise', loadComponent: () => import('./features/auth/pages/callback/callback') },
  { path: 'unauthorized', title: 'Unauthorized · Smart Enterprise', loadComponent: () => import('./features/auth/pages/unauthorized/unauthorized') },
  { path: 'access-denied', title: 'Access denied · Smart Enterprise', loadComponent: () => import('./features/auth/pages/access-denied/access-denied') },
  {
    path: '',
    component: Workspace,
    canActivate: [authGuard],
    children: [
      { path: '', title: 'Tableau de bord · Smart Enterprise', loadComponent: () => import('./features/dashboard/pages/dashboard/dashboard') },
      { path: 'catalogue', title: 'Catalogue · Smart Enterprise', loadComponent: () => import('./features/catalogue/pages/catalogue/catalogue') },
      { path: 'stocks', title: 'Stocks · Smart Enterprise', loadComponent: () => import('./features/stock/pages/stock/stock') },
      { path: 'commandes', title: 'Commandes · Smart Enterprise', loadComponent: () => import('./features/commandes/pages/commandes/commandes') },
      { path: 'agent-stock', title: 'Agent de stock · Smart Enterprise', loadComponent: () => import('./features/agent-stock/pages/agent-stock/agent-stock') },
      {
        path: 'parametres',
        title: 'Paramètres · Smart Enterprise',
        canActivate: [roleGuard(['ADMIN'])],
        loadComponent: () => import('./features/parametres/pages/parametres/parametres')
      },
      { path: '**', redirectTo: '' },
    ],
  },
];

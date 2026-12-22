import { Component, ElementRef, OnDestroy, OnInit, computed, inject, signal, viewChild } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { StockStore } from '../../features/stock/data-access/stock.store';
import { Icon, IconName } from '../../shared/ui/icon/icon';
import { WorkspaceStore } from './workspace.store';
import { StockAlerts } from './stock-alerts/stock-alerts';
import { DashboardDataStore } from '../../features/dashboard/data-access/dashboard-data.store';
import { LoadingScreen } from '../../shared/ui/loading-screen/loading-screen';

@Component({
  selector: 'app-workspace',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, Icon, StockAlerts, LoadingScreen],
  templateUrl: './workspace.html',
  styleUrl: './workspace.scss',
  host: { '(document:keydown)': 'onShortcut($event)' },
})
export class Workspace implements OnInit, OnDestroy {
  protected readonly workspace = inject(WorkspaceStore);
  protected readonly stock = inject(StockStore);
  protected readonly data = inject(DashboardDataStore);
  protected readonly initialLoading = computed(() => !this.data.snapshot() && (this.data.loading() || !this.data.error()));
  protected readonly auth = inject(AuthService);
  protected readonly workspaceBlocked = computed(() => this.auth.loggingOut() || this.initialLoading());
  private readonly router = inject(Router);
  private readonly searchInput = viewChild.required<ElementRef<HTMLInputElement>>('searchInput');
  protected readonly menuOpen = signal(false);
  protected readonly alertsOpen = signal(false);
  protected readonly groups: { title: string; links: { label: string; path: string; icon: IconName }[] }[] = [
    { title: 'Gestion', links: [
      { label: 'Tableau de bord', path: '/', icon: 'dashboard' },
      { label: 'Catalogue', path: '/catalogue', icon: 'box' },
      { label: 'Stocks', path: '/stocks', icon: 'stock' },
      { label: 'Commandes', path: '/commandes', icon: 'orders' },
    ] },
    { title: 'Intelligence', links: [
      { label: 'Agent de stock', path: '/agent-stock', icon: 'spark' },
    ] },
  ];

  ngOnInit(): void {
    this.data.start();
  }

  ngOnDestroy(): void {
    this.data.stop();
  }

  protected submitSearch(event: Event) {
    event.preventDefault();
    if (!this.workspace.search().trim()) return;
    if (this.router.url === '/' || this.router.url.startsWith('/#')) {
      void this.router.navigate(['/'], { fragment: 'inventaire' });
    } else if (this.router.url !== '/stocks' && this.router.url !== '/catalogue') {
      void this.router.navigate(['/stocks']);
    }
  }

  protected async logout() {
    await this.auth.logout();
  }

  protected onShortcut(event: KeyboardEvent) {
    if (this.workspaceBlocked()) return;
    if (event.key === 'Escape') {
      this.menuOpen.set(false);
      this.alertsOpen.set(false);
    }
    if (event.key !== '/' || event.ctrlKey || event.metaKey || event.altKey) return;
    if (event.target instanceof HTMLElement && event.target.closest('input, textarea, select, [contenteditable]')) return;
    event.preventDefault();
    this.searchInput().nativeElement.focus();
  }
}

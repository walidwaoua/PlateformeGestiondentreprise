import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class WorkspaceStore {
  readonly search = signal('');
  readonly dark = signal(localStorage.getItem('smart-enterprise-appearance') !== 'light');

  toggleTheme() {
    this.dark.update(value => !value);
    localStorage.setItem('smart-enterprise-appearance', this.dark() ? 'dark' : 'light');
  }
}

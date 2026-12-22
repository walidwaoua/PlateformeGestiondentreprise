import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { AuthService } from '../../../../core/auth/auth.service';
import { Icon } from '../../../../shared/ui/icon/icon';
import { AuthLayout } from '../../components/auth-layout/auth-layout';

@Component({
  imports: [RouterLink, AuthLayout, Icon],
  templateUrl: './register.html',
  styleUrl: './register.scss',
})
export default class RegisterPage {
  private readonly auth = inject(AuthService);
  protected readonly loading = signal(false);
  protected readonly unavailable = this.auth.unavailable;

  protected async register() {
    this.loading.set(true);
    try {
      await this.auth.register('/');
    } finally {
      this.loading.set(false);
    }
  }
}

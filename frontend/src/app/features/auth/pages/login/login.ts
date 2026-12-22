import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { AuthService } from '../../../../core/auth/auth.service';
import { Icon } from '../../../../shared/ui/icon/icon';
import { AuthLayout } from '../../components/auth-layout/auth-layout';

@Component({
  imports: [RouterLink, AuthLayout, Icon],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export default class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  protected readonly loading = signal(false);
  protected readonly unavailable = this.auth.unavailable;

  protected async signIn() {
    this.loading.set(true);
    try {
      const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl') ?? '/';
      await this.auth.login(returnUrl);
    } finally {
      this.loading.set(false);
    }
  }
}

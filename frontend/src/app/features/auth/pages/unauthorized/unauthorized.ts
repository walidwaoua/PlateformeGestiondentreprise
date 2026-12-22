import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  template: `
    <section class="auth-status" data-theme="dark">
      <div class="auth-status-card">
        <h1>Session expired or unauthorized</h1>
        <p>Please sign in again to continue.</p>
        <a routerLink="/auth/login" class="button primary">Go to sign in</a>
      </div>
    </section>
  `,
})
export default class UnauthorizedPage {}

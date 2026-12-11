import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  template: `
    <section class="auth-status">
      <div>
        <h1>Session expired or unauthorized</h1>
        <p>Please sign in again to continue.</p>
        <a routerLink="/auth/login" class="button primary">Go to sign in</a>
      </div>
    </section>
  `,
  styles: ['.auth-status { min-height: 100dvh; display: grid; place-items: center; text-align: center; } .auth-status p { color: var(--muted); margin: 8px 0 16px; }'],
})
export default class UnauthorizedPage {}

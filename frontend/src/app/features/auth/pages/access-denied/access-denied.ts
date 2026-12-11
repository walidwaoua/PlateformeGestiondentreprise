import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  template: `
    <section class="auth-status">
      <div>
        <h1>Access denied</h1>
        <p>Your account does not have the required role for this page.</p>
        <a routerLink="/" class="button">Return to dashboard</a>
      </div>
    </section>
  `,
  styles: ['.auth-status { min-height: 100dvh; display: grid; place-items: center; text-align: center; } .auth-status p { color: var(--muted); margin: 8px 0 16px; }'],
})
export default class AccessDeniedPage {}

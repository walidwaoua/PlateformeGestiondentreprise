import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  template: `
    <section class="auth-status" data-theme="dark">
      <div class="auth-status-card">
        <h1>Access denied</h1>
        <p>Your account does not have the required role for this page.</p>
        <a routerLink="/" class="button">Return to dashboard</a>
      </div>
    </section>
  `,
})
export default class AccessDeniedPage {}

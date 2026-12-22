import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { AuthService } from '../../../../core/auth/auth.service';

@Component({
  template: `
    <section class="auth-status" data-theme="dark">
      <div class="auth-status-card" role="status">
        <span class="loader" aria-hidden="true"></span>
        <p>Finalizing authentication…</p>
      </div>
    </section>
  `,
})
export default class CallbackPage {
  private readonly route = inject(ActivatedRoute);
  private readonly auth = inject(AuthService);

  constructor() {
    const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
    void this.auth.completeAuthenticationRedirect(returnUrl);
  }
}

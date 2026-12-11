import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { AuthService } from '../../../../core/auth/auth.service';

@Component({
  template: '<section class="auth-status"><p>Finalizing authentication…</p></section>',
  styles: ['.auth-status { min-height: 100dvh; display: grid; place-items: center; color: var(--muted); }'],
})
export default class CallbackPage {
  private readonly route = inject(ActivatedRoute);
  private readonly auth = inject(AuthService);

  constructor() {
    const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
    void this.auth.completeAuthenticationRedirect(returnUrl);
  }
}

import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { AuthService } from '../../../../core/auth/auth.service';
import { LoadingScreen } from '../../../../shared/ui/loading-screen/loading-screen';

@Component({
  imports: [LoadingScreen],
  template: `
    <app-loading-screen title="Connexion sécurisée" description="Finalisation de votre session…" />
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

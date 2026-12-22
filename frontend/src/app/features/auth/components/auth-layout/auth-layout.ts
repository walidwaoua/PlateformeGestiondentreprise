import { Component, input } from '@angular/core';

@Component({
  selector: 'app-auth-layout',
  templateUrl: './auth-layout.html',
  styles: [':host { display: block; }'],
})
export class AuthLayout {
  readonly headline = input.required<string>();
  readonly description = input.required<string>();
}

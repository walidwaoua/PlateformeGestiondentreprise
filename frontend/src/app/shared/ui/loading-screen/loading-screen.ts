import { Component, input } from '@angular/core';

@Component({
  selector: 'app-loading-screen',
  templateUrl: './loading-screen.html',
})
export class LoadingScreen {
  readonly title = input('Préparation de votre espace');
  readonly description = input('Chargement des données du tableau de bord…');
}

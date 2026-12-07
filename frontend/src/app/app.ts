import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header>
      <strong>Banque : virements</strong>
      <nav>
        <a routerLink="/beneficiaries" routerLinkActive="active">Bénéficiaires</a>
        <a routerLink="/transfers" routerLinkActive="active">Virements</a>
        <a routerLink="/chat" routerLinkActive="active">Assistant</a>
      </nav>
    </header>
    <main><router-outlet /></main>
  `,
})
export class App {}

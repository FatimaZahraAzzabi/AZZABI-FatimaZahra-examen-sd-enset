import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, Beneficiary, BeneficiaryInput, errorMessage } from '../api';

const empty = (): BeneficiaryInput => ({ nom: '', prenom: '', rib: '', typePersonne: 'PHYSIQUE' });

@Component({
  selector: 'app-beneficiaries',
  imports: [FormsModule],
  template: `
    <h2>Bénéficiaires</h2>
    @if (error()) { <p class="error">{{ error() }}</p> }
    <form (ngSubmit)="create()">
      <input name="nom" [(ngModel)]="form.nom" placeholder="Nom" required />
      <input name="prenom" [(ngModel)]="form.prenom" placeholder="Prénom" />
      <input name="rib" [(ngModel)]="form.rib" placeholder="RIB (24 chiffres)" size="28" required />
      <select name="type" [(ngModel)]="form.typePersonne">
        <option value="PHYSIQUE">Personne physique</option>
        <option value="MORALE">Personne morale</option>
      </select>
      <button>Ajouter</button>
    </form>
    <table>
      <tr><th>Nom</th><th>Prénom</th><th>RIB</th><th>Type</th><th></th></tr>
      @for (b of beneficiaries(); track b.id) {
        <tr>
          <td>{{ b.nom }}</td><td>{{ b.prenom }}</td><td>{{ b.rib }}</td><td>{{ b.typePersonne }}</td>
          <td><button (click)="remove(b.id)">Supprimer</button></td>
        </tr>
      }
    </table>
  `,
})
export class BeneficiariesPage {
  private api = inject(Api);
  readonly beneficiaries = signal<Beneficiary[]>([]);
  readonly error = signal('');
  form = empty();

  constructor() {
    this.load();
    // La lecture est mise à jour de façon asynchrone (CQRS) : on rafraîchit régulièrement.
    const timer = setInterval(() => this.load(), 3000);
    inject(DestroyRef).onDestroy(() => clearInterval(timer));
  }

  load() {
    this.api.beneficiaries().subscribe({ next: (l) => this.beneficiaries.set(l), error: () => {} });
  }

  create() {
    this.error.set('');
    this.api.createBeneficiary(this.form).subscribe({
      next: () => { this.form = empty(); setTimeout(() => this.load(), 500); },
      error: (e: HttpErrorResponse) => this.error.set(errorMessage(e)),
    });
  }

  remove(id: string) {
    this.error.set('');
    this.api.deleteBeneficiary(id).subscribe({
      next: () => setTimeout(() => this.load(), 500),
      error: (e: HttpErrorResponse) => this.error.set(errorMessage(e)),
    });
  }
}

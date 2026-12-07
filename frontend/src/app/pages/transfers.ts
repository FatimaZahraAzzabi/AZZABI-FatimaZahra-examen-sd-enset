import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, Beneficiary, EventEntry, Transfer, TransferInput, errorMessage } from '../api';

const empty = (): TransferInput => ({ beneficiaryId: '', sourceRib: '', amount: 0, description: '', type: 'NORMAL' });

@Component({
  selector: 'app-transfers',
  imports: [FormsModule, DatePipe],
  template: `
    <h2>Nouveau virement</h2>
    @if (error()) { <p class="error">{{ error() }}</p> }
    <form (ngSubmit)="create()">
      <select name="beneficiary" [(ngModel)]="form.beneficiaryId" required>
        <option value="" disabled>Bénéficiaire</option>
        @for (b of beneficiaries(); track b.id) { <option [value]="b.id">{{ b.nom }} {{ b.prenom }}</option> }
      </select>
      <input name="source" [(ngModel)]="form.sourceRib" placeholder="RIB du compte débité" size="28" required />
      <input name="amount" type="number" [(ngModel)]="form.amount" placeholder="Montant (DH)" />
      <input name="description" [(ngModel)]="form.description" placeholder="Description" />
      <select name="type" [(ngModel)]="form.type">
        <option value="NORMAL">Normal</option>
        <option value="INSTANT">Instantané</option>
      </select>
      <button>Virer</button>
    </form>

    <h2>Virements</h2>
    <table>
      <tr><th>Date</th><th>Bénéficiaire</th><th>Montant (DH)</th><th>Description</th><th>Type</th><th>État</th><th></th></tr>
      @for (t of transfers(); track t.id) {
        <tr>
          <td>{{ t.date | date: 'dd/MM HH:mm:ss' }}</td>
          <td>{{ beneficiaryName(t.beneficiaryId) }}</td>
          <td>{{ t.amount }}</td><td>{{ t.description }}</td><td>{{ t.type }}</td>
          <td>{{ t.status }}@if (t.rejectionReason) { ({{ t.rejectionReason }}) }</td>
          <td>
            @if (t.status === 'PENDING') {
              <button (click)="act(t.id, 'execute')">Exécuter</button>
              <button (click)="act(t.id, 'reject')">Rejeter</button>
              <button (click)="act(t.id, 'cancel')">Annuler</button>
            }
            <button (click)="history(t.id)">Événements</button>
          </td>
        </tr>
      }
    </table>

    @if (events().length) {
      <h3>Événements de l'agrégat (Event Store)</h3>
      <ol>
        @for (e of events(); track e.sequence) { <li>{{ e.type }} : {{ e.timestamp | date: 'HH:mm:ss' }}</li> }
      </ol>
    }
  `,
})
export class TransfersPage {
  private api = inject(Api);
  readonly transfers = signal<Transfer[]>([]);
  readonly beneficiaries = signal<Beneficiary[]>([]);
  readonly events = signal<EventEntry[]>([]);
  readonly error = signal('');
  form = empty();

  constructor() {
    this.api.beneficiaries().subscribe({ next: (l) => this.beneficiaries.set(l), error: () => {} });
    this.load();
    const timer = setInterval(() => this.load(), 3000);
    inject(DestroyRef).onDestroy(() => clearInterval(timer));
  }

  load() {
    this.api.transfers().subscribe({ next: (l) => this.transfers.set(l), error: () => {} });
  }

  create() {
    this.error.set('');
    this.api.createTransfer(this.form).subscribe({
      next: () => { this.form = empty(); setTimeout(() => this.load(), 500); },
      error: (e: HttpErrorResponse) => this.error.set(errorMessage(e)),
    });
  }

  act(id: string, action: 'execute' | 'reject' | 'cancel') {
    this.error.set('');
    this.api.transferAction(id, action).subscribe({
      next: () => setTimeout(() => this.load(), 500),
      error: (e: HttpErrorResponse) => this.error.set(errorMessage(e)),
    });
  }

  history(id: string) {
    this.api.transferEvents(id).subscribe({ next: (l) => this.events.set(l), error: () => {} });
  }

  beneficiaryName(id: string) {
    const b = this.beneficiaries().find((x) => x.id === id);
    return b ? `${b.nom} ${b.prenom}` : id;
  }
}

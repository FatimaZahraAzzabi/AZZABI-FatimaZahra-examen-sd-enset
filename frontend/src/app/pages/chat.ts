import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, errorMessage } from '../api';

interface Message { from: 'user' | 'bot'; text: string; }

@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  template: `
    <h2>Assistant bancaire</h2>
    <p class="hint">Exemples : « Liste mes bénéficiaires », « Quels virements sont en attente ? ».</p>
    <div class="chat">
      @for (m of messages(); track $index) {
        <div class="msg" [class.user]="m.from === 'user'">{{ m.text }}</div>
      }
      @if (waiting()) { <div class="msg">…</div> }
    </div>
    <form (ngSubmit)="send()">
      <input name="message" [(ngModel)]="text" placeholder="Votre question" size="60" autocomplete="off" />
      <button [disabled]="waiting()">Envoyer</button>
    </form>
  `,
})
export class ChatPage {
  private api = inject(Api);
  readonly messages = signal<Message[]>([]);
  readonly waiting = signal(false);
  text = '';

  send() {
    const message = this.text.trim();
    if (!message) return;
    this.text = '';
    this.messages.update((l) => [...l, { from: 'user', text: message }]);
    this.waiting.set(true);
    this.api.chat(message).subscribe({
      next: (r) => { this.waiting.set(false); this.messages.update((l) => [...l, { from: 'bot', text: r.answer }]); },
      error: (e: HttpErrorResponse) => {
        this.waiting.set(false);
        this.messages.update((l) => [...l, { from: 'bot', text: `Erreur : ${errorMessage(e)}` }]);
      },
    });
  }
}

import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { config } from './config';

export type PersonType = 'PHYSIQUE' | 'MORALE';
export type TransferType = 'NORMAL' | 'INSTANT';
export type TransferStatus = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

export interface Beneficiary { id: string; nom: string; prenom: string; rib: string; typePersonne: PersonType; }
export type BeneficiaryInput = Omit<Beneficiary, 'id'>;

export interface Transfer {
  id: string; beneficiaryId: string; sourceRib: string; amount: number; description: string;
  date: string; type: TransferType; status: TransferStatus; rejectionReason: string | null;
}
export interface TransferInput {
  beneficiaryId: string; sourceRib: string; amount: number; description: string; type: TransferType;
}
export interface EventEntry { sequence: number; type: string; timestamp: string; }

/** Message lisible à partir d'une erreur HTTP (ProblemDetail de Spring). */
export const errorMessage = (e: HttpErrorResponse): string =>
  e.error?.detail ?? e.error?.message ?? `Erreur ${e.status} : ${e.statusText}`;

@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);

  beneficiaries = () => this.http.get<Beneficiary[]>(`${config.api}/beneficiaries/queries/all`);
  createBeneficiary = (b: BeneficiaryInput) => this.http.post(`${config.api}/beneficiaries/commands/create`, b);
  deleteBeneficiary = (id: string) => this.http.delete(`${config.api}/beneficiaries/commands/delete/${id}`);

  transfers = () => this.http.get<Transfer[]>(`${config.api}/transfers/queries/all`);
  transferEvents = (id: string) => this.http.get<EventEntry[]>(`${config.api}/transfers/queries/${id}/events`);
  createTransfer = (t: TransferInput) => this.http.post(`${config.api}/transfers/commands/create`, t);
  transferAction = (id: string, action: 'execute' | 'reject' | 'cancel') =>
    this.http.put(`${config.api}/transfers/commands/${id}/${action}`, null);

  chat = (message: string) => this.http.post<{ answer: string }>(`${config.api}/chat`, { message });
}

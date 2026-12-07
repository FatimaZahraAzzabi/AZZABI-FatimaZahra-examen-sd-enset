import { Routes } from '@angular/router';
import { BeneficiariesPage } from './pages/beneficiaries';
import { ChatPage } from './pages/chat';
import { TransfersPage } from './pages/transfers';

export const routes: Routes = [
  { path: 'beneficiaries', component: BeneficiariesPage },
  { path: 'transfers', component: TransfersPage },
  { path: 'chat', component: ChatPage },
  { path: '**', redirectTo: 'beneficiaries' },
];

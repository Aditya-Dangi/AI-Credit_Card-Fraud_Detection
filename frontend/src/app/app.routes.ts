import { Routes } from '@angular/router';
import { LoginComponent } from './features/auth/login/login.component';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { authGuard } from './core/guards/auth.guard';
import { adminGuard } from './core/guards/admin.guard';
import { CustomerLayoutComponent } from './layouts/customer-layout/customer-layout.component';
import { MyCardsComponent } from './features/cards/my-cards/my-cards.component';
import { TransactionsComponent } from './features/transactions/transactions.component';
import { PaymentsComponent } from './features/payments/payments.component';
import { NotificationsComponent } from './features/notifications/notifications.component';
import { FraudAlertsComponent } from './features/fraud-alerts/fraud-alerts.component';
import { AdminDashboardComponent } from './features/admin/admin-dashboard/admin-dashboard.component';
export const routes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./features/landing/landing.component').then((m) => m.LandingComponent),
  },

  {
    path: 'login',
    component: LoginComponent,
  },

  {
    path: 'register',
    loadComponent: () =>
      import('./features/auth/register/register.component').then((m) => m.RegisterComponent),
  },

  {
    path: '',
    component: CustomerLayoutComponent,
    canActivate: [authGuard],
    children: [
      {
        path: 'dashboard',
        component: DashboardComponent,
      },
      {
        path: 'cards',
        component: MyCardsComponent,
      },
      {
        path: 'transactions',
        component: TransactionsComponent,
      },
      {
        path: 'payments',
        component: PaymentsComponent,
      },
      {
        path: 'notifications',
        component: NotificationsComponent,
      },
      {
        path: 'fraud-alerts',
        component: FraudAlertsComponent,
      },
      {
        path: 'admin-access',
        loadComponent: () =>
          import('./features/admin/admin-access/admin-access.component').then(
            (m) => m.AdminAccessComponent,
          ),
      },
      {
        path: 'admin/dashboard',
        component: AdminDashboardComponent,
        canActivate: [adminGuard],
      },
      {
        path: 'admin/requests',
        canActivate: [adminGuard],
        loadComponent: () =>
          import('./features/admin/admin-requests/admin-requests.component').then(
            (m) => m.AdminRequestsComponent,
          ),
      },
    ],
  },
];

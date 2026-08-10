import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

import { MatBadgeModule } from '@angular/material/badge';
import { MatButtonModule } from '@angular/material/button';
import { MatDividerModule } from '@angular/material/divider';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';

import { SessionService } from '../../../core/session/session.service';
import { NotificationState } from '../../../core/state/notification-state.service';
import { LayoutState } from '../../../core/state/layout-state.service';
import { Notification } from '../../models/notification.model';
import { ThemeService } from '../../../core/services/theme.service';
import { BreadcrumbComponent } from '../breadcrumb/breadcrumb.component';
import { SearchComponent } from '../search/search.component';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [
    CommonModule,
    MatIconModule,
    MatMenuModule,
    MatBadgeModule,
    MatDividerModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    BreadcrumbComponent,
    SearchComponent,
  ],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css',
})
export class HeaderComponent implements OnInit {
  session = inject(SessionService);
  notificationState = inject(NotificationState);
  theme = inject(ThemeService);
  layout = inject(LayoutState);

  private router = inject(Router);
  private snackBar = inject(MatSnackBar);

  ngOnInit(): void {
    this.notificationState.load();
  }

  greeting(): string {
    const hour = new Date().getHours();

    if (hour < 12) {
      return 'Good Morning';
    }

    if (hour < 17) {
      return 'Good Afternoon';
    }

    if (hour < 21) {
      return 'Good Evening';
    }

    return 'Good Night';
  }

  latestNotifications(): Notification[] {
    return [...this.notificationState.notifications()]
      .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
      .slice(0, 9);
  }

  viewAllNotifications(): void {
    this.router.navigate(['/notifications']);
  }

  logout(): void {
    this.session.logout();

    this.snackBar.open('Logged out successfully 👋', 'Close', {
      duration: 2500,
    });

    this.router.navigate(['/login']);
  }

  openNotification(notification: Notification): void {
    if (!notification.isRead) {
      this.notificationState.markAsRead(notification.id);
    }

    switch (notification.type) {
      case 'PAYMENT':
        this.router.navigate(['/payments']);
        break;

      case 'TRANSACTION':
        this.router.navigate(['/transactions']);
        break;

      case 'CARD_CREATED':
      case 'CARD_BLOCKED':
      case 'CARD_ACTIVATED':
        this.router.navigate(['/cards']);
        break;

      case 'FRAUD_ALERT':
      case 'FRAUD_APPROVED':
      case 'FRAUD_REJECTED':
        this.router.navigate(['/fraud-alerts']);
        break;

      default:
        this.router.navigate(['/notifications']);
    }
  }
}

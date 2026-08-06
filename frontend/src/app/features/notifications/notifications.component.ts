import { Component, OnInit, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

import { NotificationState } from '../../core/state/notification-state.service';
import { Notification } from '../../shared/models/notification.model';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
  ],
  templateUrl: './notifications.component.html',
  styleUrl: './notifications.component.css',
})
export class NotificationsComponent implements OnInit {
  notificationState = inject(NotificationState);
  private snackBar = inject(MatSnackBar);

  loading = computed(() => this.notificationState.loading());

  actionLoadingId = computed(() => this.notificationState.actionLoadingId());

  bulkActionLoading = computed(() => this.notificationState.bulkActionLoading());

  notifications = computed(() => this.notificationState.notifications());

  unreadCount = computed(() => this.notificationState.unreadCount());

  ngOnInit(): void {
    this.loadNotifications();
  }

  loadNotifications(): void {
    this.notificationState.load();
  }

  markAsRead(notification: Notification): void {
    if (notification.isRead) {
      return;
    }

    this.notificationState.markAsRead(notification.id);

    this.snackBar.open('Notification marked as read', 'Close', {
      duration: 2000,
    });
  }

  deleteNotification(id: number): void {
    this.notificationState.delete(id);

    this.snackBar.open('Notification deleted', 'Close', {
      duration: 2500,
    });
  }

  markAllRead(): void {
    const unread = this.notifications().filter((notification) => !notification.isRead);

    if (!unread.length) {
      this.snackBar.open('All notifications are already read', 'Close', {
        duration: 2000,
      });

      return;
    }

    this.notificationState.markAllAsRead();

    this.snackBar.open('All notifications marked as read', 'Close', {
      duration: 2500,
    });
  }

  icon(type: string): string {
    switch (type) {
      case 'PAYMENT':
        return 'payments';

      case 'PAYMENT_REMINDER':
        return 'event';

      case 'CARD_CREATED':
        return 'credit_card';

      case 'CARD_BLOCKED':
        return 'block';

      case 'CARD_ACTIVATED':
        return 'check_circle';

      case 'TRANSACTION':
        return 'receipt_long';

      case 'FRAUD_ALERT':
        return 'warning';

      case 'FRAUD_APPROVED':
        return 'verified';

      case 'FRAUD_REJECTED':
        return 'gpp_bad';

      default:
        return 'notifications';
    }
  }

  color(type: string): string {
    switch (type) {
      case 'PAYMENT':
        return '#16A34A';

      case 'PAYMENT_REMINDER':
        return '#EA580C';

      case 'CARD_CREATED':
        return '#2563EB';

      case 'CARD_BLOCKED':
        return '#DC2626';

      case 'CARD_ACTIVATED':
        return '#0EA5E9';

      case 'TRANSACTION':
        return '#7C3AED';

      case 'FRAUD_ALERT':
        return '#F59E0B';

      case 'FRAUD_APPROVED':
        return '#22C55E';

      case 'FRAUD_REJECTED':
        return '#EF4444';

      default:
        return '#64748B';
    }
  }
}

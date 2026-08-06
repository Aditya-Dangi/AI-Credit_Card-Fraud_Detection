import { Injectable, computed, inject, signal } from '@angular/core';
import { finalize, forkJoin } from 'rxjs';

import { NotificationService } from '../services/notifications.service';
import { Notification } from '../../shared/models/notification.model';

@Injectable({
  providedIn: 'root',
})
export class NotificationState {
  private notificationService = inject(NotificationService);

  notifications = signal<Notification[]>([]);

  loading = signal(false);

  actionLoadingId = signal<number | null>(null);

  bulkActionLoading = signal(false);

  unreadCount = computed(() => this.notifications().filter((n) => !n.isRead).length);

  load(): void {
    this.loading.set(true);

    this.notificationService
      .getNotifications()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
      next: (response) => this.notifications.set(response),
      error: console.error,
    });
  }

  markAsRead(id: number): void {
    this.actionLoadingId.set(id);

    this.notificationService
      .markAsRead(id)
      .pipe(finalize(() => this.actionLoadingId.set(null)))
      .subscribe({
      next: () => {
        this.notifications.update((list) =>
          list.map((item) => (item.id === id ? { ...item, isRead: true } : item)),
        );
      },
      error: console.error,
    });
  }

  delete(id: number): void {
    this.actionLoadingId.set(id);

    this.notificationService
      .delete(id)
      .pipe(finalize(() => this.actionLoadingId.set(null)))
      .subscribe({
      next: () => {
        this.notifications.update((list) => list.filter((item) => item.id !== id));
      },
      error: console.error,
    });
  }

  markAllAsRead(): void {
    const unread = this.notifications().filter((notification) => !notification.isRead);

    if (!unread.length) {
      return;
    }

    this.bulkActionLoading.set(true);

    forkJoin(unread.map((notification) => this.notificationService.markAsRead(notification.id)))
      .pipe(finalize(() => this.bulkActionLoading.set(false)))
      .subscribe({
        next: () => {
          this.notifications.update((list) => list.map((item) => ({ ...item, isRead: true })));
        },
        error: console.error,
      });
  }

  refresh(): void {
    this.load();
  }
}

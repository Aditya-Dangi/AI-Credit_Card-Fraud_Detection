import { Injectable, computed, inject, signal } from '@angular/core';

import { NotificationService } from '../services/notifications.service';
import { Notification } from '../../shared/models/notification.model';

@Injectable({
  providedIn: 'root',
})
export class NotificationState {
  private notificationService = inject(NotificationService);

  notifications = signal<Notification[]>([]);

  unreadCount = computed(() => this.notifications().filter((n) => !n.isRead).length);

  load(): void {
    this.notificationService.getNotifications().subscribe({
      next: (response) => this.notifications.set(response),
      error: console.error,
    });
  }

  markAsRead(id: number): void {
    this.notificationService.markAsRead(id).subscribe({
      next: () => {
        this.notifications.update((list) =>
          list.map((item) => (item.id === id ? { ...item, isRead: true } : item)),
        );
      },
      error: console.error,
    });
  }

  delete(id: number): void {
    this.notificationService.delete(id).subscribe({
      next: () => {
        this.notifications.update((list) => list.filter((item) => item.id !== id));
      },
      error: console.error,
    });
  }

  refresh(): void {
    this.load();
  }
}

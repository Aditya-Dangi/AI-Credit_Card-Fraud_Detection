import { Injectable, inject } from '@angular/core';
import { StorageService } from '../services/storage.service';
import { UserSession } from '../../shared/models/usersession.model';
import { AuthResponse } from '../../shared/models/auth.model';
@Injectable({
  providedIn: 'root',
})
export class SessionService {
  private storageService = inject(StorageService);

  createSession(response: AuthResponse): void {
    this.storageService.setToken(response.token);

    this.storageService.setUser({
      role: response.role,

      username: response.username,

      email: response.email,
    });
  }

  getToken(): string | null {
    return this.storageService.getToken();
  }

  getCurrentUser(): UserSession | null {

    return this.storageService.getUser() as UserSession | null;

  }

  isLoggedIn(): boolean {
    return this.storageService.isLoggedIn();
  }

  isAdmin(): boolean {
    return this.getCurrentUser()?.role === 'ADMIN';
  }

  logout(): void {
    this.storageService.clear();
  }
}

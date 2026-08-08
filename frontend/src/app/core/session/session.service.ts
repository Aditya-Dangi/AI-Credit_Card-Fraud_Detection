import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { StorageService } from '../services/storage.service';
import { AuthService } from '../services/auth.service';
import { UserSession } from '../../shared/models/usersession.model';
import { AuthResponse } from '../../shared/models/auth.model';
import { CurrentUser } from '../../shared/models/current-user.model';

const ADMIN_ROLES = ['ADMIN', 'SUPER_ADMIN'];

@Injectable({
  providedIn: 'root',
})
export class SessionService {
  private storageService = inject(StorageService);

  private authService = inject(AuthService);

  /** Bumped whenever the stored role changes so views can react without a reload. */
  readonly user = signal<UserSession | null>(this.storageService.getUser() as UserSession | null);

  createSession(response: AuthResponse): void {
    this.storageService.setToken(response.token);

    const session: UserSession = {
      role: response.role,

      username: response.username,

      email: response.email,
    };

    this.storageService.setUser(session);

    this.user.set(session);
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
    const role = this.getCurrentUser()?.role;

    return !!role && ADMIN_ROLES.includes(role);
  }

  isSuperAdmin(): boolean {
    return this.getCurrentUser()?.role === 'SUPER_ADMIN';
  }

  /**
   * Re-reads the role from the server. The role can change after the token was issued
   * (admin approval or revocation), and the token is never the source of truth.
   */
  refresh(): Observable<CurrentUser> {
    return this.authService.me().pipe(
      tap((current) => {
        const session: UserSession = {
          role: current.role,

          username: current.username,

          email: current.email,
        };

        this.storageService.setUser(session);

        this.user.set(session);
      }),
    );
  }

  logout(): void {
    this.storageService.clear();

    this.user.set(null);
  }
}

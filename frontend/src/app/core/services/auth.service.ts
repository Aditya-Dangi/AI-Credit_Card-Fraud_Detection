import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API } from '../config/api.config';

import { LoginRequest, RegisterRequest } from '../../shared/models/auth-request.model';
import { AuthResponse } from '../../shared/models/auth.model';
import { MessageResponse } from '../../shared/models/message-response.model';
import { CurrentUser } from '../../shared/models/current-user.model';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private http = inject(HttpClient);

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API.AUTH}/login`, request);
  }

  register(request: RegisterRequest): Observable<MessageResponse> {
    return this.http.post<MessageResponse>(`${API.AUTH}/register`, request);
  }

  /** Current identity from the database, used to pick up a role changed after login. */
  me(): Observable<CurrentUser> {
    return this.http.get<CurrentUser>(`${API.AUTH}/me`);
  }
}

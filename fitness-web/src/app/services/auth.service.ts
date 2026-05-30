import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { tap } from 'rxjs/operators';
import { apiEndpoints } from '../core/config/api.config';
import {
  AuthResponse,
  User,
  RegisterRequest,
  LoginRequest,
  UpdateProfileRequest,
  ChangePasswordRequest
} from '../models/auth.model';
import { ApiResponse } from '../models/report.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private userSubject = new BehaviorSubject<User | null>(null);
  public user$ = this.userSubject.asObservable();

  constructor(private http: HttpClient) {
    if (this.isBrowser()) {
      this.loadUser();
    }
  }

  private isBrowser(): boolean {
    return typeof window !== 'undefined' && typeof localStorage !== 'undefined';
  }

  register(request: RegisterRequest): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(apiEndpoints.auth.register, request)
      .pipe(
        tap(response => this.persistAuth(response))
      );
  }

  login(request: LoginRequest): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(apiEndpoints.auth.login, request)
      .pipe(
        tap(response => this.persistAuth(response))
      );
  }

  logout(): void {
    if (this.isBrowser()) {
      localStorage.removeItem('token');
      localStorage.removeItem('refreshToken');
    }
    this.userSubject.next(null);
  }

  getToken(): string | null {
    if (this.isBrowser()) {
      return localStorage.getItem('token')?.trim() || null;
    }
    return null;
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  getProfile(): Observable<ApiResponse<User>> {
    return this.http.get<ApiResponse<User>>(apiEndpoints.users.me);
  }

  updateProfile(request: UpdateProfileRequest): Observable<ApiResponse<User>> {
    return this.http.put<ApiResponse<User>>(apiEndpoints.users.me, request);
  }

  changePassword(request: ChangePasswordRequest): Observable<ApiResponse<void>> {
    return this.http.put<ApiResponse<void>>(apiEndpoints.users.password, request);
  }

  deleteAccount(): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(apiEndpoints.users.me);
  }

  private persistAuth(response: ApiResponse<AuthResponse>): void {
    const token = response?.data?.token;

    if (this.isBrowser() && token) {
      localStorage.setItem('token', token);
      // Load full profile now that the token is stored so userSubject stays current
      this.getProfile().subscribe({
        next: (res) => this.userSubject.next(res.data),
        error: () => { /* ignore — token was saved, profile load will retry on next init */ }
      });
    }
  }

  private loadUser(): void {
    const token = this.getToken();
    if (token) {
      console.log('✓ Token found, loading user profile');
      this.getProfile().subscribe({
        next: (response) => {
          console.log('✓ Profile loaded successfully');
          this.userSubject.next(response.data);
        },
        error: (err) => {
          console.error('✗ Error loading profile:', err.status, err.message);
          if (err.status === 401 || err.status === 403) {
            this.logout();
            return;
          }

          this.userSubject.next(null);
        }
      });
    } else {
      console.log('ℹ No token found on app startup');
    }
  }

  getCurrentUser(): User | null {
    return this.userSubject.value;
  }
}

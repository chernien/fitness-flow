import { Injectable } from '@angular/core';
import {
  HttpEvent,
  HttpInterceptor,
  HttpHandler,
  HttpRequest
} from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable()
export class JwtInterceptor implements HttpInterceptor {
  intercept(
    request: HttpRequest<any>,
    next: HttpHandler
  ): Observable<HttpEvent<any>> {
    const token =
      typeof window !== 'undefined' && typeof localStorage !== 'undefined'
        ? localStorage.getItem('token')?.trim()
        : null;
    const isAuthUrl = request.url.includes('/auth/');

    if (token && !isAuthUrl) {
      console.log('✓ Adding JWT token to request:', request.url);
      request = request.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      });
    } else if (!token && !isAuthUrl) {
      console.warn('⚠ No token found for request:', request.url);
    }

    return next.handle(request);
  }
}

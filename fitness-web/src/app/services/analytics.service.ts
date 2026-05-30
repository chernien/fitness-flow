import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse } from '../models/report.model';
import { apiEndpoints } from '../core/config/api.config';

export interface PerformanceStats {
  totalActivities: number;
  totalDistanceKm: number;
  totalCaloriesBurned: number;
  totalDurationMinutes: number;
  averageSpeedKmh: number;
  averageHeartRate: number;
  period: string;
  activitiesByType: Record<string, number>;
  distanceByType: Record<string, number>;
}

@Injectable({
  providedIn: 'root'
})
export class AnalyticsService {
  constructor(private http: HttpClient) {}

  getWeeklyPerformance(): Observable<ApiResponse<PerformanceStats>> {
    return this.getPerformance('week');
  }

  getMonthlyPerformance(): Observable<ApiResponse<PerformanceStats>> {
    return this.getPerformance('month');
  }

  getYearlyPerformance(): Observable<ApiResponse<PerformanceStats>> {
    return this.getPerformance('year');
  }

  comparePeriods(period1: string, period2: string): Observable<ApiResponse<any>> {
    let params = new HttpParams()
      .set('period1', period1)
      .set('period2', period2);
    return this.http.get<ApiResponse<any>>(apiEndpoints.analytics.compare, { params });
  }

  private getPerformance(period: 'week' | 'month' | 'year'): Observable<ApiResponse<PerformanceStats>> {
    const params = new HttpParams().set('period', period);
    return this.http.get<ApiResponse<PerformanceStats>>(apiEndpoints.analytics.performance, { params });
  }
}

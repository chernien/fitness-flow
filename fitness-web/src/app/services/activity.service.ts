import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Activity, ActivityRequest, ActivityResponse } from '../models/activity.model';
import { ApiResponse } from '../models/report.model';
import { apiEndpoints } from '../core/config/api.config';

@Injectable({
  providedIn: 'root'
})
export class ActivityService {
  constructor(private http: HttpClient) {}

  createActivity(request: ActivityRequest): Observable<ApiResponse<Activity>> {
    return this.http.post<ApiResponse<Activity>>(apiEndpoints.activities.root, request);
  }

  getAllActivities(): Observable<ApiResponse<Activity[]>> {
    return this.http.get<ApiResponse<Activity[]>>(apiEndpoints.activities.root);
  }

  getActivityById(id: number): Observable<ApiResponse<Activity>> {
    return this.http.get<ApiResponse<Activity>>(`${apiEndpoints.activities.root}/${id}`);
  }

  filterByType(type: string): Observable<ApiResponse<Activity[]>> {
    let params = new HttpParams().set('type', type);
    return this.http.get<ApiResponse<Activity[]>>(apiEndpoints.activities.root, { params });
  }

  filterByPeriod(from: string, to: string): Observable<ApiResponse<Activity[]>> {
    let params = new HttpParams()
      .set('from', from)
      .set('to', to);
    return this.http.get<ApiResponse<Activity[]>>(apiEndpoints.activities.root, { params });
  }

  updateActivity(id: number, request: ActivityRequest): Observable<ApiResponse<Activity>> {
    return this.http.put<ApiResponse<Activity>>(`${apiEndpoints.activities.root}/${id}`, request);
  }

  deleteActivity(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${apiEndpoints.activities.root}/${id}`);
  }

  /** Estimation IA des calories brûlées (le backend appelle le service Python). */
  predictCalories(durationMinutes: number, averageHeartRate: number): Observable<ApiResponse<number>> {
    return this.http.post<ApiResponse<number>>(
      apiEndpoints.activities.predictCalories,
      { durationMinutes, averageHeartRate }
    );
  }
}

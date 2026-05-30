import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Goal, GoalRequest, GoalResponse } from '../models/goal.model';
import { ApiResponse } from '../models/report.model';
import { apiEndpoints } from '../core/config/api.config';

@Injectable({
  providedIn: 'root'
})
export class GoalService {
  constructor(private http: HttpClient) {}

  createGoal(request: GoalRequest): Observable<ApiResponse<Goal>> {
    return this.http.post<ApiResponse<Goal>>(apiEndpoints.goals.root, request);
  }

  getAllGoals(): Observable<ApiResponse<Goal[]>> {
    return this.http.get<ApiResponse<Goal[]>>(apiEndpoints.goals.root);
  }

  getGoalById(id: number): Observable<ApiResponse<Goal>> {
    return this.http.get<ApiResponse<Goal>>(`${apiEndpoints.goals.root}/${id}`);
  }

  updateGoal(id: number, request: Partial<GoalRequest>): Observable<ApiResponse<Goal>> {
    return this.http.put<ApiResponse<Goal>>(`${apiEndpoints.goals.root}/${id}`, request);
  }

  updateGoalProgress(id: number, value: number): Observable<ApiResponse<Goal>> {
    return this.http.patch<ApiResponse<Goal>>(`${apiEndpoints.goals.root}/${id}/progress`, { value });
  }

  deleteGoal(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${apiEndpoints.goals.root}/${id}`);
  }
}

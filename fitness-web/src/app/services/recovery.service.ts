import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { RecoveryLog, RecoveryLogRequest, Injury, InjuryRequest } from '../models/recovery.model';
import { ApiResponse } from '../models/report.model';
import { apiEndpoints } from '../core/config/api.config';

@Injectable({
  providedIn: 'root'
})
export class RecoveryService {
  constructor(private http: HttpClient) {}

  createRecoveryLog(request: RecoveryLogRequest): Observable<ApiResponse<RecoveryLog>> {
    return this.http.post<ApiResponse<RecoveryLog>>(apiEndpoints.recovery.logs, request);
  }

  getRecoveryLogs(): Observable<ApiResponse<RecoveryLog[]>> {
    return this.http.get<ApiResponse<RecoveryLog[]>>(apiEndpoints.recovery.logs);
  }

  updateRecoveryLog(id: number, request: RecoveryLogRequest): Observable<ApiResponse<RecoveryLog>> {
    return this.http.put<ApiResponse<RecoveryLog>>(`${apiEndpoints.recovery.logs}/${id}`, request);
  }

  createInjury(request: InjuryRequest): Observable<ApiResponse<Injury>> {
    return this.http.post<ApiResponse<Injury>>(apiEndpoints.recovery.injuries, request);
  }

  getInjuries(): Observable<ApiResponse<Injury[]>> {
    return this.http.get<ApiResponse<Injury[]>>(apiEndpoints.recovery.injuries);
  }

  resolveInjury(id: number): Observable<ApiResponse<Injury>> {
    return this.http.patch<ApiResponse<Injury>>(`${apiEndpoints.recovery.injuries}/${id}/resolve`, {});
  }
}

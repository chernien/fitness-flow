import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Report } from '../models/report.model';
import { ApiResponse } from '../models/report.model';
import { apiEndpoints } from '../core/config/api.config';

@Injectable({
  providedIn: 'root'
})
export class ReportService {
  constructor(private http: HttpClient) {}

  generateWeeklyReport(): Observable<ApiResponse<Report>> {
    return this.http.post<ApiResponse<Report>>(apiEndpoints.reports.weekly, {});
  }

  generateMonthlyReport(): Observable<ApiResponse<Report>> {
    return this.http.post<ApiResponse<Report>>(apiEndpoints.reports.monthly, {});
  }

  getAllReports(): Observable<ApiResponse<Report[]>> {
    return this.http.get<ApiResponse<Report[]>>(apiEndpoints.reports.root);
  }

  exportToCsv(): Observable<Blob> {
    return this.http.get(`${apiEndpoints.reports.export}?format=csv`, { responseType: 'blob' });
  }
}

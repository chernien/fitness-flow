import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  TrainingProgram,
  UserProgram,
  ProgramProgressUpdateRequest
} from '../models/program.model';
import { ApiResponse } from '../models/report.model';
import { apiEndpoints } from '../core/config/api.config';

@Injectable({
  providedIn: 'root'
})
export class ProgramService {
  constructor(private http: HttpClient) {}

  getAllPrograms(): Observable<ApiResponse<TrainingProgram[]>> {
    return this.http.get<ApiResponse<TrainingProgram[]>>(apiEndpoints.programs.root);
  }

  getProgramByType(type: string): Observable<ApiResponse<TrainingProgram[]>> {
    let params = new HttpParams().set('type', type);
    return this.http.get<ApiResponse<TrainingProgram[]>>(apiEndpoints.programs.root, { params });
  }

  getProgramById(id: number): Observable<ApiResponse<TrainingProgram>> {
    return this.http.get<ApiResponse<TrainingProgram>>(`${apiEndpoints.programs.root}/${id}`);
  }

  enrollProgram(programId: number): Observable<ApiResponse<UserProgram>> {
    return this.http.post<ApiResponse<UserProgram>>(`${apiEndpoints.programs.root}/${programId}/enroll`, {});
  }

  getMyPrograms(): Observable<ApiResponse<UserProgram[]>> {
    return this.http.get<ApiResponse<UserProgram[]>>(apiEndpoints.programs.mine);
  }

  updateProgramProgress(
    userProgramId: number,
    request: ProgramProgressUpdateRequest
  ): Observable<ApiResponse<UserProgram>> {
    return this.http.patch<ApiResponse<UserProgram>>(
      `${apiEndpoints.programs.mine}/${userProgramId}`,
      request
    );
  }
}

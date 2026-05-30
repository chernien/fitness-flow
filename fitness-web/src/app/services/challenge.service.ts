import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Challenge, ChallengeRequest, ChallengeParticipant, Badge, UserBadge } from '../models/challenge.model';
import { ApiResponse } from '../models/report.model';
import { apiEndpoints } from '../core/config/api.config';

@Injectable({
  providedIn: 'root'
})
export class ChallengeService {
  constructor(private http: HttpClient) {}

  createChallenge(request: ChallengeRequest): Observable<ApiResponse<Challenge>> {
    return this.http.post<ApiResponse<Challenge>>(apiEndpoints.community.challenges, request);
  }

  getAllChallenges(): Observable<ApiResponse<Challenge[]>> {
    return this.http.get<ApiResponse<Challenge[]>>(apiEndpoints.community.challenges);
  }

  getActiveChallenges(): Observable<ApiResponse<Challenge[]>> {
    return this.http.get<ApiResponse<Challenge[]>>(`${apiEndpoints.community.challenges}/active`);
  }

  joinChallenge(challengeId: number): Observable<ApiResponse<ChallengeParticipant>> {
    return this.http.post<ApiResponse<ChallengeParticipant>>(`${apiEndpoints.community.challenges}/${challengeId}/join`, {});
  }

  getChallengeLeaderboard(challengeId: number): Observable<ApiResponse<ChallengeParticipant[]>> {
    return this.http.get<ApiResponse<ChallengeParticipant[]>>(`${apiEndpoints.community.challenges}/${challengeId}/leaderboard`);
  }

  updateChallengeScore(challengeId: number, score: number): Observable<ApiResponse<ChallengeParticipant>> {
    return this.http.patch<ApiResponse<ChallengeParticipant>>(
      `${apiEndpoints.community.challenges}/${challengeId}/score`,
      { score }
    );
  }

  getBadges(): Observable<ApiResponse<Badge[]>> {
    return this.http.get<ApiResponse<Badge[]>>(apiEndpoints.community.badges);
  }

  getMyBadges(): Observable<ApiResponse<UserBadge[]>> {
    return this.http.get<ApiResponse<UserBadge[]>>(apiEndpoints.community.myBadges);
  }
}

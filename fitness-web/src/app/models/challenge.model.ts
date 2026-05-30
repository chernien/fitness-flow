export interface Challenge {
  id: number;
  name: string;
  description: string;
  activityType: string;
  targetValue: number;
  unit: string;
  status: string;
  startDate: string;
  endDate: string;
  createdAt: string;
}

export interface ChallengeParticipant {
  id: number;
  user: { id: number; firstName?: string; lastName?: string; email?: string; } | null;
  score: number;
  ranking: number;
  joinedAt: string;
}

export interface ChallengeRequest {
  name: string;
  description: string;
  activityType: string;
  targetValue: number;
  unit: string;
  startDate: string;
  endDate: string;
}

export interface Badge {
  id: number;
  name: string;
  description: string;
  iconUrl?: string;
  criteria?: string;
}

export interface UserBadge {
  id: number;
  badge: { id: number; name?: string; } | null;
  earnedAt: string;
}

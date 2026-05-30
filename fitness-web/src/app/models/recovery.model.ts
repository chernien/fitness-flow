export interface RecoveryLog {
  id: number;
  userId: number;
  sleepHours: number;
  restingHeartRate: number;
  stressLevel: number;
  fatigueLevel: number;
  hydrationLiters?: number;
  stretchingDone?: boolean;
  notes?: string;
  logDate: string;
  createdAt: string;
  updatedAt: string;
}

export interface RecoveryLogRequest {
  sleepHours: number;
  restingHeartRate: number;
  stressLevel: number;
  fatigueLevel: number;
  hydrationLiters?: number;
  stretchingDone?: boolean;
  notes?: string;
  logDate: string;
}

export interface Injury {
  id: number;
  bodyPart: string;
  severity: string;
  description: string;
  injuryDate: string;
  treatment?: string;
  resolvedDate?: string;
  resolved: boolean;
  createdAt: string;
}

export interface InjuryRequest {
  bodyPart: string;
  severity: string;
  description: string;
  injuryDate: string;
  treatment?: string;
}

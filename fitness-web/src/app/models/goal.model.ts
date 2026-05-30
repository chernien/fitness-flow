export interface Goal {
  id: number;
  userId: number;
  title: string;
  description: string;
  type: string;
  targetValue: number;
  currentValue: number;
  unit: string;
  status: string;
  progressPercent?: number;
  startDate: string;
  endDate: string;
  createdAt: string;
}

export interface GoalRequest {
  type: string;
  title: string;
  description: string;
  targetValue: number;
  unit: string;
  startDate: string;
  endDate: string;
}

export interface GoalResponse {
  id: number;
  userId: number;
  title: string;
  description: string;
  type: string;
  targetValue: number;
  currentValue: number;
  unit: string;
  status: string;
  progressPercent?: number;
  startDate: string;
  endDate: string;
  createdAt: string;
}

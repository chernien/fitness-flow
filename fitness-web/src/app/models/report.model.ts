export interface Report {
  id: number;
  reportType: string;
  period?: string;
  startDate?: string;
  endDate?: string;
  totalActivities?: number;
  totalDistanceKm?: number;
  totalCaloriesBurned?: number;
  totalDurationMinutes?: number;
  goalsCompleted?: number;
  summaryData?: string;
  createdAt: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

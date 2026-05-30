export interface Activity {
  id: number;
  userId: number;
  type: string;
  durationMinutes: number;
  caloriesBurned: number;
  distanceKm: number;
  averageSpeedKmh?: number;
  averageHeartRate?: number;
  averageCadence?: number;
  notes?: string;
  activityDate: string;
  fromSensor: boolean;
  createdAt: string;
}

export interface ActivityRequest {
  type: string;
  durationMinutes: number;
  caloriesBurned: number;
  distanceKm: number;
  averageSpeedKmh?: number;
  averageHeartRate?: number;
  averageCadence?: number;
  notes?: string;
  activityDate: string;
  fromSensor: boolean;
}

export interface ActivityResponse {
  id: number;
  userId: number;
  type: string;
  durationMinutes: number;
  caloriesBurned: number;
  distanceKm: number;
  averageSpeedKmh?: number;
  averageHeartRate?: number;
  averageCadence?: number;
  notes?: string;
  activityDate: string;
  fromSensor: boolean;
  createdAt: string;
}

export interface ActivitySensorData {
  id: number;
  activityId: number;
  heartRate: number;
  steps: number;
  timestamp: string;
}

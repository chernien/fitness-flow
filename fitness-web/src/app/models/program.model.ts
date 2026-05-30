export interface TrainingProgram {
  id: number;
  name: string;
  description: string;
  type: string;
  difficultyLevel: string;
  durationWeeks?: number;
  sessionsPerWeek?: number;
  objectives?: string;
  createdAt: string;
}

export interface UserProgram {
  id: number;
  program: { id: number; name: string; type?: string; difficultyLevel?: string; } | null;
  startDate: string;
  endDate?: string;
  active: boolean;
  currentWeek?: number;
  currentDay?: number;
  customizations?: string;
  createdAt: string;
}

export interface ProgramSession {
  id: number;
  programId: number;
  sessionNumber: number;
  name: string;
  description: string;
  duration: number;
  exercises: string;
}

export interface ProgramRequest {
  name: string;
  description: string;
  type: string;
  difficultyLevel: string;
  duration: number;
  sessionsPerWeek: number;
}

export interface ProgramProgressUpdateRequest {
  currentWeek: number;
  currentDay: number;
  customizations?: string;
}

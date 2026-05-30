export const API_BASE_URL = 'http://localhost:8080';

export const apiEndpoints = {
  auth: {
    root: `${API_BASE_URL}/api/auth`,
    login: `${API_BASE_URL}/api/auth/login`,
    register: `${API_BASE_URL}/api/auth/register`
  },
  users: {
    me: `${API_BASE_URL}/api/users/me`,
    password: `${API_BASE_URL}/api/users/me/password`
  },
  activities: {
    root: `${API_BASE_URL}/api/activities`,
    predictCalories: `${API_BASE_URL}/api/activities/predict-calories`
  },
  analytics: {
    performance: `${API_BASE_URL}/api/analytics/performance`,
    compare: `${API_BASE_URL}/api/analytics/compare`
  },
  goals: {
    root: `${API_BASE_URL}/api/goals`
  },
  programs: {
    root: `${API_BASE_URL}/api/programs`,
    mine: `${API_BASE_URL}/api/programs/my`
  },
  nutrition: {
    root: `${API_BASE_URL}/api/nutrition`,
    meals: `${API_BASE_URL}/api/nutrition/meals`,
    mealHistory: `${API_BASE_URL}/api/nutrition/meals/history`,
    summary: `${API_BASE_URL}/api/nutrition/summary`,
    foodItems: `${API_BASE_URL}/api/nutrition/food-items`
  },
  recovery: {
    root: `${API_BASE_URL}/api/recovery`,
    logs: `${API_BASE_URL}/api/recovery/logs`,
    injuries: `${API_BASE_URL}/api/recovery/injuries`
  },
  community: {
    challenges: `${API_BASE_URL}/api/community/challenges`,
    badges: `${API_BASE_URL}/api/community/badges`,
    myBadges: `${API_BASE_URL}/api/community/badges/me`
  },
  notifications: {
    root: `${API_BASE_URL}/api/notifications`,
    unread: `${API_BASE_URL}/api/notifications/unread`,
    count: `${API_BASE_URL}/api/notifications/count`,
    readAll: `${API_BASE_URL}/api/notifications/read-all`
  },
  reports: {
    root: `${API_BASE_URL}/api/reports`,
    weekly: `${API_BASE_URL}/api/reports/weekly`,
    monthly: `${API_BASE_URL}/api/reports/monthly`,
    export: `${API_BASE_URL}/api/reports/export`
  }
} as const;

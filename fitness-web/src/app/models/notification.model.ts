export interface Notification {
  id: number;
  userId: number;
  title: string;
  message: string;
  type: string;
  isRead: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface NotificationRequest {
  type: string;
  title: string;
  message: string;
  scheduledAt: string;
}

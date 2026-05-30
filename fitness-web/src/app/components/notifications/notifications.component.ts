import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import Swal from 'sweetalert2';
import { NotificationService } from '../../services/notification.service';
import { Notification, NotificationRequest } from '../../models/notification.model';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './notifications.component.html',
  styleUrl: './notifications.component.css'
})
export class NotificationsComponent implements OnInit {
  notifications: Notification[] = [];
  unreadNotifications: Notification[] = [];
  unreadCount = 0;
  loading = true;
  error = '';
  showOnlyUnread = false;
  showScheduleForm = false;

  readonly notificationTypes = ['WORKOUT_REMINDER', 'HYDRATION_REMINDER', 'NUTRITION_REMINDER', 'RECOVERY_REMINDER', 'GOAL_ACHIEVED', 'CHALLENGE_INVITE', 'BADGE_EARNED', 'GENERAL'];
  readonly minScheduledAt = new Date().toISOString().slice(0, 16);

  scheduleForm: NotificationRequest = {
    type: 'WORKOUT',
    title: '',
    message: '',
    scheduledAt: this.minScheduledAt
  };

  constructor(
    private notificationService: NotificationService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.loadNotifications();
    this.loadUnreadCount();
  }

  loadNotifications() {
    this.loading = true;
    this.notificationService.getAllNotifications().subscribe({
      next: (r) => {
        this.notifications = r.data || [];
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error = err.error?.message || 'Failed to load notifications';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  loadUnreadOnly() {
    this.loading = true;
    this.notificationService.getUnreadNotifications().subscribe({
      next: (r) => {
        this.unreadNotifications = r.data || [];
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error = err.error?.message || 'Failed to load unread notifications';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  loadUnreadCount() {
    this.notificationService.getUnreadCount().subscribe({
      next: (r) => { this.unreadCount = r.data || 0; this.cdr.markForCheck(); }
    });
  }

  toggleUnreadFilter() {
    this.showOnlyUnread = !this.showOnlyUnread;
    if (this.showOnlyUnread) {
      this.loadUnreadOnly();
    } else {
      this.loadNotifications();
    }
  }

  markAsRead(id: number) {
    this.notificationService.markAsRead(id).subscribe({
      next: () => { this.refresh(); },
      error: (err) => { this.error = err.error?.message || 'Failed to mark as read'; }
    });
  }

  markAllAsRead() {
    this.notificationService.markAllAsRead().subscribe({
      next: (r) => {
        void Swal.fire({ icon: 'success', title: 'Done!', text: r.message || 'All marked as read!', confirmButtonText: 'OK' })
          .then(() => this.refresh());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to mark all as read'; }
    });
  }

  deleteNotification(id: number) {
    void Swal.fire({
      title: 'Delete notification?', icon: 'warning',
      showCancelButton: true, confirmButtonText: 'Delete', cancelButtonText: 'Cancel'
    }).then(result => {
      if (result.isConfirmed) {
        this.notificationService.deleteNotification(id).subscribe({
          next: () => this.refresh(),
          error: (err) => { this.error = err.error?.message || 'Failed to delete'; }
        });
      }
    });
  }

  scheduleNotification() {
    if (!this.scheduleForm.title || !this.scheduleForm.message) {
      this.error = 'Title and message are required';
      return;
    }
    this.notificationService.scheduleNotification(this.scheduleForm).subscribe({
      next: (r) => {
        this.showScheduleForm = false;
        this.resetScheduleForm();
        void Swal.fire({ icon: 'success', title: 'Scheduled!', text: r.message || 'Notification scheduled!', confirmButtonText: 'OK' });
      },
      error: (err) => { this.error = err.error?.message || 'Failed to schedule notification'; }
    });
  }

  private refresh() {
    this.error = '';
    if (this.showOnlyUnread) {
      this.loadUnreadOnly();
    } else {
      this.loadNotifications();
    }
    this.loadUnreadCount();
  }

  private resetScheduleForm() {
    this.scheduleForm = {
      type: 'WORKOUT',
      title: '',
      message: '',
      scheduledAt: new Date().toISOString().slice(0, 16)
    };
  }

  get displayedNotifications(): Notification[] {
    return this.showOnlyUnread ? this.unreadNotifications : this.notifications;
  }
}

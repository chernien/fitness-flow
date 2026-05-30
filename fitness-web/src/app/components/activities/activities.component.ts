import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import Swal from 'sweetalert2';
import { ActivityService } from '../../services/activity.service';
import { Activity, ActivityRequest } from '../../models/activity.model';

@Component({
  selector: 'app-activities',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './activities.component.html',
  styleUrl: './activities.component.css'
})
export class ActivitiesComponent implements OnInit {
  activities: Activity[] = [];
  loading = true;
  error = '';
  showForm = false;
  showEditForm = false;
  editingId: number | null = null;
  readonly now = new Date().toISOString().slice(0, 16);

  // Filters
  filterType = '';
  filterFrom = '';
  filterTo = '';

  readonly activityTypes = ['RUNNING', 'CYCLING', 'SWIMMING', 'WALKING', 'HIKING', 'WEIGHTLIFTING', 'YOGA', 'FOOTBALL', 'BASKETBALL', 'TENNIS', 'OTHER'];

  form: ActivityRequest = this.createEmptyForm();
  editForm: ActivityRequest = this.createEmptyForm();
  estimatingCalories = false;

  constructor(
    private activityService: ActivityService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.loadActivities();
  }

  loadActivities() {
    this.loading = true;
    this.activityService.getAllActivities().subscribe({
      next: (response) => {
        this.activities = response.data || [];
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error = err.error?.message || 'Failed to load activities';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  applyFilters() {
    this.error = '';
    if (this.filterType && !this.filterFrom && !this.filterTo) {
      this.loading = true;
      this.activityService.filterByType(this.filterType).subscribe({
        next: (res) => { this.activities = res.data || []; this.loading = false; this.cdr.markForCheck(); },
        error: (err) => { this.error = err.error?.message || 'Filter failed'; this.loading = false; this.cdr.markForCheck(); }
      });
    } else if (this.filterFrom && this.filterTo) {
      this.loading = true;
      const from = this.filterFrom + ':00';
      const to = this.filterTo + ':00';
      this.activityService.filterByPeriod(from, to).subscribe({
        next: (res) => { this.activities = res.data || []; this.loading = false; this.cdr.markForCheck(); },
        error: (err) => { this.error = err.error?.message || 'Filter failed'; this.loading = false; this.cdr.markForCheck(); }
      });
    } else {
      this.loadActivities();
    }
  }

  clearFilters() {
    this.filterType = '';
    this.filterFrom = '';
    this.filterTo = '';
    this.loadActivities();
  }

  addActivity() {
    this.error = '';
    this.form.type = this.form.type.trim().toUpperCase();
    if (!this.form.type || !this.form.durationMinutes || !this.form.activityDate) {
      this.error = 'Please fill required fields';
      return;
    }
    this.activityService.createActivity(this.form).subscribe({
      next: (response) => {
        this.showForm = false;
        this.form = this.createEmptyForm();
        void Swal.fire({ icon: 'success', title: 'Success', text: response.message || 'Activity created!', confirmButtonText: 'OK' })
          .then(() => this.loadActivities());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to create activity'; }
    });
  }

  openEdit(activity: Activity) {
    this.editingId = activity.id;
    this.editForm = {
      type: activity.type,
      durationMinutes: activity.durationMinutes,
      caloriesBurned: activity.caloriesBurned,
      distanceKm: activity.distanceKm,
      averageSpeedKmh: activity.averageSpeedKmh,
      averageHeartRate: activity.averageHeartRate,
      averageCadence: activity.averageCadence,
      notes: activity.notes,
      activityDate: activity.activityDate?.toString().slice(0, 16),
      fromSensor: activity.fromSensor
    };
    this.showEditForm = true;
    this.showForm = false;
  }

  saveEdit() {
    if (!this.editingId) return;
    this.editForm.type = this.editForm.type.trim().toUpperCase();
    this.activityService.updateActivity(this.editingId, this.editForm).subscribe({
      next: (response) => {
        this.showEditForm = false;
        this.editingId = null;
        void Swal.fire({ icon: 'success', title: 'Updated!', text: response.message || 'Activity updated!', confirmButtonText: 'OK' })
          .then(() => this.loadActivities());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to update'; }
    });
  }

  cancelEdit() {
    this.showEditForm = false;
    this.editingId = null;
  }

  /** Demande au backend (qui appelle l'IA) une estimation des calories brûlées. */
  estimateCalories() {
    if (!this.form.durationMinutes || !this.form.averageHeartRate) {
      void Swal.fire({
        icon: 'info',
        title: 'Champs requis',
        text: 'Renseignez la durée et la fréquence cardiaque moyenne pour estimer les calories.'
      });
      return;
    }
    this.estimatingCalories = true;
    this.activityService.predictCalories(this.form.durationMinutes, this.form.averageHeartRate).subscribe({
      next: (res) => {
        this.form.caloriesBurned = Math.round(res.data ?? 0);
        this.estimatingCalories = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.estimatingCalories = false;
        this.cdr.markForCheck();
        void Swal.fire({
          icon: 'error',
          title: 'Estimation impossible',
          text: err.error?.message || 'Le service IA est indisponible. Vérifie qu\'il est bien lancé.'
        });
      }
    });
  }

  deleteActivity(id: number) {
    void Swal.fire({
      title: 'Delete activity?', text: 'This action cannot be undone.',
      icon: 'warning', showCancelButton: true,
      confirmButtonText: 'Yes, delete', cancelButtonText: 'Cancel'
    }).then(result => {
      if (result.isConfirmed) {
        this.activityService.deleteActivity(id).subscribe({
          next: (response) => {
            void Swal.fire({ icon: 'success', title: 'Deleted!', text: response.message || 'Activity deleted!', confirmButtonText: 'OK' })
              .then(() => this.loadActivities());
          },
          error: (err) => { this.error = err.error?.message || 'Failed to delete'; }
        });
      }
    });
  }

  private createEmptyForm(): ActivityRequest {
    return {
      type: 'RUNNING',
      durationMinutes: 0,
      caloriesBurned: 0,
      distanceKm: 0,
      averageSpeedKmh: 0,
      averageHeartRate: 0,
      averageCadence: 0,
      notes: '',
      activityDate: this.now,
      fromSensor: false
    };
  }
}

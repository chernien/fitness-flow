import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize, timeout } from 'rxjs/operators';
import Swal from 'sweetalert2';
import { GoalService } from '../../services/goal.service';
import { Goal, GoalRequest } from '../../models/goal.model';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-goals',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './goals.component.html',
  styleUrl: './goals.component.css'
})
export class GoalsComponent implements OnInit {
  goals: Goal[] = [];
  loading = true;
  error = '';
  showForm = false;
  showEditForm = false;
  showProgressForm = false;
  editingId: number | null = null;
  progressGoalId: number | null = null;
  progressValue = 0;
  readonly today = new Date().toISOString().split('T')[0];

  readonly goalTypes = ['WEIGHT_LOSS', 'MUSCLE_GAIN', 'ENDURANCE', 'FLEXIBILITY', 'DISTANCE', 'CALORIES_BURNED', 'ACTIVITY_FREQUENCY', 'CUSTOM'];

  form: GoalRequest = this.createEmptyForm();
  editForm: GoalRequest = this.createEmptyForm();

  constructor(
    private goalService: GoalService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.loadGoals();
  }

  loadGoals() {
    if (!this.authService.getToken()) {
      this.error = 'Authentication token missing. Please login again.';
      this.loading = false;
      return;
    }
    this.error = '';
    this.loading = true;
    this.goalService.getAllGoals()
      .pipe(
        timeout(10000),
        finalize(() => { this.loading = false; this.cdr.markForCheck(); })
      )
      .subscribe({
        next: (response) => {
          this.goals = response.data || [];
          this.cdr.markForCheck();
        },
        error: (err) => {
          this.goals = [];
          this.error = err.name === 'TimeoutError'
            ? 'Loading goals timed out. Please try again.'
            : err.error?.message || 'Failed to load goals';
          this.cdr.markForCheck();
        }
      });
  }

  addGoal() {
    this.error = '';
    this.form.type = this.form.type.trim().toUpperCase();
    if (!this.form.title || !this.form.type || !this.form.startDate || !this.form.endDate) {
      this.error = 'Please fill required fields';
      return;
    }
    if (this.form.endDate < this.form.startDate) {
      this.error = 'End date must be after start date';
      return;
    }
    this.goalService.createGoal(this.form).subscribe({
      next: (response) => {
        this.showForm = false;
        this.form = this.createEmptyForm();
        void Swal.fire({ icon: 'success', title: 'Goal Created!', text: response.message || 'Goal created successfully!', confirmButtonText: 'OK' })
          .then(() => this.loadGoals());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to create goal'; }
    });
  }

  openEdit(goal: Goal) {
    this.editingId = goal.id;
    this.editForm = {
      type: goal.type,
      title: goal.title,
      description: goal.description,
      targetValue: goal.targetValue,
      unit: goal.unit,
      startDate: goal.startDate?.toString().split('T')[0],
      endDate: goal.endDate?.toString().split('T')[0]
    };
    this.showEditForm = true;
    this.showForm = false;
    this.showProgressForm = false;
  }

  saveEdit() {
    if (!this.editingId) return;
    this.editForm.type = this.editForm.type.trim().toUpperCase();
    this.goalService.updateGoal(this.editingId, this.editForm).subscribe({
      next: (response) => {
        this.showEditForm = false;
        this.editingId = null;
        void Swal.fire({ icon: 'success', title: 'Updated!', text: response.message || 'Goal updated!', confirmButtonText: 'OK' })
          .then(() => this.loadGoals());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to update goal'; }
    });
  }

  openProgress(goal: Goal) {
    this.progressGoalId = goal.id;
    this.progressValue = goal.currentValue || 0;
    this.showProgressForm = true;
    this.showEditForm = false;
    this.showForm = false;
  }

  saveProgress() {
    if (!this.progressGoalId) return;
    this.goalService.updateGoalProgress(this.progressGoalId, this.progressValue).subscribe({
      next: (response) => {
        this.showProgressForm = false;
        this.progressGoalId = null;
        void Swal.fire({ icon: 'success', title: 'Progress Updated!', text: response.message || 'Progress updated!', confirmButtonText: 'OK' })
          .then(() => this.loadGoals());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to update progress'; }
    });
  }

  deleteGoal(id: number) {
    void Swal.fire({
      title: 'Delete goal?', text: 'This action cannot be undone.',
      icon: 'warning', showCancelButton: true,
      confirmButtonText: 'Yes, delete', cancelButtonText: 'Cancel'
    }).then(result => {
      if (result.isConfirmed) {
        this.goalService.deleteGoal(id).subscribe({
          next: (response) => {
            void Swal.fire({ icon: 'success', title: 'Deleted!', text: response.message || 'Goal deleted!', confirmButtonText: 'OK' })
              .then(() => this.loadGoals());
          },
          error: (err) => { this.error = err.error?.message || 'Failed to delete'; }
        });
      }
    });
  }

  getProgressPercent(goal: Goal): number {
    if (!goal.targetValue || goal.targetValue === 0) return 0;
    return Math.min(100, Math.round((goal.currentValue / goal.targetValue) * 100));
  }

  cancelEdit() { this.showEditForm = false; this.editingId = null; }
  cancelProgress() { this.showProgressForm = false; this.progressGoalId = null; }

  private createEmptyForm(): GoalRequest {
    return { type: 'WEIGHT_LOSS', title: '', description: '', targetValue: 0, unit: 'kg', startDate: this.today, endDate: this.today };
  }
}

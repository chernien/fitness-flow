import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import Swal from 'sweetalert2';
import { RecoveryService } from '../../services/recovery.service';
import { RecoveryLog, RecoveryLogRequest, Injury, InjuryRequest } from '../../models/recovery.model';

@Component({
  selector: 'app-recovery',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './recovery.component.html',
  styleUrl: './recovery.component.css'
})
export class RecoveryComponent implements OnInit {
  logs: RecoveryLog[] = [];
  injuries: Injury[] = [];
  loading = true;
  error = '';
  activeTab: 'logs' | 'injuries' = 'logs';

  showLogForm = false;
  showEditLogForm = false;
  showInjuryForm = false;
  editingLogId: number | null = null;

  readonly today = new Date().toISOString().split('T')[0];
  readonly severities = ['MILD', 'MODERATE', 'SEVERE'];

  logForm: RecoveryLogRequest = this.emptyLog();
  editLogForm: RecoveryLogRequest = this.emptyLog();
  injuryForm: InjuryRequest = this.emptyInjury();

  constructor(
    private recoveryService: RecoveryService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.loadLogs();
    this.loadInjuries();
  }

  loadLogs() {
    this.recoveryService.getRecoveryLogs().subscribe({
      next: (r) => { this.logs = r.data || []; this.loading = false; this.cdr.markForCheck(); },
      error: (err) => { this.error = err.error?.message || 'Failed to load logs'; this.loading = false; this.cdr.markForCheck(); }
    });
  }

  loadInjuries() {
    this.recoveryService.getInjuries().subscribe({
      next: (r) => { this.injuries = r.data || []; this.cdr.markForCheck(); },
      error: (err) => { this.error = err.error?.message || 'Failed to load injuries'; this.cdr.markForCheck(); }
    });
  }

  addLog() {
    if (!this.logForm.logDate) { this.error = 'Log date is required'; return; }
    this.recoveryService.createRecoveryLog(this.logForm).subscribe({
      next: (r) => {
        this.showLogForm = false;
        this.logForm = this.emptyLog();
        void Swal.fire({ icon: 'success', title: 'Logged!', text: r.message || 'Recovery log saved!', confirmButtonText: 'OK' })
          .then(() => this.loadLogs());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to save log'; }
    });
  }

  openEditLog(log: RecoveryLog) {
    this.editingLogId = log.id;
    this.editLogForm = {
      logDate: log.logDate?.toString().split('T')[0],
      sleepHours: log.sleepHours,
      restingHeartRate: log.restingHeartRate,
      stressLevel: log.stressLevel,
      fatigueLevel: log.fatigueLevel,
      hydrationLiters: log.hydrationLiters,
      stretchingDone: log.stretchingDone,
      notes: log.notes
    };
    this.showEditLogForm = true;
    this.showLogForm = false;
  }

  saveEditLog() {
    if (!this.editingLogId) return;
    this.recoveryService.updateRecoveryLog(this.editingLogId, this.editLogForm).subscribe({
      next: (r) => {
        this.showEditLogForm = false;
        this.editingLogId = null;
        void Swal.fire({ icon: 'success', title: 'Updated!', text: r.message || 'Log updated!', confirmButtonText: 'OK' })
          .then(() => this.loadLogs());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to update log'; }
    });
  }

  addInjury() {
    if (!this.injuryForm.bodyPart || !this.injuryForm.injuryDate) {
      this.error = 'Body part and injury date are required';
      return;
    }
    this.recoveryService.createInjury(this.injuryForm).subscribe({
      next: (r) => {
        this.showInjuryForm = false;
        this.injuryForm = this.emptyInjury();
        void Swal.fire({ icon: 'success', title: 'Injury Recorded!', text: r.message || 'Injury saved!', confirmButtonText: 'OK' })
          .then(() => this.loadInjuries());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to save injury'; }
    });
  }

  resolveInjury(id: number) {
    void Swal.fire({
      title: 'Mark as resolved?', icon: 'question',
      showCancelButton: true, confirmButtonText: 'Yes', cancelButtonText: 'Cancel'
    }).then(result => {
      if (result.isConfirmed) {
        this.recoveryService.resolveInjury(id).subscribe({
          next: (r) => {
            void Swal.fire({ icon: 'success', title: 'Resolved!', text: r.message || 'Injury resolved!', confirmButtonText: 'OK' })
              .then(() => this.loadInjuries());
          },
          error: (err) => { this.error = err.error?.message || 'Failed to resolve'; }
        });
      }
    });
  }

  cancelEditLog() { this.showEditLogForm = false; this.editingLogId = null; }

  private emptyLog(): RecoveryLogRequest {
    return { logDate: this.today, sleepHours: 7, restingHeartRate: 60, stressLevel: 3, fatigueLevel: 3, hydrationLiters: 2, stretchingDone: false, notes: '' };
  }

  private emptyInjury(): InjuryRequest {
    return { bodyPart: '', description: '', severity: 'MILD', injuryDate: this.today, treatment: '' };
  }
}

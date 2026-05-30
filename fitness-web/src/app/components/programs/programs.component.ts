import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import Swal from 'sweetalert2';
import { ProgramService } from '../../services/program.service';
import { TrainingProgram, UserProgram, ProgramProgressUpdateRequest } from '../../models/program.model';

@Component({
  selector: 'app-programs',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './programs.component.html',
  styleUrl: './programs.component.css'
})
export class ProgramsComponent implements OnInit {
  programs: TrainingProgram[] = [];
  myPrograms: UserProgram[] = [];
  loading = true;
  error = '';
  filterType = '';
  activeTab: 'available' | 'mine' = 'available';

  showProgressForm = false;
  editingUserProgramId: number | null = null;
  progressForm: ProgramProgressUpdateRequest = { currentWeek: 1, currentDay: 1, customizations: '' };

  readonly programTypes = ['WEIGHT_LOSS', 'MUSCLE_GAIN', 'RACE_PREP', 'FLEXIBILITY', 'GENERAL_FITNESS'];

  constructor(
    private programService: ProgramService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.loadPrograms();
    this.loadMyPrograms();
  }

  loadPrograms() {
    this.loading = true;
    const obs = this.filterType
      ? this.programService.getProgramByType(this.filterType)
      : this.programService.getAllPrograms();
    obs.subscribe({
      next: (r) => { this.programs = r.data || []; this.loading = false; this.cdr.markForCheck(); },
      error: (err) => { this.error = err.error?.message || 'Failed to load programs'; this.loading = false; this.cdr.markForCheck(); }
    });
  }

  loadMyPrograms() {
    this.programService.getMyPrograms().subscribe({
      next: (r) => { this.myPrograms = r.data || []; this.cdr.markForCheck(); },
      error: (err) => { this.error = err.error?.message || 'Failed to load my programs'; this.cdr.markForCheck(); }
    });
  }

  applyFilter() { this.loadPrograms(); }
  clearFilter() { this.filterType = ''; this.loadPrograms(); }

  enrollProgram(programId: number) {
    this.programService.enrollProgram(programId).subscribe({
      next: (r) => {
        void Swal.fire({ icon: 'success', title: 'Enrolled!', text: r.message || 'You are now enrolled!', confirmButtonText: 'OK' })
          .then(() => { this.loadMyPrograms(); this.activeTab = 'mine'; });
      },
      error: (err) => { this.error = err.error?.message || 'Failed to enroll'; }
    });
  }

  openProgress(userProgram: UserProgram) {
    this.editingUserProgramId = userProgram.id;
    this.progressForm = {
      currentWeek: userProgram.currentWeek || 1,
      currentDay: userProgram.currentDay || 1,
      customizations: userProgram.customizations || ''
    };
    this.showProgressForm = true;
  }

  saveProgress() {
    if (!this.editingUserProgramId) return;
    this.programService.updateProgramProgress(this.editingUserProgramId, this.progressForm).subscribe({
      next: (r) => {
        this.showProgressForm = false;
        this.editingUserProgramId = null;
        void Swal.fire({ icon: 'success', title: 'Progress Updated!', text: r.message || 'Program progress saved!', confirmButtonText: 'OK' })
          .then(() => this.loadMyPrograms());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to update progress'; }
    });
  }

  cancelProgress() { this.showProgressForm = false; this.editingUserProgramId = null; }

  isEnrolled(programId: number): boolean {
    return this.myPrograms.some(up => up.program?.id === programId);
  }

  getProgramName(up: UserProgram): string {
    return up.program?.name || `Program #${up.id}`;
  }
}

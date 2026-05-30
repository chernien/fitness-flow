import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import Swal from 'sweetalert2';
import { ReportService } from '../../services/report.service';
import { AnalyticsService, PerformanceStats } from '../../services/analytics.service';
import { Report } from '../../models/report.model';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reports.component.html',
  styleUrl: './reports.component.css'
})
export class ReportsComponent implements OnInit {
  reports: Report[] = [];
  weeklyStats: PerformanceStats | null = null;
  monthlyStats: PerformanceStats | null = null;
  yearlyStats: PerformanceStats | null = null;
  compareResult: PerformanceStats | null = null;
  comparePeriod1 = 'week';
  comparePeriod2 = 'month';
  loading = true;
  error = '';

  constructor(
    private reportService: ReportService,
    private analyticsService: AnalyticsService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.loadReports();
    this.loadStats();
  }

  loadReports() {
    this.reportService.getAllReports().subscribe({
      next: (response) => {
        this.reports = response.data || [];
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error = err.error?.message || 'Failed to load reports';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  loadStats() {
    this.analyticsService.getWeeklyPerformance().subscribe({
      next: (response) => { this.weeklyStats = response.data; this.cdr.markForCheck(); }
    });
    this.analyticsService.getMonthlyPerformance().subscribe({
      next: (response) => { this.monthlyStats = response.data; this.cdr.markForCheck(); }
    });
    this.analyticsService.getYearlyPerformance().subscribe({
      next: (response) => { this.yearlyStats = response.data; this.cdr.markForCheck(); }
    });
  }

  comparePeriodsAction() {
    this.analyticsService.comparePeriods(this.comparePeriod1, this.comparePeriod2).subscribe({
      next: (response) => { this.compareResult = response.data; this.cdr.markForCheck(); },
      error: (err) => { this.error = err.error?.message || 'Failed to compare periods'; }
    });
  }

  generateWeeklyReport() {
    this.reportService.generateWeeklyReport().subscribe({
      next: (response) => {
        void Swal.fire({ icon: 'success', title: 'Success', text: response.message || 'Weekly report generated!', confirmButtonText: 'OK' })
          .then(() => this.refreshPageData());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to generate report'; }
    });
  }

  generateMonthlyReport() {
    this.reportService.generateMonthlyReport().subscribe({
      next: (response) => {
        void Swal.fire({ icon: 'success', title: 'Success', text: response.message || 'Monthly report generated!', confirmButtonText: 'OK' })
          .then(() => this.refreshPageData());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to generate report'; }
    });
  }

  exportToCsv() {
    this.reportService.exportToCsv().subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'fitness-report.csv';
        a.click();
        window.URL.revokeObjectURL(url);
      },
      error: () => { this.error = 'Failed to export CSV'; }
    });
  }

  private refreshPageData() {
    this.error = '';
    this.loadReports();
    this.loadStats();
  }
}

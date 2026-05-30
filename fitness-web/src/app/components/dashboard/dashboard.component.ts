import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { ActivityService } from '../../services/activity.service';
import { GoalService } from '../../services/goal.service';
import { User } from '../../models/auth.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit, OnDestroy {
  user: User | null = null;
  activitiesCount = 0;
  goalsCount = 0;
  loading = true;

  private userSub!: Subscription;

  constructor(
    private authService: AuthService,
    private activityService: ActivityService,
    private goalService: GoalService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
      return;
    }

    // Keep user card in sync reactively (works with zoneless CD)
    this.userSub = this.authService.user$.subscribe(user => {
      this.user = user;
      this.cdr.markForCheck();
    });

    this.loadDashboard();
  }

  ngOnDestroy() {
    this.userSub?.unsubscribe();
  }

  loadDashboard() {
    this.activityService.getAllActivities().subscribe({
      next: (response) => {
        this.activitiesCount = response.data?.length || 0;
        this.cdr.markForCheck();
      },
      error: () => {
        this.activitiesCount = 0;
        this.cdr.markForCheck();
      }
    });

    this.goalService.getAllGoals().subscribe({
      next: (response) => {
        this.goalsCount = response.data?.length || 0;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.goalsCount = 0;
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}

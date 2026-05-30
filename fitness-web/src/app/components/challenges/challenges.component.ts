import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import Swal from 'sweetalert2';
import { ChallengeService } from '../../services/challenge.service';
import { Challenge, ChallengeRequest, ChallengeParticipant, Badge, UserBadge } from '../../models/challenge.model';

@Component({
  selector: 'app-challenges',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './challenges.component.html',
  styleUrl: './challenges.component.css'
})
export class ChallengesComponent implements OnInit {
  allChallenges: Challenge[] = [];
  activeChallenges: Challenge[] = [];
  badges: Badge[] = [];
  myBadges: UserBadge[] = [];
  leaderboard: ChallengeParticipant[] = [];
  leaderboardChallengeId: number | null = null;

  loading = true;
  error = '';
  activeTab: 'active' | 'all' | 'badges' = 'active';

  showCreateForm = false;
  showScoreForm = false;
  showLeaderboard = false;
  selectedChallengeId: number | null = null;
  myScore = 0;

  readonly activityTypes = ['RUNNING', 'CYCLING', 'SWIMMING', 'WALKING', 'HIKING', 'WEIGHTLIFTING', 'YOGA', 'FOOTBALL', 'BASKETBALL', 'TENNIS', 'OTHER'];
  readonly today = new Date().toISOString().split('T')[0];

  createForm: ChallengeRequest = this.emptyForm();

  constructor(
    private challengeService: ChallengeService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.loadActiveChallenges();
    this.loadAllChallenges();
    this.loadBadges();
  }

  loadActiveChallenges() {
    this.loading = true;
    this.challengeService.getActiveChallenges().subscribe({
      next: (r) => { this.activeChallenges = r.data || []; this.loading = false; this.cdr.markForCheck(); },
      error: (err) => { this.error = err.error?.message || 'Failed to load challenges'; this.loading = false; this.cdr.markForCheck(); }
    });
  }

  loadAllChallenges() {
    this.challengeService.getAllChallenges().subscribe({
      next: (r) => { this.allChallenges = r.data || []; this.cdr.markForCheck(); },
      error: () => {}
    });
  }

  loadBadges() {
    this.challengeService.getBadges().subscribe({
      next: (r) => { this.badges = r.data || []; this.cdr.markForCheck(); }
    });
    this.challengeService.getMyBadges().subscribe({
      next: (r) => { this.myBadges = r.data || []; this.cdr.markForCheck(); }
    });
  }

  createChallenge() {
    if (!this.createForm.name || !this.createForm.startDate || !this.createForm.endDate) {
      this.error = 'Please fill all required fields';
      return;
    }
    this.challengeService.createChallenge(this.createForm).subscribe({
      next: (r) => {
        this.showCreateForm = false;
        this.createForm = this.emptyForm();
        void Swal.fire({ icon: 'success', title: 'Challenge Created!', text: r.message || 'Challenge created!', confirmButtonText: 'OK' })
          .then(() => { this.loadActiveChallenges(); this.loadAllChallenges(); });
      },
      error: (err) => { this.error = err.error?.message || 'Failed to create challenge'; }
    });
  }

  joinChallenge(challengeId: number) {
    this.challengeService.joinChallenge(challengeId).subscribe({
      next: (r) => {
        void Swal.fire({ icon: 'success', title: 'Joined!', text: r.message || 'You joined the challenge!', confirmButtonText: 'OK' })
          .then(() => this.loadActiveChallenges());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to join challenge'; }
    });
  }

  viewLeaderboard(challengeId: number) {
    this.leaderboardChallengeId = challengeId;
    this.challengeService.getChallengeLeaderboard(challengeId).subscribe({
      next: (r) => {
        this.leaderboard = r.data || [];
        this.showLeaderboard = true;
        this.cdr.markForCheck();
      },
      error: (err) => { this.error = err.error?.message || 'Failed to load leaderboard'; }
    });
  }

  openUpdateScore(challengeId: number) {
    this.selectedChallengeId = challengeId;
    this.myScore = 0;
    this.showScoreForm = true;
    this.showLeaderboard = false;
  }

  submitScore() {
    if (!this.selectedChallengeId) return;
    this.challengeService.updateChallengeScore(this.selectedChallengeId, this.myScore).subscribe({
      next: (r) => {
        this.showScoreForm = false;
        this.selectedChallengeId = null;
        void Swal.fire({ icon: 'success', title: 'Score Updated!', text: r.message || 'Score updated!', confirmButtonText: 'OK' })
          .then(() => this.loadActiveChallenges());
      },
      error: (err) => { this.error = err.error?.message || 'Failed to update score'; }
    });
  }

  isBadgeEarned(badgeId: number): boolean {
    return this.myBadges.some(b => b.badge?.id === badgeId);
  }

  cancelScore() { this.showScoreForm = false; this.selectedChallengeId = null; }
  closeLeaderboard() { this.showLeaderboard = false; this.leaderboardChallengeId = null; }

  private emptyForm(): ChallengeRequest {
    return { name: '', description: '', activityType: 'RUNNING', targetValue: 0, unit: 'km', startDate: this.today, endDate: this.today };
  }
}

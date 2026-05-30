import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import Swal from 'sweetalert2';
import { AuthService } from '../../services/auth.service';
import { User, UpdateProfileRequest, ChangePasswordRequest } from '../../models/auth.model';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent implements OnInit {
  user: User | null = null;
  loading = true;
  error = '';
  successMsg = '';
  activeTab: 'profile' | 'password' | 'danger' = 'profile';

  readonly genders = ['MALE', 'FEMALE', 'OTHER'];

  profileForm: UpdateProfileRequest = {
    firstName: '',
    lastName: '',
    gender: 'MALE',
    dateOfBirth: '',
    height: 0,
    weight: 0,
    profilePicture: ''
  };

  passwordForm: ChangePasswordRequest = {
    currentPassword: '',
    newPassword: ''
  };
  confirmPassword = '';

  constructor(
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.loadProfile();
  }

  loadProfile() {
    this.loading = true;
    this.authService.getProfile().subscribe({
      next: (r) => {
        this.user = r.data;
        this.profileForm = {
          firstName: r.data.firstName,
          lastName: r.data.lastName,
          gender: r.data.gender,
          dateOfBirth: r.data.dateOfBirth?.toString().split('T')[0] || '',
          height: r.data.height,
          weight: r.data.weight,
          profilePicture: r.data.profilePicture || ''
        };
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error = err.error?.message || 'Failed to load profile';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  updateProfile() {
    this.error = '';
    this.successMsg = '';
    if (!this.profileForm.firstName || !this.profileForm.lastName) {
      this.error = 'First name and last name are required';
      return;
    }
    this.authService.updateProfile(this.profileForm).subscribe({
      next: (r) => {
        this.user = r.data;
        void Swal.fire({ icon: 'success', title: 'Profile Updated!', text: 'Your profile has been saved.', confirmButtonText: 'OK' });
      },
      error: (err) => { this.error = err.error?.message || 'Failed to update profile'; }
    });
  }

  changePassword() {
    this.error = '';
    if (!this.passwordForm.currentPassword || !this.passwordForm.newPassword) {
      this.error = 'All password fields are required';
      return;
    }
    if (this.passwordForm.newPassword !== this.confirmPassword) {
      this.error = 'New passwords do not match';
      return;
    }
    if (this.passwordForm.newPassword.length < 8) {
      this.error = 'New password must be at least 8 characters';
      return;
    }
    this.authService.changePassword(this.passwordForm).subscribe({
      next: () => {
        this.passwordForm = { currentPassword: '', newPassword: '' };
        this.confirmPassword = '';
        void Swal.fire({ icon: 'success', title: 'Password Changed!', text: 'Your password has been updated.', confirmButtonText: 'OK' });
      },
      error: (err) => { this.error = err.error?.message || 'Failed to change password'; }
    });
  }

  deleteAccount() {
    void Swal.fire({
      title: 'Delete your account?',
      html: 'This action is <strong>permanent</strong> and cannot be undone. All your data will be lost.',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Yes, delete my account',
      cancelButtonText: 'Cancel',
      confirmButtonColor: '#dc2626'
    }).then(result => {
      if (result.isConfirmed) {
        this.authService.deleteAccount().subscribe({
          next: () => {
            this.authService.logout();
            void Swal.fire({ icon: 'info', title: 'Account Deleted', text: 'Your account has been permanently deleted.', confirmButtonText: 'OK' })
              .then(() => this.router.navigate(['/login']));
          },
          error: (err) => { this.error = err.error?.message || 'Failed to delete account'; }
        });
      }
    });
  }
}

import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Observable } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { User } from '../../models/auth.model';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './app-shell.component.html',
  styleUrl: './app-shell.component.css'
})
export class AppShellComponent {
  readonly user$: Observable<User | null>;
  readonly navItems = [
    { label: 'Tableau de bord', route: '/dashboard',     icon: 'M3 3h7v7H3zM14 3h7v7h-7zM14 14h7v7h-7zM3 14h7v7H3z' },
    { label: 'Activités',       route: '/activities',    icon: 'M22 12h-4l-3 9L9 3l-3 9H2' },
    { label: 'Objectifs',       route: '/goals',         icon: 'M12 22a10 10 0 100-20 10 10 0 000 20zM12 18a6 6 0 100-12 6 6 0 000 12zM12 14a2 2 0 100-4 2 2 0 000 4z' },
    { label: 'Nutrition',       route: '/nutrition',     icon: 'M12 3c-1.5 0-2.5 1-4 1S5 3 4 4 3 8 5 12s4 8 7 8 5-4 7-8 1-7 0-8-2.5-1-4-1-2.5-1-3-1zM15.5 1.5C14.5 2.5 14 3.5 14 5' },
    { label: 'Programmes',      route: '/programs',      icon: 'M6.5 6.5l11 11M4 9l-2 2 3 3 2-2M20 15l2-2-3-3-2 2M9 4L7 6M15 20l2-2' },
    { label: 'Récupération',    route: '/recovery',      icon: 'M20.8 4.6a5.5 5.5 0 00-7.8 0L12 5.7l-1-1.1a5.5 5.5 0 00-7.8 7.8L12 21l8.8-8.6a5.5 5.5 0 000-7.8z' },
    { label: 'Défis',           route: '/challenges',    icon: 'M6 9H4.5a2.5 2.5 0 010-5H6m12 5h1.5a2.5 2.5 0 000-5H18M6 4h12v5a6 6 0 01-12 0V4zM8 21h8M12 17v4' },
    { label: 'Notifications',   route: '/notifications', icon: 'M18 8a6 6 0 00-12 0c0 7-3 9-3 9h18s-3-2-3-9M13.7 21a2 2 0 01-3.4 0' },
    { label: 'Rapports',        route: '/reports',       icon: 'M3 3v18h18M7 16v-5M12 16V8M17 16v-3' },
    { label: 'Profil',          route: '/profile',       icon: 'M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2M12 11a4 4 0 100-8 4 4 0 000 8z' }
  ];

  constructor(private authService: AuthService) {
    this.user$ = this.authService.user$;
  }

  logout(): void {
    this.authService.logout();
  }
}

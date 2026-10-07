import { CommonModule } from '@angular/common';
import { Component, OnInit, OnDestroy } from '@angular/core';
import { NavigationEnd, Router, RouterModule } from '@angular/router';
import { filter, Subscription } from 'rxjs';

import { ErrorModalComponent } from './components/error-modal/error-modal.component';
import { NotificationPanelComponent } from './components/notification-panel/notification-panel.component';
import { ErrorModalService } from './services/error-modal.service';
import { AuthService } from './services/auth.service';
import { NotificationService } from './services/notification.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterModule, ErrorModalComponent, NotificationPanelComponent],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit, OnDestroy {
  title = 'whodas-fe';
  showNavbar = true;
  private userSub!: Subscription;

  constructor(
    private router: Router,
    public errorModalService: ErrorModalService,
    public authService: AuthService,
    public notificationService: NotificationService
  ) {
    this.router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd)
    ).subscribe((event: NavigationEnd) => {
      this.showNavbar = !event.url.includes('/login');
      window.scrollTo(0, 0);
    });
  }

  ngOnInit(): void {
    this.userSub = this.authService.currentUser$.subscribe(user => {
      if (user && user.username) {
        this.notificationService.connect(user.username);
      } else {
        this.notificationService.disconnect();
      }
    });
  }

  ngOnDestroy(): void {
    this.userSub?.unsubscribe();
    this.notificationService.disconnect();
  }

  logout(): void {
    this.notificationService.disconnect();
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}

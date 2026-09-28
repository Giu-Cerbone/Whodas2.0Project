import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { NavigationEnd, Router, RouterModule } from '@angular/router';
import { filter } from 'rxjs';

import { ErrorModalComponent } from './components/error-modal/error-modal.component';
import { ErrorModalService } from './services/error-modal.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterModule, ErrorModalComponent],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  title = 'whodas-fe';
  showNavbar = true;

  constructor(private router: Router, public errorModalService: ErrorModalService) {
    this.router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd)
    ).subscribe((event: NavigationEnd) => {
      this.showNavbar = !event.url.includes('/login');
      window.scrollTo(0, 0);
    });
  }

  logout(): void {
    localStorage.removeItem('auth_token');
    this.router.navigate(['/dashboard']);
  }
}

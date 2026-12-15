import { Injectable } from '@angular/core';
import { CanActivate, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({
  providedIn: 'root'
})
export class AuthGuard implements CanActivate {
  constructor(private authService: AuthService, private router: Router) {}

  canActivate(): boolean {
    if (this.authService.isLoggedIn()) {
      return true;
    }
    this.router.navigate(['/login'], { replaceUrl: true });
    return false;
  }
}

@Injectable({
  providedIn: 'root'
})
export class SpecialUsersGuard implements CanActivate {
  constructor(private authService: AuthService, private router: Router) {}

  canActivate(): boolean {
    if (!this.authService.isLoggedIn()) {
      this.router.navigate(['/login'], { replaceUrl: true });
      return false;
    }
    const username = this.authService.getCurrentUser()?.username;
    if (username === 'whodas_user' || username === 'testuser') {
      return true;
    }
    this.router.navigate(['/dashboard'], { replaceUrl: true });
    return false;
  }
}

@Injectable({
  providedIn: 'root'
})
export class LoginGuard implements CanActivate {
  constructor(private authService: AuthService) {}

  canActivate(): boolean {
    this.authService.invalidateSession();
    return true;
  }
}
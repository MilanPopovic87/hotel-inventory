import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { UserService } from '../services/user.service';

export const chatGuard: CanActivateFn = (route, state) => {
  const userService = inject(UserService);
  const router = inject(Router);

  // Only allow logged-in users
  if (!userService.isLoggedIn()) {
    // redirect to login with return URL
    router.navigate(['/login'], { queryParams: { redirectTo: state.url } });
    return false;
  }

  return true;
};

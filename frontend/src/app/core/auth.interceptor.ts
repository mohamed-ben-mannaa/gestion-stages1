import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const entete = inject(AuthService).entete;
  return next(entete ? req.clone({ setHeaders: { Authorization: entete } }) : req);
};

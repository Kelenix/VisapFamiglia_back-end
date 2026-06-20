import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  // Le cookie httpOnly authToken est envoyé automatiquement par le navigateur.
  // withCredentials: true est nécessaire pour les requêtes cross-origin (proxy dev).
  return next(req.clone({ withCredentials: true }));
};

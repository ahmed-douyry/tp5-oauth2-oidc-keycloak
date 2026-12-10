import 'zone.js';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { inject } from '@angular/core';
import { AppComponent } from './app.component';
import { AuthService } from './auth.service';
import { from, switchMap } from 'rxjs';

bootstrapApplication(AppComponent, {providers: [provideHttpClient(withInterceptors([(req, next) => {
  const auth = inject(AuthService);
  return from(auth.token()).pipe(switchMap(token => next(token ? req.clone({setHeaders: {Authorization: `Bearer ${token}`}}) : req)));
}]))]}).catch(console.error);

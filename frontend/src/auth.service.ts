import { Injectable, signal } from '@angular/core';
import Keycloak from 'keycloak-js';

@Injectable({providedIn: 'root'})
export class AuthService {
  private readonly keycloak = new Keycloak({url: 'http://localhost:8080', realm: 'sdia', clientId: 'angular-app'});
  readonly ready = signal(false);
  readonly authenticated = signal(false);
  readonly username = signal('');
  readonly isAdmin = signal(false);
  async init(): Promise<void> {
    try {
      const loggedIn = await this.keycloak.init({onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false});
      this.authenticated.set(loggedIn);
      this.username.set(String(this.keycloak.tokenParsed?.['preferred_username'] ?? ''));
      this.isAdmin.set(this.keycloak.hasRealmRole('ADMIN'));
    } catch (error) { console.error('Keycloak indisponible', error); }
    finally { this.ready.set(true); }
  }
  login(): Promise<void> { return this.keycloak.login(); }
  logout(): Promise<void> { return this.keycloak.logout({redirectUri: window.location.origin}); }
  async token(): Promise<string | undefined> {
    if (!this.authenticated()) return undefined;
    await this.keycloak.updateToken(30);
    return this.keycloak.token;
  }
}

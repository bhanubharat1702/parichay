import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:8080/api/auth';

  constructor(private http: HttpClient) { }

  userLogin(email: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/login/user`, { email });
  }

  adminLogin(credentials: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/login/admin`, credentials);
  }
}

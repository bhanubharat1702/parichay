import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

/**
 * Service to handle employee-related operations.
 * Communicates with the backend API for CRUD and status updates.
 */
@Injectable({
  providedIn: 'root'
})
export class EmployeeService {
  private apiUrl = 'http://localhost:8080/api/employees';

  constructor(private http: HttpClient) { }

  /**
   * Creates a new employee record.
   * @param employee The employee data.
   * @returns Observable of the created employee.
   */
  createEmployee(employee: any): Observable<any> {
    return this.http.post(this.apiUrl, employee);
  }

  /**
   * Retrieves all employees.
   * @returns Observable of employee list.
   */
  getEmployees(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }
  
  /**
   * Retrieves a single employee by ID.
   * @param id Employee ID.
   * @returns Observable of the employee.
   */
  getEmployee(id: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/${id}`);
  }

  /**
   * Retrieves a single employee by Email.
   * @param email Employee Email.
   * @returns Observable of the employee.
   */
  getEmployeeByEmail(email: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/email/${email}`);
  }

  /**
   * Updates an existing employee record.
   * @param id Employee ID.
   * @param employee Updated employee data.
   * @returns Observable of the updated employee.
   */
  updateEmployee(id: number, employee: any): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}`, employee);
  }

  /**
   * Updates the approval status of an employee.
   * @param id Employee ID.
   * @param status New status (APPROVED/REJECTED).
   * @param rejectionReason Optional reason for rejection.
   * @returns Observable of the updated status.
   */
  updateStatus(id: number, status: string, rejectionReason?: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}/status`, { status, rejectionReason });
  }

  /**
   * Deletes an employee record.
   * @param id Employee ID.
   * @returns Observable of the deletion response.
   */
  deleteEmployee(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`);
  }

  /**
   * Validates a fictional character selection.
   * @param name Character name.
   * @param reason Reason for selection.
   * @returns Observable of the validation result.
   */
  validateCharacter(name: string, reason: string): Observable<any> {
    return this.http.post('http://localhost:8080/api/validate-character', { name: name, reason: reason });
  }

  /**
   * Corrects grammar of the provided text.
   * @param text Input text.
   * @returns Observable of the correction result.
   */
  correctGrammar(text: string): Observable<any> {
    return this.http.post('http://localhost:8080/api/correct-grammar', { text });
  }
}

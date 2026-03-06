import { Component, OnInit, HostListener } from '@angular/core';
import { Router } from '@angular/router';
import { EmployeeService } from '../../services/employee.service';
import { forkJoin } from 'rxjs';
import html2canvas from 'html2canvas';
import * as JSZip from 'jszip';
import jsPDF from 'jspdf';

/**
 * Component for the Admin Dashboard.
 * Handles employee management, approval workflow, and ID card generation.
 */
@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
  employees: any[] = [];
  activeNav: 'dashboard' | 'pending' | 'approved' | 'rejected' = 'dashboard';
  loading = false;
  errorMessage = '';

  // Stats
  totalForms = 0;
  pendingForms = 0;
  approvedForms = 0;
  rejectedForms = 0;
  recentUsers: any[] = [];
  
  // Preview
  selectedUser: any = null;
  
  // Download
  cardUser: any = null;

  // Selection
  selectedIds: Set<number> = new Set();
  
  // Search
  searchQuery = '';

  // Dropdown Logic
  activeDropdownId: number | null = null;

  // Theme
  isDarkMode = false;

  constructor(private employeeService: EmployeeService, private router: Router) {}

  toggleTheme() {
    this.isDarkMode = !this.isDarkMode;
    if (this.isDarkMode) {
      document.body.classList.add('dark-theme');
    } else {
      document.body.classList.remove('dark-theme');
    }
  }

  /**
   * Toggles the action dropdown for a specific user row.
   * @param id User ID
   * @param event Click event
   */
  toggleDropdown(id: number, event: Event) {
    event.stopPropagation();
    if (this.activeDropdownId === id) {
      this.activeDropdownId = null;
    } else {
      this.activeDropdownId = id;
    }
  }

  // Close dropdown when clicking outside
  @HostListener('document:click')
  clickout() {
    this.activeDropdownId = null;
  }

  ngOnInit() {
    if (!localStorage.getItem('adminToken')) {
      this.router.navigate(['/hr-login']);
      return;
    }
    this.fetchEmployees();
  }

  /**
   * Fetches the list of all employees from the backend.
   */
  fetchEmployees() {
    this.loading = true;
    this.errorMessage = '';
    this.employeeService.getEmployees().subscribe({
      next: (data) => {
        this.employees = data;
        this.calculateStats();
        this.loading = false;
      },
      error: (err) => {
        console.error('Error fetching employees', err);
        this.errorMessage = 'Failed to load employee data.';
        this.loading = false;
      }
    });
  }

  /**
   * Calculates dashboard statistics based on employee data.
   */
  calculateStats() {
    this.totalForms = this.employees.length;
    this.pendingForms = this.employees.filter(e => e.status === 'PENDING').length;
    this.approvedForms = this.employees.filter(e => e.status === 'APPROVED').length;
    this.rejectedForms = this.employees.filter(e => e.status === 'REJECTED').length;
    
    this.recentUsers = [...this.employees]
      .sort((a, b) => (b.id || 0) - (a.id || 0))
      .slice(0, 5);
  }

  getFilteredRecentUsers(): any[] {
    if (!this.searchQuery) {
      return this.recentUsers;
    }
    const q = this.searchQuery.toLowerCase();
    return this.recentUsers.filter(u => 
      u.fullName?.toLowerCase().includes(q) || 
      u.email?.toLowerCase().includes(q) ||
      String(u.id).includes(q)
    );
  }

  /**
   * Filters and sorts employees based on status and search query.
   * @param status The status to filter by (PENDING, APPROVED, REJECTED)
   * @returns Filtered list of employees
   */
  getFilteredUsers(status: string): any[] {
    let users = this.employees.filter(e => e.status === status);
    // Sort by ID descending (newest first)
    users.sort((a, b) => (b.id || 0) - (a.id || 0));
    
    if (this.searchQuery) {
      const q = this.searchQuery.toLowerCase();
      users = users.filter(u => 
        u.fullName?.toLowerCase().includes(q) || 
        u.email?.toLowerCase().includes(q) ||
        String(u.id).includes(q)
      );
    }
    return users;
  }

  // Selection Logic
  toggleSelection(id: number) {
    if (this.selectedIds.has(id)) {
      this.selectedIds.delete(id);
    } else {
      this.selectedIds.add(id);
    }
  }

  toggleAll(status: string, event: any) {
    const users = this.getFilteredUsers(status);
    if (event.target.checked) {
      users.forEach(u => this.selectedIds.add(u.id));
    } else {
      users.forEach(u => this.selectedIds.delete(u.id));
    }
  }

  isSelected(id: number): boolean {
    return this.selectedIds.has(id);
  }

  isAllSelected(status: string): boolean {
    const users = this.getFilteredUsers(status);
    return users.length > 0 && users.every(u => this.selectedIds.has(u.id));
  }

  /**
   * Updates the status of a single employee application.
   * @param id Employee ID
   * @param status New status (APPROVED/REJECTED)
   */
  updateStatus(id: number, status: string) {
    let rejectionReason = '';

    if (status === 'REJECTED') {
      const reason = prompt('Please enter the reason for rejection:');
      if (reason === null) {
        return; // User cancelled
      }
      rejectionReason = reason.trim();
      if (!rejectionReason) {
        alert('Rejection reason is required.');
        return;
      }
    } else {
      if (!confirm(`Are you sure you want to mark this application as ${status}?`)) {
        return;
      }
    }

    this.employeeService.updateStatus(id, status, rejectionReason).subscribe({
      next: () => {
        // Refresh list
        this.fetchEmployees();
        // If updating from preview, close or refresh preview
        if (this.selectedUser && this.selectedUser.id === id) {
             this.selectedUser = null;
        }
      },
      error: (err) => {
        console.error('Error updating status', err);
        alert('Failed to update status.');
      }
    });
  }

  /**
   * Permanently deletes a user record.
   * @param id User ID
   */
  deleteUser(id: number) {
    if (!confirm('Are you sure you want to permanently delete this record? This action cannot be undone.')) {
      return;
    }

    this.employeeService.deleteEmployee(id).subscribe({
      next: () => {
        this.fetchEmployees();
        if (this.selectedUser && this.selectedUser.id === id) {
             this.selectedUser = null;
        }
      },
      error: (err) => {
        console.error('Error deleting user', err);
        alert('Failed to delete user.');
      }
    });
  }

  openPreview(user: any) {
    this.selectedUser = user;
  }

  closePreview() {
    this.selectedUser = null;
  }

  setActive(nav: string) {
    this.activeNav = nav as any;
    this.selectedUser = null; // Close preview when switching tabs
    this.selectedIds.clear();
  }

  // Bulk Actions
  bulkUpdateStatus(status: string) {
    if (this.selectedIds.size === 0) return;
    
    if (!confirm(`Are you sure you want to update ${this.selectedIds.size} users to ${status}?`)) {
      return;
    }

    const updates: any[] = [];
    this.selectedIds.forEach(id => {
      updates.push(this.employeeService.updateStatus(id, status));
    });

    forkJoin(updates).subscribe({
      next: () => {
        this.fetchEmployees();
        this.selectedIds.clear();
      },
      error: (err) => {
        console.error('Error updating users', err);
        alert('Failed to update some users.');
      }
    });
  }

  bulkDelete() {
    if (this.selectedIds.size === 0) return;

    if (!confirm(`Are you sure you want to permanently delete ${this.selectedIds.size} users?`)) {
      return;
    }

    const deletions: any[] = [];
    this.selectedIds.forEach(id => {
      deletions.push(this.employeeService.deleteEmployee(id));
    });

    forkJoin(deletions).subscribe({
      next: () => {
        this.fetchEmployees();
        this.selectedIds.clear();
      },
      error: (err) => {
        console.error('Error deleting users', err);
        alert('Failed to delete some users.');
      }
    });
  }

  /**
   * Generates and downloads ID cards for all selected users as a ZIP file.
   */
  async bulkDownload() {
    if (this.selectedIds.size === 0) return;
    
    const zip = new JSZip();
    // Get all selected users from the main list, not just filtered view
    const users = this.employees.filter(u => this.selectedIds.has(u.id));
    
    for (const user of users) {
      this.cardUser = user;
      await new Promise(resolve => setTimeout(resolve, 150)); // Wait for render
      
      const element = document.getElementById('parichay-card');
      if (element) {
         try {
           const canvas = await html2canvas(element, { 
             useCORS: true, 
             scale: 2,
             backgroundColor: null,
             logging: true,
             allowTaint: true
           });
           const dataUrl = canvas.toDataURL('image/png');
           const base64 = dataUrl.split(',')[1];
           zip.file(`${user.fullName.replace(/\s+/g, '_')}_Parichay.png`, base64, { base64: true });
         } catch (e) {
           console.error(`Failed to generate for ${user.fullName}`, e);
         }
      }
    }
    
    this.cardUser = null;
    
    try {
      const content = await zip.generateAsync({ type: 'blob' });
      const link = document.createElement('a');
      link.href = URL.createObjectURL(content);
      link.download = 'Parichay_Cards.zip';
      link.click();
    } catch (e) {
      console.error('Error generating zip', e);
      alert('Failed to generate zip file.');
    }
  }

  /**
   * Generates and downloads a single user's ID card as JPG or PDF.
   * @param user User object
   * @param format Output format ('jpg' or 'pdf')
   */
  async downloadUser(user: any, format: 'jpg' | 'pdf') {
    this.cardUser = user;
    // Wait for view to update
    await new Promise(resolve => setTimeout(resolve, 150));
    
    const element = document.getElementById('parichay-card');
    if (element) {
      try {
        const canvas = await html2canvas(element, { 
          useCORS: true, 
          scale: 2,
          backgroundColor: null,
          logging: true,
          allowTaint: true
        });

        const fileName = `${user.fullName.replace(/\s+/g, '_')}_Parichay`;

        if (format === 'jpg') {
          const link = document.createElement('a');
          link.download = `${fileName}.jpg`;
          link.href = canvas.toDataURL('image/jpeg', 0.9);
          link.click();
        } else {
          // PDF Generation
          const imgData = canvas.toDataURL('image/jpeg', 0.9);
          // @ts-ignore
          const pdf = new jsPDF({
            orientation: 'landscape',
            unit: 'px',
            format: [canvas.width, canvas.height]
          });
          pdf.addImage(imgData, 'JPEG', 0, 0, canvas.width, canvas.height);
          pdf.save(`${fileName}.pdf`);
        }

      } catch (error) {
        console.error('Error generating file', error);
        alert('Failed to generate file.');
      } finally {
        this.cardUser = null;
      }
    }
  }

  logout() {
    localStorage.removeItem('adminToken');
    this.router.navigate(['/hr-login']);
  }

  getProfileImage(user: any): string {
    if (user.profileImage) {
      return `data:image/jpeg;base64,${user.profileImage}`;
    }
    return 'https://pixabay.com/images/download/wanderercreative-blank-profile-picture-973460_1920.png';
  }
}

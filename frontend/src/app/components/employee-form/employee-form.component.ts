import { Component, OnInit, ViewChild } from '@angular/core';
import { Router } from '@angular/router';
import { NgForm } from '@angular/forms';
import { EmployeeService } from '../../services/employee.service';

@Component({
  selector: 'app-employee-form',
  templateUrl: './employee-form.component.html',
  styleUrls: ['./employee-form.component.css']
})
export class EmployeeFormComponent implements OnInit {
  @ViewChild('empForm') empForm!: NgForm;
  
  currentStep = 1;
  
  employee: any = {
    fullName: '',
    email: '',
    personalEmail: '',
    phoneNumber: '',
    city: '',
    state: '',
    degree: '',
    specialization: '',
    college: '',
    graduationCity: '',
    familyMembersCount: 0,
    familyRelations: [],
    nativeCity: '',
    currentCity: '',
    technicalSkills: ['', ''],
    nonTechnicalSkills: ['', ''],
    biggestAchievement: '',
    fictionalCharacter: '',
    fictionalCharacterReason: '',
    linkedinUrl: '',
    profileImageBase64: ''
  };

  linkedinId: string = '';
  employeeId: number | null = null;
  isApproved: boolean = false;
  showDomainWarning: boolean = false;
  
  // Validation status
  validationStatus: string = '';
  validationMessage: string = '';
  isValidating: boolean = false;
  
  rejectionReason: string = '';

  constructor(private employeeService: EmployeeService, private router: Router) {}

  ngOnInit() {
    const email = localStorage.getItem('userEmail');
    
    if (email === null) {
      this.router.navigate(['/login']);
      return;
    }
    
    if (!email.endsWith('@intellectdesign.com')) {
      this.showDomainWarning = true;
    }
    
    this.employee.email = email;

    this.employeeService.getEmployeeByEmail(email).subscribe({
      next: (data) => {
        if (data) {
          this.employee = data;
          this.employeeId = data.id;
          
          // Parse LinkedIn ID
          if (this.employee.linkedinUrl) {
            const parts = this.employee.linkedinUrl.split('/in/');
            if (parts.length > 1) {
              this.linkedinId = parts[1];
            }
          }
          
          // Ensure arrays are initialized if null
          if (!this.employee.familyRelations) this.employee.familyRelations = [];
          if (!this.employee.technicalSkills) this.employee.technicalSkills = ['', ''];
          if (!this.employee.nonTechnicalSkills) this.employee.nonTechnicalSkills = ['', ''];
          
          // Check status
          if (this.employee.status === 'APPROVED') {
            this.isApproved = true;
          }

          // Check for rejection reason
          if (this.employee.status === 'REJECTED' && this.employee.rejectionReason) {
            this.rejectionReason = this.employee.rejectionReason;
          }
          
          if (this.employee.fictionalCharacter) {
            this.validationStatus = 'success';
            this.validationMessage = 'Valid character';
          }
        }
      },
      error: (err) => {
        // 404 or other error means new user or fetch failed
        // We assume new user and keep default empty form with email set
        console.log('New user or fetch error', err);
      }
    });
  }

  goToStep(step: number) {
    this.currentStep = step;
    window.scrollTo(0, 0);
  }

  nextStep() {
    if (!this.isCurrentStepValid()) {
      return;
    }
    if (this.currentStep < 7) {
      this.currentStep++;
      window.scrollTo(0, 0);
    }
  }

  prevStep() {
    if (this.currentStep > 1) {
      this.currentStep--;
      window.scrollTo(0, 0);
    }
  }

  isStepCompleted(step: number): boolean {
    switch (step) {
      case 1:
        return !!this.employee.fullName && !!this.employee.personalEmail && !!this.employee.phoneNumber && !!this.employee.city && !!this.employee.state && this.employee.personalEmail !== this.employee.email;
      case 2:
        return !!this.employee.degree && !!this.employee.specialization && !!this.employee.college && !!this.employee.graduationCity;
      case 3:
        const relationsValid = this.employee.familyMembersCount > 0 ? this.employee.familyRelations.every((r: string) => !!r) : true;
        const skillsValid = this.employee.technicalSkills.every((s: string) => !!s) && this.employee.nonTechnicalSkills.every((s: string) => !!s);
        return !!this.employee.familyMembersCount && relationsValid && !!this.employee.currentCity && skillsValid;
      case 4:
        const wordCount = this.employee.biggestAchievement ? this.employee.biggestAchievement.trim().split(/\s+/).length : 0;
        return !!this.employee.biggestAchievement && wordCount <= 30;
      case 5:
        return !!this.employee.fictionalCharacter && !!this.employee.fictionalCharacterReason && this.validationStatus === 'success';
      case 6:
        return !!this.linkedinId && !!this.employee.profileImageBase64;
      default:
        return false;
    }
  }

  isCurrentStepValid(): boolean {
    return this.isStepCompleted(this.currentStep);
  }

  validateNumericInput(event: any) {
    const pattern = /[0-9]/;
    const inputChar = String.fromCharCode(event.charCode);
    if (!pattern.test(inputChar)) {
      event.preventDefault();
    }
  }

  validateAlphaInput(event: any) {
    const pattern = /^[a-zA-Z\s]*$/;
    const inputChar = String.fromCharCode(event.charCode);
    if (!pattern.test(inputChar)) {
      event.preventDefault();
    }
  }

  onFamilyCountChange() {
    const count = this.employee.familyMembersCount;
    if (count < 0) return;
    
    const currentRelations = this.employee.familyRelations;
    
    // Ensure "Me" is the first element if count > 0
    if (count > 0) {
      if (currentRelations.length === 0) {
        currentRelations.push('Me');
      } else if (currentRelations[0] !== 'Me') {
        currentRelations[0] = 'Me';
      }
    }

    if (count > currentRelations.length) {
      for (let i = currentRelations.length; i < count; i++) {
        currentRelations.push('');
      }
    } else {
      currentRelations.splice(count);
    }
  }

  copyNativeCity(event: any) {
    if (event.target.checked) {
      this.employee.currentCity = this.employee.nativeCity;
    }
  }

  onFileSelected(event: any) {
    const file = event.target.files[0];
    if (file) {
      if (file.size > 10 * 1024 * 1024) { // 10MB limit
        alert('File size exceeds 10MB. Please upload a smaller image.');
        event.target.value = ''; // Clear the input
        return;
      }
      const reader = new FileReader();
      reader.onload = (e: any) => {
        this.employee.profileImageBase64 = e.target.result;
      };
      reader.readAsDataURL(file);
    }
  }

  trackByIndex(index: number, obj: any): any {
    return index;
  }

  onAchievementInput(event: any) {
    const text = event.target.value;
    // Split by whitespace
    const words = text.trim().split(/\s+/);
    
    if (words.length > 30) {
      // If we have more than 30 words, truncate to the first 30
      // We join them back with spaces
      const truncated = words.slice(0, 30).join(' ');
      
      // Update the model and the input value
      this.employee.biggestAchievement = truncated;
      event.target.value = truncated;
      
      // Prevent further input
      event.preventDefault();
    }
  }

  validateFictionalCharacter() {
    if (!this.employee.fictionalCharacter) return;
    
    this.isValidating = true;
    this.validationStatus = '';
    this.validationMessage = '';

    this.employeeService.validateCharacter(this.employee.fictionalCharacter, this.employee.fictionalCharacterReason).subscribe({
      next: (response) => {
        this.isValidating = false;
        if (response.status === 'FICTIONAL') {
          this.validationStatus = 'success';
          this.validationMessage = 'Validate character';
        } else {
          this.validationStatus = 'error';
          this.validationMessage = 'Not a valid fictional character';
        }
      },
      error: (err) => {
        this.isValidating = false;
        console.error('Validation failed', err);
        this.validationStatus = 'error';
        this.validationMessage = 'Validation service unavailable.';
      }
    });
  }

  correctGrammar(field: string) {
    const text = this.employee[field];
    if (!text || text.trim().length < 5) return; // Only correct if significant text exists

    this.employeeService.correctGrammar(text).subscribe({
      next: (response) => {
        if (response && response.correctedText) {
          this.employee[field] = response.correctedText;
        }
      },
      error: (err) => {
        console.error('Grammar correction failed', err);
      }
    });
  }

  toTitleCase(value: string): string {
    if (!value) return '';
    return value.replace(/\w\S*/g, (txt) => {
      return txt.charAt(0).toUpperCase() + txt.substr(1).toLowerCase();
    });
  }

  capitalizeField(field: string) {
    if (this.employee[field]) {
      this.employee[field] = this.toTitleCase(this.employee[field]);
    }
  }

  capitalizeArrayItem(arrayName: string, index: number) {
    if (this.employee[arrayName] && this.employee[arrayName][index]) {
      this.employee[arrayName][index] = this.toTitleCase(this.employee[arrayName][index]);
    }
  }

  submitForm() {
    // Construct full LinkedIn URL
    this.employee.linkedinUrl = `https://www.linkedin.com/in/${this.linkedinId}`;
    
    if (this.employeeId) {
      this.employeeService.updateEmployee(this.employeeId, this.employee).subscribe({
        next: () => {
          alert('Form updated successfully!');
        },
        error: (err) => {
          console.error('Update failed', err);
          alert('Failed to update form. Please try again.');
        }
      });
    } else {
      this.employeeService.createEmployee(this.employee).subscribe({
        next: () => {
          this.router.navigate(['/thank-you']);
        },
        error: (err) => {
          console.error('Submission failed', err);
          alert('Failed to submit form. Please try again.');
        }
      });
    }
  }
}

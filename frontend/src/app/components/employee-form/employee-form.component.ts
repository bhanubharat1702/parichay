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
  
  // States list
  states: string[] = [
    'Andhra Pradesh', 'Arunachal Pradesh', 'Assam', 'Bihar', 'Chhattisgarh', 'Goa', 'Gujarat', 
    'Haryana', 'Himachal Pradesh', 'Jharkhand', 'Karnataka', 'Kerala', 'Madhya Pradesh', 
    'Maharashtra', 'Manipur', 'Meghalaya', 'Mizoram', 'Nagaland', 'Odisha', 'Punjab', 
    'Rajasthan', 'Sikkim', 'Tamil Nadu', 'Telangana', 'Tripura', 'Uttar Pradesh', 
    'Uttarakhand', 'West Bengal', 'Andaman and Nicobar Islands', 'Chandigarh', 
    'Dadra and Nagar Haveli and Daman and Diu', 'Delhi', 'Jammu and Kashmir', 'Ladakh', 
    'Lakshadweep', 'Puducherry'
  ];
  
  // Duplicate skill error
  duplicateSkillError: string = '';
  // Duplicate relation error
  duplicateRelationError: string = '';
  
  // Cities list
  cities: string[] = [];
  
  // State to City mapping
  citiesMap: { [key: string]: string[] } = {
    'Andhra Pradesh': ['Visakhapatnam', 'Vijayawada', 'Guntur', 'Nellore', 'Kurnool', 'Rajahmundry', 'Tirupati', 'Kakinada', 'Kadapa', 'Anantapur'],
    'Arunachal Pradesh': ['Itanagar', 'Naharlagun', 'Pasighat', 'Namsai', 'Tawang'],
    'Assam': ['Guwahati', 'Silchar', 'Dibrugarh', 'Jorhat', 'Nagaon', 'Tinsukia', 'Tezpur'],
    'Bihar': ['Patna', 'Gaya', 'Bhagalpur', 'Muzaffarpur', 'Purnia', 'Darbhanga', 'Bihar Sharif', 'Arrah', 'Begusarai', 'Katihar'],
    'Chhattisgarh': ['Raipur', 'Bhilai', 'Bilaspur', 'Korba', 'Rajnandgaon', 'Raigarh', 'Jagdalpur', 'Ambikapur'],
    'Goa': ['Panaji', 'Margao', 'Vasco da Gama', 'Mapusa', 'Ponda'],
    'Gujarat': ['Ahmedabad', 'Surat', 'Vadodara', 'Rajkot', 'Bhavnagar', 'Jamnagar', 'Junagadh', 'Gandhinagar', 'Gandhidham', 'Anand'],
    'Haryana': ['Faridabad', 'Gurugram', 'Panipat', 'Ambala', 'Yamunanagar', 'Rohtak', 'Hisar', 'Karnal', 'Sonipat', 'Panchkula'],
    'Himachal Pradesh': ['Shimla', 'Dharamshala', 'Solan', 'Mandi', 'Baddi', 'Nahan', 'Paonta Sahib', 'Sundarnagar'],
    'Jharkhand': ['Jamshedpur', 'Dhanbad', 'Ranchi', 'Bokaro Steel City', 'Deoghar', 'Phusro', 'Hazaribagh', 'Giridih', 'Ramgarh', 'Medininagar'],
    'Karnataka': ['Bangalore', 'Mysore', 'Hubli', 'Mangalore', 'Belgaum', 'Gulbarga', 'Davangere', 'Bellary', 'Bijapur', 'Shimoga'],
    'Kerala': ['Thiruvananthapuram', 'Kochi', 'Kozhikode', 'Kollam', 'Thrissur', 'Kannur', 'Alappuzha', 'Kottayam', 'Palakkad', 'Manjeri'],
    'Madhya Pradesh': ['Indore', 'Bhopal', 'Jabalpur', 'Gwalior', 'Ujjain', 'Sagar', 'Dewas', 'Satna', 'Ratlam', 'Rewa'],
    'Maharashtra': ['Mumbai', 'Pune', 'Nagpur', 'Thane', 'Nashik', 'Kalyan-Dombivli', 'Vasai-Virar', 'Aurangabad', 'Navi Mumbai', 'Solapur'],
    'Manipur': ['Imphal', 'Thoubal', 'Kakching', 'Ukhrul', 'Jiribam'],
    'Meghalaya': ['Shillong', 'Tura', 'Jowai', 'Nongpoh', 'Williamnagar'],
    'Mizoram': ['Aizawl', 'Lunglei', 'Saiha', 'Champhai', 'Kolasib'],
    'Nagaland': ['Dimapur', 'Kohima', 'Mokokchung', 'Tuensang', 'Wokha'],
    'Odisha': ['Bhubaneswar', 'Cuttack', 'Rourkela', 'Berhampur', 'Sambalpur', 'Puri', 'Balasore', 'Bhadrak', 'Baripada', 'Jharsuguda'],
    'Punjab': ['Ludhiana', 'Amritsar', 'Jalandhar', 'Patiala', 'Bathinda', 'Mohali', 'Hoshiarpur', 'Pathankot', 'Moga', 'Abohar'],
    'Rajasthan': ['Jaipur', 'Jodhpur', 'Kota', 'Bikaner', 'Ajmer', 'Udaipur', 'Bhilwara', 'Alwar', 'Bharatpur', 'Sikar'],
    'Sikkim': ['Gangtok', 'Namchi', 'Gyalshing', 'Mangan', 'Singtam'],
    'Tamil Nadu': ['Chennai', 'Coimbatore', 'Madurai', 'Tiruchirappalli', 'Salem', 'Tirunelveli', 'Tiruppur', 'Vellore', 'Erode', 'Thoothukudi'],
    'Telangana': ['Hyderabad', 'Warangal', 'Nizamabad', 'Khammam', 'Karimnagar', 'Ramagundam', 'Mahbubnagar', 'Nalgonda', 'Adilabad', 'Suryapet'],
    'Tripura': ['Agartala', 'Dharmanagar', 'Kailasahar', 'Udaipur', 'Belonia'],
    'Uttar Pradesh': ['Lucknow', 'Kanpur', 'Ghaziabad', 'Agra', 'Meerut', 'Varanasi', 'Prayagraj', 'Bareilly', 'Aligarh', 'Moradabad'],
    'Uttarakhand': ['Dehradun', 'Haridwar', 'Roorkee', 'Haldwani', 'Rudrapur', 'Kashipur', 'Rishikesh'],
    'West Bengal': ['Kolkata', 'Asansol', 'Siliguri', 'Durgapur', 'Bardhaman', 'Malda', 'Baharampur', 'Habra', 'Kharagpur', 'Shantipur'],
    'Andaman and Nicobar Islands': ['Port Blair'],
    'Chandigarh': ['Chandigarh'],
    'Dadra and Nagar Haveli and Daman and Diu': ['Daman', 'Diu', 'Silvassa'],
    'Delhi': ['New Delhi', 'Delhi'],
    'Jammu and Kashmir': ['Srinagar', 'Jammu', 'Anantnag'],
    'Ladakh': ['Leh', 'Kargil'],
    'Lakshadweep': ['Kavaratti'],
    'Puducherry': ['Puducherry', 'Karaikal', 'Mahe', 'Yanam']
  };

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

          // Initialize cities if state is present
          if (this.employee.state) {
            this.cities = this.citiesMap[this.employee.state] || [];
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
        
        // Check for duplicate relations (case insensitive)
        const relations = this.employee.familyRelations.map((r: string) => r.trim().toLowerCase()).filter((r: string) => r);
        const uniqueRelations = new Set(relations);
        if (relations.length !== uniqueRelations.size) {
          this.duplicateRelationError = 'Duplicate family members found.';
          return false;
        } else {
          this.duplicateRelationError = '';
        }

        const skillsValid = this.employee.technicalSkills.every((s: string) => !!s) && this.employee.nonTechnicalSkills.every((s: string) => !!s);
        
        // Check for duplicate skills
        const techSkills = this.employee.technicalSkills.map((s: string) => s.trim().toLowerCase()).filter((s: string) => s);
        const nonTechSkills = this.employee.nonTechnicalSkills.map((s: string) => s.trim().toLowerCase()).filter((s: string) => s);
        const allSkills = [...techSkills, ...nonTechSkills];
        const uniqueSkills = new Set(allSkills);
        
        if (allSkills.length !== uniqueSkills.size) {
          this.duplicateSkillError = 'Duplicate skills found. Each skill must be unique.';
          return false;
        } else {
          this.duplicateSkillError = '';
        }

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

  onStateChange() {
    if (this.employee.state) {
      this.cities = this.citiesMap[this.employee.state] || [];
      // Clear city if it doesn't belong to the new state
      if (this.employee.city && !this.cities.includes(this.employee.city)) {
        this.employee.city = '';
      }
    } else {
      this.cities = [];
      this.employee.city = '';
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
          this.router.navigate(['/thank-you']);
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

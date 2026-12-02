import { CommonModule } from '@angular/common';
import { CeilValuePipe } from '../../pipes/ceil-value.pipe';
import { Component, OnInit } from '@angular/core';
import { RouterModule } from '@angular/router';

import { AssessmentService, AssessmentResult } from '../../services/assessment.service';
import { WhodasReportService, WhodasReport } from '../../services/whodas-report.service';
import { PatientService, Patient } from '../../services/patient.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CeilValuePipe, CommonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  totalPatients = 0;
  totalAssessments = 0;
  totalReports = 0;
  recentPatients: Patient[] = [];
  recentAssessments: AssessmentResult[] = [];
  recentReports: WhodasReport[] = [];

  constructor(
    private patientService: PatientService,
    private assessmentService: AssessmentService,
    private reportService: WhodasReportService,
    public authService: AuthService
  ) {}

  ngOnInit(): void {
    this.patientService.getAll().subscribe(patients => {
      this.totalPatients = patients.length;
      this.recentPatients = patients.slice(-5);
    });
    this.assessmentService.getAll().subscribe(assessments => {
      this.totalAssessments = assessments.length;
    });
    this.reportService.getAll().subscribe(reports => {
      this.totalReports = reports.length;
      this.recentReports = reports.slice(-5);
    });
  }

  getPatientLabel(): string {
    return this.authService.getCurrentUser()?.userType === 'UTENTE_PROXY' ? 'Richiedente' : 'Paziente';
  }

  getPatientLabelPlural(): string {
    return this.authService.getCurrentUser()?.userType === 'UTENTE_PROXY' ? 'Richiedenti' : 'Pazienti';
  }
}

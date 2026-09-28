import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', loadComponent: () => import('../components/dashboard/dashboard.component').then(c => c.DashboardComponent) },
  { path: 'patients', loadComponent: () => import('../components/patient-list/patient-list.component').then(c => c.PatientListComponent) },
  { path: 'patients/new', loadComponent: () => import('../components/patient-form/patient-form.component').then(c => c.PatientFormComponent) },
  { path: 'patients/edit/:id', loadComponent: () => import('../components/patient-form/patient-form.component').then(c => c.PatientFormComponent) },
  { path: 'questionnaire', loadComponent: () => import('../components/questionnaire-assessment/questionnaire-assessment.component').then(c => c.QuestionnaireAssessmentComponent) },
  { path: 'questionnaire/:patientId', loadComponent: () => import('../components/questionnaire-assessment/questionnaire-assessment.component').then(c => c.QuestionnaireAssessmentComponent) },
  { path: 'assessment/run/:patientId', loadComponent: () => import('../components/questionnaire-runner/questionnaire-runner.component').then(c => c.QuestionnaireRunnerComponent) },
  { path: '**', redirectTo: 'dashboard' }
];

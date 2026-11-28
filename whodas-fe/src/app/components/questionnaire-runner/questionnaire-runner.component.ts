import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, NavigationEnd, Router, RouterModule } from '@angular/router';
import { Subscription } from 'rxjs';
import { filter } from 'rxjs/operators';

import { ErrorModalService } from '../../services/error-modal.service';
import { Patient, PatientService } from '../../services/patient.service';
import { AssessmentService, Assessment } from '../../services/assessment.service';
import { QuestionnaireRunnerService, QuestionnaireItem, QuestionnaireDomain, QuestionnaireState, DomainScore, QuestionnaireVersion } from '../../services/questionnaire-runner.service';

@Component({
  selector: 'app-questionnaire-runner',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './questionnaire-runner.component.html',
  styleUrls: ['./questionnaire-runner.component.css']
})
export class QuestionnaireRunnerComponent implements OnInit, OnDestroy {
  patient: Patient | null = null;
  patientId: number | null = null;
  compileTypeId: number | null = null;
  currentVersion: QuestionnaireVersion | null = null;
  private navigationState: any = null;
  
  domains: QuestionnaireDomain[] = [];
  currentItem: QuestionnaireItem | null = null;
  currentItemIndex = 0;
  progress = { current: 0, total: 36, percent: 0 };
  
  responses = new Map<string, number>();
  worksOrStudies = false;
  showWorksOrStudiesQuestion = false;
  
  isSubmitting = false;
  isComplete = false;
  showResults = false;
  assessmentResult: any = null;
  domainScores: DomainScore[] = [];
  questionnaireInitialized = false;
  
  // Metadata collection modal
  showMetadataModal = false;
  metadataStep = 1; // 1 = proxy info, 2 = interviewer info, 3 = branching question
  proxyRespondent = {
    firstName: '',
    lastName: '',
    fiscalCode: '',
    relationship: '',
    legalDecree: ''
  };
  interviewerInfo = {
    firstName: '',
    lastName: '',
    qualification: '',
    familyMembersPresent: ''
  };
  metadataSubmitted = false;
  isSavingMetadata = false;
  private metadataCompleted = false;
  private pendingCompileTypeId: number | null = null;
  private pendingPatientId: number | null = null;
  
  private subscriptions = new Subscription();
  private scaleLabels = [
    { value: 1, label: 'Nessuna', short: 'Nessuna', class: 'btn-outline-success' },
    { value: 2, label: 'Poca', short: 'Poca', class: 'btn-outline-info' },
    { value: 3, label: 'Moderata', short: 'Moderata', class: 'btn-outline-warning' },
    { value: 4, label: 'Molta', short: 'Molta', class: 'btn-outline-orange' },
    { value: 5, label: 'Moltissima o non ho potuto farlo', short: 'Moltissima/Impossibile', class: 'btn-outline-danger' }
  ];

  constructor(
    private route:ActivatedRoute,
    private router: Router,
    private patientService: PatientService,
    private assessmentService: AssessmentService,
    public questionnaireService: QuestionnaireRunnerService,
    private errorModalService: ErrorModalService
  ) {}

ngOnInit(): void {
    this.loadVersionFromCompileType();
    this.domains = this.questionnaireService.getDomains();
    this.scaleLabels = this.questionnaireService.getScaleLabels();
    
    this.pendingCompileTypeId = null;
    this.pendingPatientId = null;
    let patientLoaded = false;
    this.metadataCompleted = false;
    
    const initializeQuestionnaireAfterMetadata = () => {
      console.log('[DEBUG] initializeQuestionnaireAfterMetadata called:', {
        pendingCompileTypeId: this.pendingCompileTypeId,
        patientLoaded,
        pendingPatientId: this.pendingPatientId,
        metadataCompleted: this.metadataCompleted
      });
      if (this.pendingCompileTypeId !== null && patientLoaded && this.pendingPatientId !== null && this.metadataCompleted) {
        this.compileTypeId = this.pendingCompileTypeId;
        const versionId = this.getVersionIdFromCompileType(this.pendingCompileTypeId);
        console.log('[QuestionnaireRunner] Received compileTypeId:', this.pendingCompileTypeId, '-> versionId:', versionId);
        
        this.questionnaireService.initializeQuestionnaire(this.pendingPatientId, versionId);
        this.setVersionFromCompileType(this.pendingCompileTypeId);
        
        console.log('[QuestionnaireRunner] Current version:', this.questionnaireService.getCurrentVersion()?.name);
        console.log('[QuestionnaireRunner] Domains count:', this.questionnaireService.getDomains().length);
        console.log('[QuestionnaireRunner] Items count:', this.questionnaireService.getAllItems().length);
        
        this.questionnaireInitialized = true;
        this.subscribeToQuestionnaireState();
        
        this.pendingCompileTypeId = null;
        this.pendingPatientId = null;
        this.metadataCompleted = false;
      }
    };
    
    const showMetadataModalIfNeeded = () => {
      console.log('[DEBUG] showMetadataModalIfNeeded called:', {
        pendingCompileTypeId: this.pendingCompileTypeId,
        patientLoaded,
        pendingPatientId: this.pendingPatientId,
        metadataCompleted: this.metadataCompleted,
      });
      if (this.pendingCompileTypeId !== null && patientLoaded && this.pendingPatientId !== null && !this.metadataCompleted) {
        const versionId = this.getVersionIdFromCompileType(this.pendingCompileTypeId);
        this.setVersionFromCompileType(this.pendingCompileTypeId); // Set version to check mode
        
        const currentVersion = this.questionnaireService.getCurrentVersion();
        const mode = currentVersion?.mode || 'interviewer';
        const hasConditionalItems = currentVersion?.domains?.some(d => d.items.some(i => i.conditional)) || false;
        console.log('[DEBUG] showMetadataModalIfNeeded - currentVersion:', currentVersion, 'mode:', mode, 'hasConditionalItems:', hasConditionalItems);
        if (mode === 'proxy' || mode === 'interviewer') {
          console.log('[DEBUG] Showing metadata modal for mode:', mode);
          this.resetMetadataForms();
          this.metadataStep = mode === 'proxy' ? 1 : 2;
          this.showMetadataModal = true;
        } else if (hasConditionalItems) {
          // Self mode with conditional items - show branching question directly
          this.resetMetadataForms();
          this.metadataStep = 3;
          this.showMetadataModal = true;
        } else {
          // Self mode - no metadata needed, initialize directly
          this.metadataCompleted = true;
          initializeQuestionnaireAfterMetadata();
        }
      }
    };
    
    // 1. Read compileTypeId from sessionStorage (set by assessment component before navigation)
    const storedCompileTypeId = sessionStorage.getItem('pendingCompileTypeId');
    if (storedCompileTypeId) {
      this.pendingCompileTypeId = +storedCompileTypeId;
      sessionStorage.removeItem('pendingCompileTypeId'); // Clear after reading
      console.log('[QuestionnaireRunner] Captured compileTypeId from sessionStorage:', this.pendingCompileTypeId);
    }
    
    // 2. Subscribe to route params - when patientId arrives, trigger processing
    this.subscriptions.add(
      this.route.paramMap.subscribe(params => {
        const id = params.get('patientId');
        if (id) {
          this.patientId = +id;
          this.pendingPatientId = this.patientId;
          this.loadPatient(this.patientId);
          patientLoaded = true;
          showMetadataModalIfNeeded();
        }
      })
    );
  }

  private loadVersionFromCompileType(): void {
    // Load available versions
    const versions = this.questionnaireService.getVersions();
    // Default to 36-item interviewer if no version set
    if (!this.questionnaireService.getCurrentVersion()) {
      this.questionnaireService.setVersion('36-interviewer');
    }
  }

  private setVersionFromCompileType(compileTypeId: number): void {
    // Map compileTypeId from backend to our version IDs
    // This mapping should match what the backend returns for TypeCompileQuest
    const versionMap: Record<number, string> = {
      1: '36-interviewer',       // 36 item intervistatore (old)
      2: '36-self',              // 36 item autosomministrata
      3: '36-proxy',             // 36 item proxy
      4: '12-interviewer',       // 12 item intervistatore
      5: '12-self',              // 12 item autosomministrata
      6: '12-proxy',             // 12 item proxy
      7: '12+24-interviewer',    // 12+24 item intervistatore
    };
    
    const versionId = versionMap[compileTypeId] || '36-interviewer';
    this.questionnaireService.setVersion(versionId);
    this.currentVersion = this.questionnaireService.getCurrentVersion();
    this.domains = this.questionnaireService.getDomains();
  }

  private getVersionIdFromCompileType(compileTypeId: number): string {
    const versionMap: Record<number, string> = {
      1: '36-interviewer',
      2: '36-self',
      3: '36-proxy',
      4: '12-interviewer',
      5: '12-self',
      6: '12-proxy',
      7: '12+24-interviewer',
    };
    return versionMap[compileTypeId] || '36-interviewer';
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }

  private loadPatient(id: number): void {
    this.patientService.findById(id).subscribe({
      next: patient => this.patient = patient,
      error: () => this.errorModalService.showError('Paziente non trovato')
    });
  }

  private subscribeToQuestionnaireState(): void {
    console.log('[DEBUG] subscribeToQuestionnaireState called');
    this.subscriptions.add(
      this.questionnaireService.getState().subscribe(state => {
        console.log('[DEBUG] questionnaireService state changed:', state);
        if (state) {
          this.currentItemIndex = state.currentItemIndex;
          this.currentItem = this.questionnaireService.getCurrentItem();
          this.responses = new Map(state.responses);
          this.worksOrStudies = state.responses.has('worksOrStudies');
          
          // Determine if we should show the works/studies branching question
          // For 12-item version: before the first conditional item (D5.5/S12 at order 12 -> index 11)
          // For 36-item version: after D5.4 (index 24)
          const is12ItemVersion = this.questionnaireService.getCurrentVersion()?.itemCount === 12;
          const branchingIndex = is12ItemVersion ? 11 : 24; // S11 for 12-item, D5.4 for 36-item
          this.showWorksOrStudiesQuestion = this.currentItemIndex === branchingIndex && !this.worksOrStudies;
          
          this.progress = this.questionnaireService.getProgress();
          this.isComplete = this.questionnaireService.isComplete();
        }
      })
    );
  }

  onScoreSelect(score: number): void {
    if (this.currentItem) {
      this.questionnaireService.setResponse(this.currentItem.code, score);
    }
  }

  getResponse(itemCode: string): number | undefined {
    return this.responses.get(itemCode);
  }

  next(): void {
    // Check if we're at the works/studies branching question
    if (this.showWorksOrStudiesQuestion) {
      this.questionnaireService.setWorksOrStudies(this.worksOrStudies);
      this.showWorksOrStudiesQuestion = false;
    }
    
    if (!this.questionnaireService.nextItem()) {
      this.onComplete();
    }
  }

  previous(): void {
    this.questionnaireService.previousItem();
    // Re-show works/studies question if going back
    const is12ItemVersion = this.questionnaireService.getCurrentVersion()?.itemCount === 12;
    const branchingIndex = is12ItemVersion ? 11 : 24;
    if (this.currentItemIndex === branchingIndex) {
      this.showWorksOrStudiesQuestion = true;
    }
  }

  goToItem(index: number): void {
    this.questionnaireService.goToItem(index);
  }

  goToDomain(domain: QuestionnaireDomain): void {
    const firstItem = domain.items.find(item => !item.conditional || this.worksOrStudies);
    if (firstItem) {
      this.goToItem(firstItem.order - 1);
    }
  }

  isCurrentDomain(domain: QuestionnaireDomain): boolean {
    if (!this.currentItem) return false;
    return this.currentItem.domain === domain.code;
  }

  isDomainComplete(domain: QuestionnaireDomain): boolean {
    const applicableItems = domain.items.filter(item => !item.conditional || this.worksOrStudies);
    return applicableItems.every(item => this.responses.has(item.code));
  }

  onWorksOrStudiesChange(value: boolean): void {
    console.log('[DEBUG] onWorksOrStudiesChange called:', value);
    this.worksOrStudies = value;
  }

  onComplete(): void {
    if (!this.questionnaireService.isComplete()) {
      this.errorModalService.showError('Completare tutte le domande prima di procedere');
      return;
    }
    this.saveAssessment(this.questionnaireService.getCurrentVersion()?.mode || 'interviewer');
  }

  resetMetadataForms(): void {
    this.proxyRespondent = { firstName: '', lastName: '', fiscalCode: '', relationship: '', legalDecree: '' };
    this.interviewerInfo = { firstName: '', lastName: '', qualification: '', familyMembersPresent: '' };
    this.metadataSubmitted = false;
    this.worksOrStudies = false;
    this.showWorksOrStudiesQuestion = false;
  }

  getMetadataModalTitle(): string {
    const mode = this.questionnaireService.getCurrentVersion()?.mode || 'interviewer';
    if (mode === 'proxy') return 'Dati del Compilatore (Proxy)';
    if (mode === 'interviewer') return 'Dati dell\'Intervistatore';
    return 'Informazioni Aggiuntive';
  }

  getMetadataModalMessage(): string {
    const mode = this.questionnaireService.getCurrentVersion()?.mode || 'interviewer';
    if (mode === 'proxy') {
      return 'Il questionario viene compilato da un familiare/caregiver per conto del richiedente. Inserire i dati del compilatore.';
    }
    if (mode === 'interviewer') {
      return 'Il questionario viene somministrato da un intervistatore. Inserire i dati di chi ha condotto l\'intervista.';
    }
    return '';
  }

  isProxyMode(): boolean {
    return (this.questionnaireService.getCurrentVersion()?.mode || 'interviewer') === 'proxy';
  }

  isInterviewerMode(): boolean {
    return (this.questionnaireService.getCurrentVersion()?.mode || 'interviewer') === 'interviewer';
  }

  getRelationshipOptions(): string[] {
    return ['Coniuge/Partner', 'Figlio/Figlia', 'Genitore', 'Fratello/Sorella', 'Tutore', 'Amministratore di Sostegno', 'Altro parente', 'Caregiver convivente', 'Assistente professionale', 'Altro'];
  }

  getQualificationOptions(): string[] {
    return ['Medico (Commissione INPS)', 'Operatore Patronato', 'Medico di Medicina Generale', 'Medico Specialista', 'Psicologo', 'Assistente Sociale', 'Operatore Sanitario', 'Altro'];
  }

  onMetadataBack(): void {
    this.metadataSubmitted = false;
  }

  cancelMetadataModal(): void {
    this.showMetadataModal = false;
    this.metadataSubmitted = false;
    // If user cancels metadata, go back to patient selection
    this.router.navigate(['/questionnaire']);
  }

  onMetadataNext(): void {
    const mode = this.questionnaireService.getCurrentVersion()?.mode || 'interviewer';
    const hasConditionalItems = this.questionnaireService.getCurrentVersion()?.domains?.some(d => d.items.some(i => i.conditional)) || false;
    console.log('[DEBUG] onMetadataNext called:', { metadataStep: this.metadataStep, mode, hasConditionalItems, worksOrStudies: this.worksOrStudies });
    
    if (this.metadataStep === 1) {
      // Proxy info step
      if (!this.proxyRespondent.firstName || !this.proxyRespondent.lastName || !this.proxyRespondent.fiscalCode || !this.proxyRespondent.relationship) {
        this.errorModalService.showError('Compilare tutti i campi obbligatori del compilatore proxy');
        return;
      }
      // Go to branching question if version has conditional items
      if (hasConditionalItems) {
        console.log('[DEBUG] Step 1 -> Step 3 (branching)');
        this.metadataStep = 3;
        return;
      }
    } else if (this.metadataStep === 2) {
      // Interviewer info step
      if (!this.interviewerInfo.firstName || !this.interviewerInfo.lastName || !this.interviewerInfo.qualification) {
        this.errorModalService.showError('Compilare tutti i campi obbligatori dell\'intervistatore');
        return;
      }
      // Go to branching question if version has conditional items
      if (hasConditionalItems) {
        console.log('[DEBUG] Step 2 -> Step 3 (branching)');
        this.metadataStep = 3;
        return;
      }
    } else if (this.metadataStep === 3) {
      // Branching question step - worksOrStudies is already set via onWorksOrStudiesChange
      console.log('[DEBUG] Step 3 (branching) -> initializing questionnaire');
      // Proceed to initialize questionnaire
    }
    
    // All steps completed - initialize questionnaire
    this.metadataSubmitted = true;
    this.showMetadataModal = false;
    this.metadataCompleted = true;
    
    if (this.pendingCompileTypeId !== null && this.pendingPatientId !== null) {
      this.compileTypeId = this.pendingCompileTypeId;
      const versionId = this.getVersionIdFromCompileType(this.pendingCompileTypeId);
      console.log('[QuestionnaireRunner] After metadata - compileTypeId:', this.pendingCompileTypeId, '-> versionId:', versionId, 'worksOrStudies:', this.worksOrStudies);
      
      // Initialize questionnaire with worksOrStudies pre-set
      this.questionnaireService.initializeQuestionnaire(this.pendingPatientId, versionId);
      // Pre-set worksOrStudies in the service state
      this.questionnaireService.setWorksOrStudies(this.worksOrStudies);
      this.setVersionFromCompileType(this.pendingCompileTypeId);
      
      console.log('[QuestionnaireRunner] Current version:', this.questionnaireService.getCurrentVersion()?.name);
      console.log('[QuestionnaireRunner] Domains count:', this.questionnaireService.getDomains().length);
      console.log('[QuestionnaireRunner] Items count:', this.questionnaireService.getAllItems().length);
      
      this.questionnaireInitialized = true;
      this.subscribeToQuestionnaireState();
      
      this.pendingCompileTypeId = null;
      this.pendingPatientId = null;
      this.metadataCompleted = false;
    }
  }

  saveAssessment(mode: string): void {
    this.isSavingMetadata = true;
    
    const assessment: Partial<Assessment> = {
      patientId: this.patientId!.toString(),
      version: this.assessmentResult.version,
      status: 'completed',
      mode,
      responses: this.assessmentResult.responses,
      compileTypeId: this.compileTypeId ?? undefined
    };

    // Add metadata based on mode
    if (mode === 'proxy') {
      assessment.proxyRespondent = { ...this.proxyRespondent };
    } else if (mode === 'interviewer') {
      assessment.interviewerInfo = { ...this.interviewerInfo };
      // Also keep legacy interviewer field for backward compatibility
      assessment.interviewer = `${this.interviewerInfo.firstName} ${this.interviewerInfo.lastName} (${this.interviewerInfo.qualification})`;
    }

    this.assessmentService.create(assessment as Assessment).subscribe({
      next: (saved) => {
        this.isSavingMetadata = false;
        this.showMetadataModal = false;
        this.showResults = true;
        this.errorModalService.showError('Valutazione salvata con successo', 'SUCCESS', 200);
      },
      error: (err) => {
        this.isSavingMetadata = false;
        this.showMetadataModal = false;
        this.showResults = true; // Show results anyway
        this.errorModalService.showError('Valutazione completata ma errore nel salvataggio: ' + err.message);
      }
    });
  }

  onSaveDraft(): void {
    const currentVersion = this.questionnaireService.getCurrentVersion();
    const draft: Partial<Assessment> = {
      patientId: this.patientId!.toString(),
      version: currentVersion?.id || 'WHODAS-2.0-36',
      status: 'draft',
      mode: currentVersion?.mode || 'interviewer',
      responses: Array.from(this.responses.entries())
        .filter(([k]) => k !== 'worksOrStudies')
        .map(([itemCode, score]) => ({ itemCode, score })),
      compileTypeId: this.compileTypeId ?? undefined
    };

    this.assessmentService.create(draft as Assessment).subscribe({
      next: () => this.errorModalService.showError('Bozza salvata', 'SUCCESS', 200),
      error: (err) => this.errorModalService.showError('Errore salvataggio bozza: ' + err.message)
    });
  }

  onNewAssessment(): void {
    this.questionnaireService.reset();
    this.responses.clear();
    this.worksOrStudies = false;
    this.showWorksOrStudiesQuestion = true;
    this.isComplete = false;
    this.showResults = false;
    this.assessmentResult = null;
    this.domainScores = [];
    this.questionnaireService.initializeQuestionnaire(this.patientId!);
    // Re-apply version
    if (this.compileTypeId) {
      this.setVersionFromCompileType(this.compileTypeId);
    }
  }

  onBackToPatients(): void {
    this.router.navigate(['/questionnaire']);
  }

  getAnsweredCount(): number {
    return this.responses.size;
  }

  getDomainProgress(domain: QuestionnaireDomain): { answered: number; total: number } {
    const applicableItems = domain.items.filter(item => !item.conditional || this.worksOrStudies);
    const answered = applicableItems.filter(item => this.responses.has(item.code)).length;
    return { answered, total: applicableItems.length };
  }

  getAllItems(): QuestionnaireItem[] {
    return this.questionnaireService.getAllItems();
  }

  isItemAnswered(itemCode: string): boolean {
    return this.responses.has(itemCode);
  }

  isItemCurrent(itemCode: string): boolean {
    return this.currentItem?.code === itemCode;
  }

  getScaleLabels() {
    return this.scaleLabels;
  }

  getDomainItemRange(domain: QuestionnaireDomain): string {
    const applicableItems = domain.items.filter(item => !item.conditional || this.worksOrStudies);
    if (applicableItems.length === 0) return '';
    const first = applicableItems[0].order;
    const last = applicableItems[applicableItems.length - 1].order;
    return `${first}-${last}`;
  }

  getDisabilityLevel(percent: number): string {
    if (percent < 5) return 'Nessuna disabilità';
    if (percent < 25) return 'Disabilità lieve';
    if (percent < 50) return 'Disabilità moderata';
    if (percent < 75) return 'Disabilità grave';
    return 'Disabilità estrema';
  }

  getQuestionnaireTitle(): string {
    const version = this.questionnaireService.getCurrentVersion();
    if (version) {
      // version.name es: "WHODAS 2.0 - 36 item (Intervistatore)"
      // Estrae solo la parte dopo "WHODAS 2.0 - "
      const nameWithoutPrefix = version.name.replace('WHODAS 2.0 - ', '');
      return `WHODAS 2.0 - Questionario - ${nameWithoutPrefix}`;
    }
    return 'WHODAS 2.0 - Questionario';
  }
}
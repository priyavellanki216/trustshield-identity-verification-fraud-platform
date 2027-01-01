import { bootstrapApplication } from '@angular/platform-browser';
import { CommonModule } from '@angular/common';
import { HttpClient, HttpInterceptorFn, provideHttpClient, withInterceptors } from '@angular/common/http';
import { Component, Injectable, OnInit, provideZoneChangeDetection } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';

interface AppRecord {
  id: string;
  fullName: string;
  email: string;
  status: string;
  riskScore: number;
  riskCategory: string;
  riskReasons: string;
  riskPolicyVersion: string;
  createdAt: string;
}
interface Page<T> { content: T[]; totalElements: number; totalPages: number; number: number }
interface AuthResponse { accessToken: string; tokenType: string; expiresAt: string; email: string; role: string }
interface VerificationResponse { decision: string; riskScore: number; riskCategory: string; policyVersion: string; triggeredRules: string[] }

const jwtInterceptor: HttpInterceptorFn = (request, next) => {
  const token = typeof sessionStorage === 'undefined' ? null : sessionStorage.getItem('trustshield.accessToken');
  if (!token || request.url.includes('/api/auth/')) return next(request);
  return next(request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
};

@Injectable({ providedIn: 'root' })
class Api {
  constructor(private http: HttpClient) {}
  list(q = '', flagged = false) {
    return this.http.get<Page<AppRecord>>('/api/applications', {
      params: { page: 0, size: 50, sort: 'createdAt,desc', flagged, ...(q ? { q } : {}) }
    });
  }
  metrics() { return this.http.get<Record<string, number>>('/api/dashboard/metrics'); }
  create(value: unknown) { return this.http.post<AppRecord>('/api/applications', value); }
  verify(id: string, value: unknown) {
    return this.http.post<VerificationResponse>(`/api/applications/${id}/verify`, value);
  }
  authenticate(path: 'login' | 'register', value: unknown) {
    return this.http.post<AuthResponse>(`/api/auth/${path}`, value);
  }
}

@Component({
  selector: 'trustshield-root', standalone: true, imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="login-shell" *ngIf="!token">
      <div class="login-card">
        <div class="brand login-brand"><span class="mark">T</span><div><strong>TrustShield</strong><small>IDENTITY &amp; RISK OPERATIONS</small></div></div>
        <p class="eyebrow">SYNTHETIC DEMONSTRATION</p>
        <h1>{{registerMode ? 'Create an operations account' : 'Sign in to TrustShield'}}</h1>
        <p class="sub">Use synthetic account details only. New public registrations receive the least-privileged OPERATIONS_USER role.</p>
        <form [formGroup]="authForm" (ngSubmit)="authenticate()">
          <label>Email address<input formControlName="email" type="email" autocomplete="username" placeholder="analyst@example.test"></label>
          <label>Password<input formControlName="password" type="password" [autocomplete]="registerMode ? 'new-password' : 'current-password'" placeholder="At least 12 characters"></label>
          <p class="error" *ngIf="error">{{error}}</p>
          <button class="primary login-button" [disabled]="authForm.invalid || authBusy">{{authBusy ? 'Please wait…' : registerMode ? 'Create account' : 'Sign in'}}</button>
        </form>
        <button class="link-button" (click)="registerMode=!registerMode;error=''">{{registerMode ? 'Already registered? Sign in' : 'Need an account? Register'}}</button>
        <p class="disclaimer">Synthetic records only. Risk outcomes are illustrative rules, not verified financial decisions.</p>
      </div>
    </section>
    <ng-container *ngIf="token">
      <header><div class="brand"><span class="mark">T</span><div><strong>TrustShield</strong><small>IDENTITY &amp; RISK OPERATIONS</small></div></div><div class="user"><span class="live"></span> {{email}} · {{role}} <button class="quiet" (click)="logout()">Sign out</button></div></header>
      <div class="layout">
        <aside><p class="nav-title">WORKSPACE</p><a [class.active]="view==='overview'" (click)="setView('overview')">▦ &nbsp; Overview</a><a [class.active]="view==='applications'" (click)="setView('applications')">▤ &nbsp; Applications</a><a [class.active]="view==='review'" (click)="setView('review')">◷ &nbsp; Review queue</a><div class="side-note"><b>Simulation mode</b><p>Every provider outcome is synthetic and entered explicitly for this demonstration.</p></div></aside>
        <main>
          <div class="page-head"><div><div class="eyebrow">RISK OPERATIONS / {{view==='applications'?'APPLICATIONS':view==='review'?'REVIEW QUEUE':'OVERVIEW'}}</div><h1>{{view==='applications'?'Applications':view==='review'?'Flagged applications':'Operations overview'}}</h1><p class="sub">Submit synthetic applications, run simulated checks, and inspect explainable decisions.</p></div><button class="primary" (click)="showForm=!showForm">＋ New application</button></div>
          <section class="metrics" *ngIf="view==='overview'"><article><span>Total applications</span><strong>{{stats.totalApplications ?? '—'}}</strong><small>Submitted records</small></article><article><span>Flagged for review</span><strong class="amber">{{stats.flaggedApplications ?? '—'}}</strong><small>Medium or high risk</small></article><article><span>Verified</span><strong class="green">{{stats.verifiedApplications ?? '—'}}</strong><small>Completed rule checks</small></article><article><span>Manual review</span><strong>{{stats.manualReview ?? '—'}}</strong><small>Requires human attention</small></article></section>
          <p class="notice" role="status" *ngIf="notice">{{notice}}</p>
          <section class="panel" *ngIf="showForm"><div class="panel-head"><div><h2>Submit an application</h2><p>Use fictional applicant data. The application remains RECEIVED until synthetic checks run.</p></div><button class="quiet" (click)="showForm=false">Close</button></div><form [formGroup]="form" (ngSubmit)="submit()"><div class="fields"><label>Full name<input formControlName="fullName" placeholder="Jordan Example"></label><label>Email<input formControlName="email" type="email" placeholder="jordan@example.test"></label><label>Phone<input formControlName="phone" placeholder="+1 555 000 0000"></label><label>Address<input formControlName="address" placeholder="100 Example Street"></label><label>Device identifier<input formControlName="deviceId" placeholder="synthetic-device-01"></label></div><p class="error" *ngIf="error">{{error}}</p><button class="primary" [disabled]="form.invalid||saving">{{saving?'Submitting…':'Submit application'}}</button></form></section>
          <section class="panel" *ngIf="selectedVerification"><div class="panel-head"><div><h2>Run simulated identity checks</h2><p>{{selectedVerification.fullName}} · {{selectedVerification.email}} · synthetic provider only</p></div><button class="quiet" (click)="selectedVerification=null">Cancel</button></div><form [formGroup]="verificationForm" (ngSubmit)="runVerification()"><div class="verification-checks"><label class="check-select">Name match outcome<select formControlName="nameMatches"><option [ngValue]="null">Select outcome</option><option [ngValue]="true">Match</option><option [ngValue]="false">Does not match</option></select></label><label class="check-select">Date-of-birth outcome<select formControlName="dateOfBirthMatches"><option [ngValue]="null">Select outcome</option><option [ngValue]="true">Match</option><option [ngValue]="false">Does not match</option></select></label><label class="check-select">Address outcome<select formControlName="addressMatches"><option [ngValue]="null">Select outcome</option><option [ngValue]="true">Match</option><option [ngValue]="false">Does not match</option></select></label><label class="check-select">Email outcome<select formControlName="emailVerified"><option [ngValue]="null">Select outcome</option><option [ngValue]="true">Verified</option><option [ngValue]="false">Not verified</option></select></label><label class="check-select">Phone outcome<select formControlName="phoneVerified"><option [ngValue]="null">Select outcome</option><option [ngValue]="true">Verified</option><option [ngValue]="false">Not verified</option></select></label><label>Simulated failed attempts<input formControlName="failedAttempts" type="number" min="0" max="20"></label></div><p class="error" *ngIf="error">{{error}}</p><button class="primary" [disabled]="verificationForm.invalid||verifying">{{verifying?'Evaluating…':'Evaluate V1 policy'}}</button></form></section>
          <section class="panel"><div class="panel-head"><div><h2>{{view==='review'?'Flagged applications':'Recent applications'}}</h2><p>Persisted status, risk scores, policy version and rule reasons</p></div><input class="search" placeholder="Search name or email" (input)="search($any($event.target).value)"></div><div class="table-wrap"><table><thead><tr><th>APPLICANT</th><th>SUBMITTED</th><th>DECISION</th><th>RISK</th><th>SCORE</th><th>TRIGGERED RULES</th><th>WORKFLOW</th></tr></thead><tbody><tr *ngFor="let a of apps"><td><b>{{a.fullName}}</b><small>{{a.email}}</small></td><td>{{a.createdAt | date:'medium'}}</td><td><span class="pill" [class.good]="a.status==='VERIFIED'" [class.warn]="a.status!=='VERIFIED'">{{a.status.replaceAll('_',' ')}}</span></td><td>{{a.riskCategory}}</td><td><div class="score"><span [style.width.%]="a.riskScore"></span></div>{{a.riskScore}}/100</td><td class="reasons">{{a.riskReasons || 'Pending synthetic checks'}}</td><td><button *ngIf="canVerify(a)" class="quiet action-button" (click)="beginVerification(a)">{{a.status==='RECEIVED'?'Run checks':'Retry checks'}}</button><small *ngIf="!canVerify(a)">Policy {{a.riskPolicyVersion}}</small></td></tr><tr *ngIf="!apps.length"><td colspan="7" class="empty">{{loading?'Loading applications…':'No matching applications found.'}}</td></tr></tbody></table></div><div class="foot">Showing {{apps.length}} of {{total}} records · API-backed results</div></section>
          <footer>TrustShield is a portfolio demonstration. Checks are simulated; risk scores are deterministic rules, not validated financial decisions.</footer>
        </main>
      </div>
    </ng-container>`,
  styles: []
})
export class AppComponent implements OnInit {
  apps: AppRecord[] = [];
  stats: Record<string, number | null | undefined> = {};
  total = 0;
  loading = true;
  saving = false;
  verifying = false;
  authBusy = false;
  showForm = false;
  error = '';
  notice = '';
  selectedVerification: AppRecord | null = null;
  view: 'overview' | 'applications' | 'review' = 'overview';
  private timer: ReturnType<typeof setTimeout> | undefined;
  private query = '';
  token = '';
  email = '';
  role = '';
  registerMode = false;
  form;
  authForm;
  verificationForm;

  constructor(private api: Api, fb: FormBuilder) {
    this.form = fb.group({
      fullName: ['', [Validators.required, Validators.maxLength(120)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(200)]],
      phone: ['+1 555 0100', [Validators.required, Validators.pattern(/^[+0-9 ()-]{7,32}$/)]],
      address: ['', [Validators.required, Validators.maxLength(240)]],
      deviceId: ['synthetic-device-01', [Validators.required, Validators.maxLength(100)]]
    });
    this.verificationForm = fb.group({
      nameMatches: fb.control<boolean | null>(null, Validators.required),
      dateOfBirthMatches: fb.control<boolean | null>(null, Validators.required),
      addressMatches: fb.control<boolean | null>(null, Validators.required),
      emailVerified: fb.control<boolean | null>(null, Validators.required),
      phoneVerified: fb.control<boolean | null>(null, Validators.required),
      failedAttempts: [0, [Validators.min(0), Validators.max(20)]]
    });
    this.authForm = fb.group({ email: ['', [Validators.required, Validators.email]], password: ['', [Validators.required, Validators.minLength(12)]] });
  }

  ngOnInit() {
    this.token = sessionStorage.getItem('trustshield.accessToken') ?? '';
    this.email = sessionStorage.getItem('trustshield.email') ?? '';
    this.role = sessionStorage.getItem('trustshield.role') ?? '';
    if (this.token) this.refresh();
  }

  authenticate() {
    this.error = '';
    this.authBusy = true;
    this.api.authenticate(this.registerMode ? 'register' : 'login', this.authForm.value)
      .pipe(finalize(() => this.authBusy = false))
      .subscribe({
        next: response => {
          this.token = response.accessToken;
          this.email = response.email;
          this.role = response.role;
          sessionStorage.setItem('trustshield.accessToken', this.token);
          sessionStorage.setItem('trustshield.email', this.email);
          sessionStorage.setItem('trustshield.role', this.role);
          this.error = '';
          this.refresh();
        },
        error: e => this.error = e.status === 409 ? 'An account with that email already exists.' : e.status === 401 ? 'Invalid email or password.' : e.error?.detail || 'Authentication request failed.'
      });
  }

  logout() {
    sessionStorage.removeItem('trustshield.accessToken');
    sessionStorage.removeItem('trustshield.email');
    sessionStorage.removeItem('trustshield.role');
    this.token = ''; this.email = ''; this.role = ''; this.apps = []; this.stats = {}; this.total = 0;
  }

  setView(view: 'overview' | 'applications' | 'review') { this.view = view; this.refresh(this.query); }

  canVerify(application: AppRecord) {
    return application.status === 'RECEIVED' || application.status === 'ADDITIONAL_VERIFICATION_REQUIRED';
  }

  beginVerification(application: AppRecord) {
    this.error = '';
    this.notice = '';
    this.selectedVerification = application;
    this.verificationForm.reset({ nameMatches: null, dateOfBirthMatches: null, addressMatches: null,
      emailVerified: null, phoneVerified: null, failedAttempts: 0 });
  }

  refresh(q = '') {
    this.loading = true;
    this.api.list(q, this.view === 'review').subscribe({
      next: page => { this.apps = page.content; this.total = page.totalElements; this.loading = false; },
      error: e => { this.loading = false; if (e.status === 401) this.logout(); else this.error = 'Cannot reach API. Start the backend and database, then refresh.'; }
    });
    this.api.metrics().subscribe({ next: metrics => this.stats = metrics, error: () => {} });
  }

  search(query: string) {
    this.query = query;
    if (this.timer) clearTimeout(this.timer);
    this.timer = setTimeout(() => this.refresh(query), 250);
  }

  submit() {
    this.error = ''; this.notice = ''; this.saving = true;
    this.api.create(this.form.value).pipe(finalize(() => this.saving = false)).subscribe({
      next: () => {
        this.showForm = false;
        this.form.reset({ deviceId: 'synthetic-device-01' });
        this.notice = 'Application submitted. Run simulated checks from the application row to evaluate policy V1.';
        this.refresh(this.query);
      },
      error: e => this.error = e.status === 409 ? 'An application already exists for that email.' : e.error?.detail || 'Application submission failed.'
    });
  }

  runVerification() {
    if (!this.selectedVerification || this.verificationForm.invalid) return;
    const selected = this.selectedVerification;
    this.error = ''; this.verifying = true;
    this.api.verify(selected.id, this.verificationForm.value).pipe(finalize(() => this.verifying = false)).subscribe({
      next: result => {
        this.selectedVerification = null;
        this.notice = `Synthetic checks completed: ${result.decision.replaceAll('_', ' ')} · score ${result.riskScore}/100 · policy ${result.policyVersion}.`;
        this.refresh(this.query);
      },
      error: e => this.error = e.status === 409 ? 'This application can no longer be verified in its current state.' : e.error?.detail || 'Synthetic verification failed.'
    });
  }
}

if (typeof document !== 'undefined' && document.querySelector('trustshield-root')) {
  bootstrapApplication(AppComponent, {
    providers: [provideHttpClient(withInterceptors([jwtInterceptor])), provideZoneChangeDetection({ eventCoalescing: true })]
  }).catch(console.error);
}

import { FormBuilder } from '@angular/forms';
import { of } from 'rxjs';
import { AppComponent } from './main';

describe('TrustShield verification workflow', () => {
  let api: jasmine.SpyObj<any>;
  let component: AppComponent;

  beforeEach(() => {
    api = jasmine.createSpyObj('Api', ['list', 'metrics', 'verify', 'create', 'authenticate']);
    api.list.and.returnValue(of({ content: [], totalElements: 0, totalPages: 0, number: 0 }));
    api.metrics.and.returnValue(of({ totalApplications: 0 }));
    api.verify.and.returnValue(of({
      decision: 'MANUAL_REVIEW', riskScore: 45, riskCategory: 'MEDIUM',
      policyVersion: 'V1', triggeredRules: ['IDENTITY_MISMATCH']
    }));
    component = new AppComponent(api as any, new FormBuilder());
  });

  it('allows verification only for received and additional-verification applications', () => {
    expect(component.canVerify({ status: 'RECEIVED' } as any)).toBeTrue();
    expect(component.canVerify({ status: 'ADDITIONAL_VERIFICATION_REQUIRED' } as any)).toBeTrue();
    expect(component.canVerify({ status: 'VERIFIED' } as any)).toBeFalse();
    expect(component.canVerify({ status: 'MANUAL_REVIEW' } as any)).toBeFalse();
  });

  it('requires explicit outcomes before submitting synthetic checks', () => {
    const application = { id: 'synthetic-app-1', fullName: 'Jordan Example', email: 'jordan@example.test' } as any;
    component.beginVerification(application);
    expect(component.verificationForm.invalid).toBeTrue();
    component.runVerification();
    expect(api.verify).not.toHaveBeenCalled();
  });

  it('allows explicit false match outcomes and validates attempt boundaries', () => {
    component.verificationForm.patchValue({ nameMatches: false, dateOfBirthMatches: true,
      addressMatches: true, emailVerified: true, phoneVerified: true });
    expect(component.verificationForm.valid).toBeTrue();
    component.verificationForm.patchValue({ failedAttempts: 21 });
    expect(component.verificationForm.valid).toBeFalse();
    component.verificationForm.patchValue({ failedAttempts: 20 });
    expect(component.verificationForm.valid).toBeTrue();
  });

  it('posts the selected synthetic checks and displays the returned V1 decision', () => {
    const application = {
      id: 'synthetic-app-1', fullName: 'Jordan Example', email: 'jordan@example.test',
      status: 'RECEIVED', riskScore: 0, riskCategory: 'LOW', riskReasons: '',
      riskPolicyVersion: 'V1', createdAt: '2027-01-01T00:00:00Z'
    };
    component.beginVerification(application);
    component.verificationForm.patchValue({ nameMatches: false, dateOfBirthMatches: true,
      addressMatches: true, emailVerified: true, phoneVerified: true });
    component.runVerification();

    expect(api.verify).toHaveBeenCalledWith('synthetic-app-1', jasmine.objectContaining({ nameMatches: false }));
    expect(component.selectedVerification).toBeNull();
    expect(component.notice).toContain('MANUAL REVIEW');
    expect(component.notice).toContain('score 45/100');
  });
});

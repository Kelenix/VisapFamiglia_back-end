import { Routes } from '@angular/router';
import { HomeComponent } from './components/home/home';
import { AuthGuard } from './guards/auth.guard';
import { StudentGuard } from './guards/student.guard';
import { AdminGuard } from './guards/admin.guard';
import { AgentGuard } from './guards/agent.guard';
import { ParentGuard } from './guards/parent.guard';
import { GuarantorGuard } from './guards/guarantor.guard';

export const routes: Routes = [
  // --- Pages publiques (chargement immédiat pour perf initiale) ---
  { path: '', component: HomeComponent },
  { path: 'login',       loadComponent: () => import('./pages/auth/login/login').then(m => m.LoginComponent) },
  { path: 'register',    loadComponent: () => import('./pages/auth/register/register').then(m => m.RegisterComponent) },
  { path: 'conditions',  loadComponent: () => import('./pages/auth/conditions/conditions').then(m => m.ConditionsComponent) },
  { path: 'verify-info',      loadComponent: () => import('./pages/auth/verify-info/verify-info').then(m => m.VerifyInfoComponent) },
  { path: 'forgot-password', loadComponent: () => import('./pages/auth/forgot-password/forgot-password').then(m => m.ForgotPasswordComponent) },
  { path: 'reset-password',  loadComponent: () => import('./pages/auth/reset-password/reset-password').then(m => m.ResetPasswordComponent) },
  { path: 'verify-email',    loadComponent: () => import('./pages/auth/verify-email/verify-email').then(m => m.VerifyEmailComponent) },
  { path: 'features',            loadComponent: () => import('./pages/features/features').then(m => m.FeaturesComponent) },
  { path: 'privacy-policy',      loadComponent: () => import('./pages/legal/privacy-policy/privacy-policy').then(m => m.PrivacyPolicyComponent) },
  { path: 'legal-notice',        loadComponent: () => import('./pages/legal/legal-notice/legal-notice').then(m => m.LegalNoticeComponent) },
  { path: 'terms-of-use',        loadComponent: () => import('./pages/legal/terms-of-use/terms-of-use').then(m => m.TermsOfUseComponent) },
  { path: 'contact',             loadComponent: () => import('./pages/contact/contact').then(m => m.ContactComponent) },
  { path: 'university-admission',loadComponent: () => import('./pages/university-admission/university-admission').then(m => m.UniversityAdmissionComponent) },
  { path: 'visa-procedure',      loadComponent: () => import('./pages/visa-procedure/visa-procedure').then(m => m.VisaProcedureComponent) },
  { path: 'tolcs',               loadComponent: () => import('./pages/tolcs/tolcs').then(m => m.TolcsComponent) },
  { path: 'visa-premium',        loadComponent: () => import('./pages/visa-premium/visa-premium').then(m => m.VisaPremiumComponent) },

  // --- Onboarding étudiant ---
  { path: 'onboarding', canActivate: [StudentGuard],
    loadComponent: () => import('./pages/onboarding/onboarding').then(m => m.OnboardingComponent) },

  // --- Espace Étudiant ---
  { path: 'student/dashboard',               canActivate: [StudentGuard], loadComponent: () => import('./pages/student/dashboard/dashboard').then(m => m.StudentDashboardComponent) },
  { path: 'student/notifications',           canActivate: [StudentGuard], loadComponent: () => import('./pages/student/notifications/notifications').then(m => m.NotificationsComponent) },
  { path: 'student/profile',                 canActivate: [StudentGuard], loadComponent: () => import('./pages/student/profile/profile').then(m => m.StudentProfileComponent) },
  { path: 'student/dossier',                 canActivate: [StudentGuard], loadComponent: () => import('./pages/student/dossier/dossier').then(m => m.StudentDossierComponent) },
  { path: 'student/documents',               canActivate: [StudentGuard], loadComponent: () => import('./pages/student/documents-list/documents-list').then(m => m.StudentDocumentsListComponent) },
  { path: 'student/documents/:dossierId',    canActivate: [StudentGuard], loadComponent: () => import('./pages/student/documents/documents').then(m => m.StudentDocumentsComponent) },
  { path: 'student/contact-agent/:dossierId',canActivate: [StudentGuard], loadComponent: () => import('./pages/student/contact-agent/contact-agent.component').then(m => m.ContactAgentComponent) },
  { path: 'student/payment/:packId/:dossierId', canActivate: [StudentGuard], loadComponent: () => import('./pages/student/payment/payment.component').then(m => m.PaymentComponent) },

  // --- Espace Admin ---
  { path: 'admin',                          canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/admin-dashboard/admin-dashboard').then(m => m.AdminDashboardComponent) },
  { path: 'admin/students',                 canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/students/students').then(m => m.StudentsComponent) },
  { path: 'admin/student-details/:id',      canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/student-details/student-details').then(m => m.StudentDetailsComponent) },
  { path: 'admin/validation/:userId',       canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/validation/validation').then(m => m.ValidationComponent) },
  { path: 'admin/dossiers',                 canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/dossiers/dossiers').then(m => m.AdminDossiersComponent) },
  { path: 'admin/dossiers/:id',             canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/dossier-details/dossier-details').then(m => m.AdminDossierDetailsComponent) },
  { path: 'admin/create-agent',             canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/create-agent/create-agent').then(m => m.CreateAgentComponent) },
  { path: 'admin/create-admin',             canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/create-admin/create-admin').then(m => m.CreateAdminComponent) },
  { path: 'admin/agents',                   canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/agents/agents').then(m => m.AdminAgentsComponent) },
  { path: 'admin/admins',                   canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/admins/admins').then(m => m.AdminAdminsComponent) },
  { path: 'admin/premium-assignments',      canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/premium-assignments/premium-assignments').then(m => m.PremiumAssignmentsComponent) },
  { path: 'admin/parent-links',             canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/parent-links/parent-links').then(m => m.AdminParentLinksComponent) },
  { path: 'admin/parents',                  canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/parents/parents').then(m => m.AdminParentsComponent) },
  { path: 'admin/guarantors',               canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/guarantors/guarantors').then(m => m.AdminGuarantorsComponent) },
  { path: 'admin/create-structure',         canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/create-structure/create-structure').then(m => m.CreateStructureComponent) },
  { path: 'admin/edit-institution-type/:id',canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/create-structure/create-structure').then(m => m.CreateStructureComponent) },
  { path: 'admin/structures',               canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/structures/structures').then(m => m.AdminStructuresComponent) },
  { path: 'admin/hero-config',              canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/hero-config/hero-config').then(m => m.HeroConfigComponent) },
  { path: 'admin/statistics', canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/statistics/statistics').then(m => m.AdminStatisticsComponent) },
  { path: 'admin/archived',   canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/archived/archived').then(m => m.AdminArchivedComponent) },
  { path: 'admin/all-users',  canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/all-users/all-users').then(m => m.AllUsersComponent) },
  { path: 'admin/contact-requests', canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/contact-requests/contact-requests').then(m => m.ContactRequestsComponent) },
  { path: 'admin/exam-requests',   canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/exam-requests/exam-requests').then(m => m.ExamRequestsComponent) },
  { path: 'admin/premium-packs',  canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/premium-packs-manage/premium-packs-manage').then(m => m.PremiumPacksManageComponent) },
  { path: 'admin/testimonials',   canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/testimonials-manage/testimonials-manage').then(m => m.TestimonialsManageComponent) },
  { path: 'admin/services',       canActivate: [AuthGuard, AdminGuard], loadComponent: () => import('./pages/admin/services-manage/services-manage').then(m => m.ServicesManageComponent) },

  // --- Espace Agent ---
  { path: 'agent',            canActivate: [AuthGuard, AgentGuard], loadComponent: () => import('./pages/agent/dashboard/agent-dashboard.component').then(m => m.AgentDashboardComponent) },
  { path: 'agent/dossier/:id',canActivate: [AuthGuard, AgentGuard], loadComponent: () => import('./pages/agent/dossier-details/agent-dossier-details.component').then(m => m.AgentDossierDetailsComponent) },

  // --- Espace Parent ---
  { path: 'parent/dashboard',     canActivate: [AuthGuard, ParentGuard], loadComponent: () => import('./pages/parent/dashboard/dashboard').then(m => m.ParentDashboardComponent) },
  { path: 'parent/children',      canActivate: [AuthGuard, ParentGuard], loadComponent: () => import('./pages/parent/children/children').then(m => m.ParentChildrenComponent) },
  { path: 'parent/children/link', canActivate: [AuthGuard, ParentGuard], loadComponent: () => import('./pages/parent/children/link-child/link-child').then(m => m.LinkChildComponent) },
  { path: 'parent/dossiers',      canActivate: [AuthGuard, ParentGuard], loadComponent: () => import('./pages/parent/dossiers/dossiers').then(m => m.ParentDossiersComponent) },
  { path: 'parent/dossiers/:id', canActivate: [AuthGuard, ParentGuard], loadComponent: () => import('./pages/parent/dossier-detail/dossier-detail').then(m => m.ParentDossierDetailComponent) },
  { path: 'parent/notifications', canActivate: [AuthGuard, ParentGuard], loadComponent: () => import('./pages/parent/notifications/notifications').then(m => m.ParentNotificationsComponent) },
  { path: 'parent/profile',       canActivate: [AuthGuard, ParentGuard], loadComponent: () => import('./pages/parent/profile/profile').then(m => m.ParentProfileComponent) },

  // --- Espace Garant ---
  { path: 'guarantor/dashboard',   canActivate: [AuthGuard, GuarantorGuard], loadComponent: () => import('./pages/guarantor/dashboard/dashboard').then(m => m.GuarantorDashboardComponent) },
  { path: 'guarantor/assignments', canActivate: [AuthGuard, GuarantorGuard], loadComponent: () => import('./pages/guarantor/assignments/assignments').then(m => m.GuarantorAssignmentsComponent) },
  { path: 'guarantor/profile',     canActivate: [AuthGuard, GuarantorGuard], loadComponent: () => import('./pages/guarantor/profile/profile').then(m => m.GuarantorProfileComponent) },

  // --- Messagerie ---
  { path: 'messaging',     canActivate: [AuthGuard], loadComponent: () => import('./pages/messaging/messaging').then(m => m.MessagingComponent) },
  { path: 'messaging/new', canActivate: [AuthGuard], loadComponent: () => import('./pages/messaging/new-conversation').then(m => m.NewConversationComponent) },
  { path: 'messaging/:id', canActivate: [AuthGuard], loadComponent: () => import('./pages/messaging/conversation-detail').then(m => m.ConversationDetailComponent) },

  // --- 404 ---
  { path: '**', loadComponent: () => import('./pages/not-found/not-found').then(m => m.NotFoundComponent) }
];

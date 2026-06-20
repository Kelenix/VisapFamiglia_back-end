import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router, ActivatedRoute } from '@angular/router';
import { AdminService } from '../../../services/admin.service';
import { AuthService } from '../../../services/auth.service';
import { environment } from '../../../../environments/environment';

interface InstitutionTypeData {
  code: string;
  name: string;
  description: string;
  websiteUrl: string;
  displayOrder: number;
}

interface InstitutionTypeResponse {
  id: number;
  code: string;
  name: string;
  description: string;
  imageUrl: string;
  websiteUrl: string;
  active: boolean;
  displayOrder: number;
  createdAt: string;
  updatedAt: string;
}

@Component({
  selector: 'app-create-structure',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './create-structure.html',
  styleUrls: ['./create-structure.css']
})
export class CreateStructureComponent implements OnInit {
  institutionTypeData: InstitutionTypeData = {
    code: '',
    name: '',
    description: '',
    websiteUrl: '',
    displayOrder: 0
  };

  selectedImage: File | null = null;
  imagePreview: string | null = null;
  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  createdInstitutionType: InstitutionTypeResponse | null = null;
  
  isEditMode = false;
  institutionTypeId: number | null = null;
  currentImageUrl: string | null = null;
  isActive: boolean = true;

  constructor(
    private adminService: AdminService,
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute,
    private location: Location
  ) {}

  ngOnInit() {
    if (!this.authService.isAdmin()) {
      this.router.navigate(['/login']);
      return;
    }

    // Vérifier si on est en mode édition
    this.route.params.subscribe(params => {
      if (params['id']) {
        this.isEditMode = true;
        this.institutionTypeId = +params['id'];
        this.loadInstitutionType();
      }
    });
  }

  /**
   * Charge les données du type d'institution pour l'édition
   */
  loadInstitutionType() {
    if (!this.institutionTypeId) return;

    this.isLoading = true;
    this.error = null;

    this.adminService.getInstitutionTypeById(this.institutionTypeId).subscribe({
      next: (institutionType: InstitutionTypeResponse) => {
        this.institutionTypeData = {
          code: institutionType.code,
          name: institutionType.name,
          description: institutionType.description || '',
          websiteUrl: institutionType.websiteUrl || '',
          displayOrder: institutionType.displayOrder || 0
        };
        this.currentImageUrl = institutionType.imageUrl;
        this.isActive = institutionType.active !== false;
        if (institutionType.imageUrl) {
          this.imagePreview = this.getImageUrl(institutionType.imageUrl);
        }
        this.isLoading = false;
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors du chargement: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Retourne l'URL complète de l'image
   */
  getImageUrl(imageUrl: string | null): string {
    if (!imageUrl) {
      return '';
    }
    if (imageUrl.startsWith('http')) {
      return imageUrl;
    }
    const filename = imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
    // Endpoint backend : GET /api/v1/admin/institution-types/images/{filename}
    // Utiliser environment.apiUrl pour bénéficier du proxy en dev et du bon host en prod.
    return `${environment.apiUrl}/admin/institution-types/images/${filename}`;
  }

  onImageSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      const file = input.files[0];
      
      // Validation du type de fichier
      if (!file.type.startsWith('image/')) {
        this.error = 'Le fichier doit être une image';
        return;
      }

      // Validation de la taille (5 MB max)
      if (file.size > 5 * 1024 * 1024) {
        this.error = 'L\'image ne doit pas dépasser 5 MB';
        return;
      }

      this.selectedImage = file;
      this.error = null;

      // Afficher l'aperçu
      const reader = new FileReader();
      reader.onload = (e) => {
        this.imagePreview = e.target?.result as string;
      };
      reader.readAsDataURL(file);
    }
  }

  removeImage() {
    this.selectedImage = null;
    // Si on est en mode édition et qu'il y a une image existante, on garde l'aperçu
    if (this.isEditMode && this.currentImageUrl) {
      this.imagePreview = this.getImageUrl(this.currentImageUrl);
    } else {
      this.imagePreview = null;
    }
  }

  onSubmit() {
    if (!this.validateForm()) {
      return;
    }

    this.isLoading = true;
    this.error = null;
    this.success = null;
    this.createdInstitutionType = null;

    if (this.isEditMode && this.institutionTypeId) {
      // Mode édition
      const updateData = {
        ...this.institutionTypeData,
        active: this.isActive
      };
      
      this.adminService.updateInstitutionType(this.institutionTypeId, updateData, this.selectedImage).subscribe({
        next: (response: InstitutionTypeResponse) => {
          this.isLoading = false;
          this.createdInstitutionType = response;
          this.success = 'Type d\'institution modifié avec succès !';
          // Recharger les données pour mettre à jour l'aperçu
          this.loadInstitutionType();
        },
        error: (error) => {
          this.isLoading = false;
          console.error('Erreur lors de la modification:', error);
          
          if (error.status === 400) {
            this.error = error.error?.error || error.error?.message || 'Données invalides';
          } else if (error.status === 404) {
            this.error = 'Type d\'institution non trouvé';
          } else if (error.status === 0) {
            this.error = 'Impossible de se connecter au serveur';
          } else {
            this.error = `Erreur lors de la modification (${error.status})`;
          }
        }
      });
    } else {
      // Mode création
      this.adminService.createInstitutionType(this.institutionTypeData, this.selectedImage).subscribe({
        next: (response: InstitutionTypeResponse) => {
          this.isLoading = false;
          this.createdInstitutionType = response;
          this.success = 'Type d\'institution créé avec succès !';
          this.resetForm();
        },
        error: (error) => {
          this.isLoading = false;
          console.error('Erreur lors de la création:', error);
          
          if (error.status === 400) {
            this.error = error.error?.error || error.error?.message || 'Données invalides';
          } else if (error.status === 0) {
            this.error = 'Impossible de se connecter au serveur';
          } else {
            this.error = `Erreur lors de la création (${error.status})`;
          }
        }
      });
    }
  }

  private validateForm(): boolean {
    if (!this.institutionTypeData.code || this.institutionTypeData.code.trim() === '') {
      this.error = 'Le code est obligatoire';
      return false;
    }

    if (!this.institutionTypeData.name || this.institutionTypeData.name.trim() === '') {
      this.error = 'Le nom est obligatoire';
      return false;
    }

    if (this.institutionTypeData.websiteUrl && this.institutionTypeData.websiteUrl.trim() !== '') {
      try {
        new URL(this.institutionTypeData.websiteUrl);
      } catch {
        this.error = 'Veuillez entrer une URL valide';
        return false;
      }
    }

    return true;
  }

  resetForm() {
    this.institutionTypeData = {
      code: '',
      name: '',
      description: '',
      websiteUrl: '',
      displayOrder: 0
    };
    this.selectedImage = null;
    this.imagePreview = null;
  }

  goBack() {
    this.location.back();
  }
}


import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { StudentService } from '../../services/student.service';
import { AuthService } from '../../services/auth.service';
import { Student, Level } from '../../models/student.model';

@Component({
  selector: 'app-students',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './students.component.html',
  styleUrls: ['./students.component.scss']
})
export class StudentsComponent implements OnInit {
  students: Student[] = [];
  levels = Object.values(Level);
  
  // Pagination
  currentPage = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;
  
  // Filters
  searchQuery = '';
  selectedLevel = '';
  sortBy = 'id';
  sortDir = 'asc';
  
  // UI State
  loading = false;
  showModal = false;
  editMode = false;
  errorMessage = '';
  successMessage = '';
  
  // Current student for create/edit
  currentStudent: Student = this.getEmptyStudent();
  
  // Import/Export
  importLoading = false;
  importResult: any = null;
  
  username: string | null = '';
  
  // Make Math available in template
  Math = Math;

  constructor(
    private studentService: StudentService,
    private authService: AuthService
  ) {
    this.username = this.authService.getUsername();
  }

  ngOnInit(): void {
    this.loadStudents();
  }

  loadStudents(): void {
    this.loading = true;
    this.errorMessage = '';
    
    this.studentService.getStudents(
      this.currentPage,
      this.pageSize,
      this.sortBy,
      this.sortDir,
      this.searchQuery || undefined,
      this.selectedLevel || undefined
    ).subscribe({
      next: (response) => {
        this.students = response.content;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = 'Failed to load students';
        this.loading = false;
      }
    });
  }

  onSearch(): void {
    this.currentPage = 0;
    this.loadStudents();
  }

  onFilterChange(): void {
    this.currentPage = 0;
    this.loadStudents();
  }

  resetFilters(): void {
    this.searchQuery = '';
    this.selectedLevel = '';
    this.currentPage = 0;
    this.loadStudents();
  }

  onSort(field: string): void {
    if (this.sortBy === field) {
      this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortBy = field;
      this.sortDir = 'asc';
    }
    this.loadStudents();
  }

  previousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadStudents();
    }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadStudents();
    }
  }

  openCreateModal(): void {
    this.editMode = false;
    this.currentStudent = this.getEmptyStudent();
    this.showModal = true;
    this.errorMessage = '';
  }

  openEditModal(student: Student): void {
    this.editMode = true;
    this.currentStudent = { ...student };
    this.showModal = true;
    this.errorMessage = '';
  }

  closeModal(): void {
    this.showModal = false;
    this.currentStudent = this.getEmptyStudent();
    this.errorMessage = '';
  }

  saveStudent(): void {
    this.loading = true;
    this.errorMessage = '';

    if (this.editMode && this.currentStudent.id) {
      this.studentService.updateStudent(this.currentStudent.id, this.currentStudent).subscribe({
        next: () => {
          this.loading = false;
          this.closeModal();
          this.showSuccess('Student updated successfully');
          this.loadStudents();
        },
        error: (error) => {
          this.loading = false;
          this.errorMessage = error.error?.message || 'Failed to update student';
        }
      });
    } else {
      this.studentService.createStudent(this.currentStudent).subscribe({
        next: () => {
          this.loading = false;
          this.closeModal();
          this.showSuccess('Student created successfully');
          this.loadStudents();
        },
        error: (error) => {
          this.loading = false;
          this.errorMessage = error.error?.message || 'Failed to create student';
        }
      });
    }
  }

  deleteStudent(id: number): void {
    if (confirm('Are you sure you want to delete this student?')) {
      this.loading = true;
      this.studentService.deleteStudent(id).subscribe({
        next: () => {
          this.loading = false;
          this.showSuccess('Student deleted successfully');
          this.loadStudents();
        },
        error: (error) => {
          this.loading = false;
          this.errorMessage = error.error?.message || 'Failed to delete student';
        }
      });
    }
  }

  exportToCsv(): void {
    this.studentService.exportToCsv().subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = 'students.csv';
        link.click();
        window.URL.revokeObjectURL(url);
        this.showSuccess('Students exported successfully');
      },
      error: (error) => {
        this.errorMessage = 'Failed to export students';
      }
    });
  }

  onFileSelected(event: any): void {
    const file: File = event.target.files[0];
    if (file) {
      this.importFromCsv(file);
    }
  }

  importFromCsv(file: File): void {
    this.importLoading = true;
    this.importResult = null;
    this.errorMessage = '';

    this.studentService.importFromCsv(file).subscribe({
      next: (result) => {
        this.importLoading = false;
        this.importResult = result;
        if (result.successCount > 0) {
          this.loadStudents();
        }
      },
      error: (error) => {
        this.importLoading = false;
        this.errorMessage = error.error?.message || 'Failed to import students';
      }
    });
  }

  closeImportResult(): void {
    this.importResult = null;
  }

  logout(): void {
    this.authService.logout();
  }

  private getEmptyStudent(): Student {
    return {
      username: '',
      level: Level.KINDERGARTEN,
      firstName: '',
      lastName: '',
      email: '',
      phone: '',
      address: ''
    };
  }

  private showSuccess(message: string): void {
    this.successMessage = message;
    setTimeout(() => {
      this.successMessage = '';
    }, 3000);
  }

  getLevelDisplay(level: Level): string {
    return level.replace(/_/g, ' ');
  }

  getLevelClass(level: Level): string {
    const levelStr = level.toString();
    if (levelStr.includes('ELEMENTARY')) {
      return 'level-1';
    } else if (levelStr.includes('MIDDLE')) {
      return 'level-2';
    } else if (levelStr.includes('HIGH')) {
      return 'level-3';
    } else if (levelStr.includes('UNDERGRADUATE')) {
      return 'level-4';
    } else if (levelStr.includes('GRADUATE') || levelStr.includes('POSTGRADUATE')) {
      return 'level-5';
    }
    return 'level-1';
  }
}

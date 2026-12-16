import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  private apiUrl = 'http://localhost:8080/api';

  // Sesión y navegación
  token: string | null = null;
  employeeId: number | null = null;
  employeeName: string = '';
  activeTab: string = 'rentals';
  message: string = '';
  error: string = '';

  // Formulario de Login
  loginData = { employeeNumber: 'EMP32901', password: 'password' };

  // Listas de datos
  clients: any[] = [];
  categories: any[] = [];
  vehicles: any[] = [];
  rentals: any[] = [];
  reportAvailable: any[] = [];
  reportActive: any[] = [];
  reportHistory: any[] = [];
  selectedHistoryClientId: number | null = null;

  // Formularios de creación
  newClient = { fullName: '', address: '', birthDate: '', phone: '' };
  newVehicle = { brand: '', model: '', year: 2024, plate: '', color: '', categoryId: 1 };
  newRental = { clientId: null as number | null, vehicleId: null as number | null, startDate: '', endDate: '' };

  constructor(private http: HttpClient, private cdr: ChangeDetectorRef) {}

  ngOnInit() {
    const savedToken = localStorage.getItem('token');
    if (savedToken) {
      this.token = savedToken;
      this.employeeId = Number(localStorage.getItem('employeeId'));
      this.employeeName = localStorage.getItem('employeeName') || '';
      this.loadAllData();
    }
  }

  private getHeaders() {
    return { headers: new HttpHeaders({ Authorization: `Bearer ${this.token}` }) };
  }

  private notify(msg: string, isError = false) {
    this.message = isError ? '' : msg;
    this.error = isError ? msg : '';
    this.cdr.detectChanges();
    setTimeout(() => {
      this.message = '';
      this.error = '';
      this.cdr.detectChanges();
    }, 4000);
  }

  login() {
    this.http.post<any>(`${this.apiUrl}/auth/login`, this.loginData).subscribe({
      next: (res) => {
        this.token = res.token;
        this.employeeId = res.employeeId;
        this.employeeName = res.fullName;
        localStorage.setItem('token', res.token);
        localStorage.setItem('employeeId', String(res.employeeId));
        localStorage.setItem('employeeName', res.fullName);
        this.loadAllData();
        this.cdr.detectChanges();
      },
      error: () => this.notify('Número de empleado o contraseña incorrectos', true)
    });
  }

  logout() {
    localStorage.clear();
    this.token = null;
    this.cdr.detectChanges();
  }

  loadAllData() {
    this.http.get<any[]>(`${this.apiUrl}/clients`, this.getHeaders()).subscribe(d => {
      this.clients = d;
      this.cdr.detectChanges();
    });
    this.http.get<any[]>(`${this.apiUrl}/categories`, this.getHeaders()).subscribe(d => {
      this.categories = d;
      this.cdr.detectChanges();
    });
    this.http.get<any[]>(`${this.apiUrl}/vehicles`, this.getHeaders()).subscribe(d => {
      this.vehicles = d;
      this.cdr.detectChanges();
    });
    this.http.get<any[]>(`${this.apiUrl}/rentals`, this.getHeaders()).subscribe(d => {
      this.rentals = d;
      this.cdr.detectChanges();
    });
    this.loadReports();
  }

  loadReports() {
    this.http.get<any[]>(`${this.apiUrl}/reports/available-vehicles`, this.getHeaders()).subscribe(d => {
      this.reportAvailable = d;
      this.cdr.detectChanges();
    });
    this.http.get<any[]>(`${this.apiUrl}/reports/active-rentals`, this.getHeaders()).subscribe(d => {
      this.reportActive = d;
      this.cdr.detectChanges();
    });
    if (this.selectedHistoryClientId) {
      this.http.get<any[]>(`${this.apiUrl}/reports/client-history/${this.selectedHistoryClientId}`, this.getHeaders())
        .subscribe(d => {
          this.reportHistory = d;
          this.cdr.detectChanges();
        });
    }
  }

  createClient() {
    this.http.post(`${this.apiUrl}/clients`, this.newClient, this.getHeaders()).subscribe({
      next: () => {
        this.newClient = { fullName: '', address: '', birthDate: '', phone: '' };
        this.loadAllData();
        this.notify('Cliente registrado correctamente');
      },
      error: () => this.notify('Error al registrar cliente', true)
    });
  }

  createVehicle() {
    const payload = {
      ...this.newVehicle,
      category: { id: Number(this.newVehicle.categoryId) }
    };
    this.http.post(`${this.apiUrl}/vehicles`, payload, this.getHeaders()).subscribe({
      next: () => {
        this.newVehicle = { brand: '', model: '', year: 2024, plate: '', color: '', categoryId: 1 };
        this.loadAllData();
        this.notify('Vehículo agregado al inventario');
      },
      error: () => this.notify('Error al registrar vehículo (revisa que la placa no esté repetida)', true)
    });
  }

  changeVehicleStatus(id: number, status: string) {
    this.http.patch(`${this.apiUrl}/vehicles/${id}/status`, { status }, this.getHeaders()).subscribe({
      next: () => {
        this.loadAllData();
        this.notify('Estado del vehículo actualizado');
      }
    });
  }

  createRental() {
    const payload = {
      clientId: Number(this.newRental.clientId),
      vehicleId: Number(this.newRental.vehicleId),
      employeeId: this.employeeId,
      startDate: this.newRental.startDate,
      endDate: this.newRental.endDate
    };
    this.http.post(`${this.apiUrl}/rentals`, payload, this.getHeaders()).subscribe({
      next: () => {
        this.newRental = { clientId: null, vehicleId: null, startDate: '', endDate: '' };
        this.loadAllData();
        this.notify('Renta registrada con éxito');
      },
      error: (err) => this.notify(err.error?.error || 'Error al registrar la renta', true)
    });
  }

  returnVehicle(rentalId: number, hasMechanicalIssues: boolean) {
    const notes = prompt('Observaciones de la devolución:', hasMechanicalIssues ? 'Falla mecánica detectada' : 'Sin novedades') || 'Sin observaciones';
    this.http.post(`${this.apiUrl}/rentals/${rentalId}/return`, { hasMechanicalIssues, returnNotes: notes }, this.getHeaders()).subscribe({
      next: () => {
        this.loadAllData();
        this.notify(hasMechanicalIssues ? 'Vehículo devuelto y enviado a mantenimiento' : 'Vehículo devuelto y disponible');
      },
      error: () => this.notify('Error al procesar devolución', true)
    });
  }
}

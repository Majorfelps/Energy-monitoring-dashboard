import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NgChartsModule } from 'ng2-charts';
import { ChartConfiguration, ChartType } from 'chart.js';
import { EnergyService, EnergyConsumption, Meter } from '../services/energy.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, NgChartsModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit, OnDestroy {
  meters: Meter[] = [];
  selectedMeter: Meter | null = null;
  
  // Dashboard Status
  totalConsumptionToday: number = 0;
  peakConsumption: number = 0;
  averageConsumption: number = 0;
  readingCount: number = 0;

  // Chart Properties
  public lineChartData: ChartConfiguration['data'] = {
    datasets: [
      {
        data: [],
        label: 'Real-time Consumption (kWh)',
        backgroundColor: 'rgba(54, 162, 235, 0.2)',
        borderColor: 'rgba(54, 162, 235, 1)',
        pointBackgroundColor: 'rgba(54, 162, 235, 1)',
        pointBorderColor: '#fff',
        pointHoverBackgroundColor: '#fff',
        pointHoverBorderColor: 'rgba(54, 162, 235, 1)',
        fill: 'origin',
      }
    ],
    labels: []
  };

  public lineChartOptions: ChartConfiguration['options'] = {
    elements: {
      line: { tension: 0.5 }
    },
    scales: {
      x: {},
      y: { min: 0 }
    },
    responsive: true,
    animation: {
      duration: 500, // animação suave 
      easing: 'linear'
    }
  };

  public lineChartType: ChartType = 'line';

  private subscription: Subscription = new Subscription();

  constructor(private energyService: EnergyService) {}

  ngOnInit() {
    this.energyService.getMeters().subscribe(data => {
      this.meters = data;
      if (this.meters.length > 0) {
        this.selectedMeter = this.meters[0];
        this.loadInitialData();
      }
    });

    // Real-time WebSockets
    this.subscription = this.energyService.getRealTimeConsumption().subscribe(data => {
      if (this.selectedMeter && data.meter.id === this.selectedMeter.id) {
        this.updateChart(data);
        this.updateMetrics(data.consumptionValue);
      }
    });
  }

  loadInitialData() {
    if(!this.selectedMeter) return;
    const today = new Date().toISOString().split('T')[0];
    
    // Reset Data
    this.lineChartData.datasets[0].data = [];
    this.lineChartData.labels = [];
    this.totalConsumptionToday = 0;
    this.peakConsumption = 0;
    this.readingCount = 0;

    this.energyService.getHourlyConsumption(this.selectedMeter.id, today).subscribe(history => {
        history.forEach(reg => {
           this.updateChart(reg);
           this.updateMetrics(reg.consumptionValue);
        });
    });
  }

  updateChart(record: EnergyConsumption) {
    const timeLabel = new Date(record.timestamp).toLocaleTimeString();
    
    this.lineChartData.labels?.push(timeLabel);
    this.lineChartData.datasets[0].data.push(record.consumptionValue);

    // Manter no máximo 20 pontos no gráfico para deslizar estilo monitor
    if (this.lineChartData.labels!.length > 20) {
      this.lineChartData.labels?.shift();
      this.lineChartData.datasets[0].data.shift();
    }
    
    // Forçar atualização pro Angular Change Detection
    this.lineChartData = { ...this.lineChartData };
  }

  updateMetrics(val: number) {
    this.totalConsumptionToday += val;
    this.readingCount++;
    this.averageConsumption = this.totalConsumptionToday / this.readingCount;
    if (val > this.peakConsumption) {
        this.peakConsumption = val;
    }
  }

  onMeterSelect(meter: Meter) {
    this.selectedMeter = meter;
    this.loadInitialData();
  }

  ngOnDestroy() {
    if (this.subscription) {
      this.subscription.unsubscribe();
    }
  }
}

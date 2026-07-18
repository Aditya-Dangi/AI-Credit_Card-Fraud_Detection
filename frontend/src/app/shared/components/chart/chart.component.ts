import { Component, input } from '@angular/core';
import {
  NgApexchartsModule,
  ApexAxisChartSeries,
  ApexChart,
  ApexXAxis,
  ApexStroke,
} from 'ng-apexcharts';

@Component({
  selector: 'app-chart',
  standalone: true,
  imports: [NgApexchartsModule],
  templateUrl: './chart.component.html',
  styleUrl: './chart.component.css',
})
export class ChartComponent {
  data = input<number[]>([]);
  categories = input<string[]>([]);

  chart: ApexChart = {
    type: 'area',
    height: 350,
    toolbar: {
      show: false,
    },
  };

  stroke: ApexStroke = {
    curve: 'smooth',
  };

  get series(): ApexAxisChartSeries {
    return [
      {
        name: 'Monthly Spending',
        data: this.data(),
      },
    ];
  }

  get xaxis(): ApexXAxis {
    return {
      categories: this.categories(),
    };
  }
}

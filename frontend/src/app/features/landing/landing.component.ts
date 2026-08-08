import { CommonModule } from '@angular/common';
import { AfterViewInit, Component, ElementRef, OnDestroy, ViewChild, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';

interface Feature {
  icon: string;
  title: string;
  description: string;
}

interface Stat {
  label: string;
  target: number;
  suffix: string;
  value: number;
}

interface Step {
  title: string;
  description: string;
  icon: string;
}

interface Testimonial {
  name: string;
  role: string;
  bank: string;
  quote: string;
  rating: number;
}

interface Faq {
  question: string;
  answer: string;
  open: boolean;
}

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [CommonModule, RouterLink, MatIconModule],
  templateUrl: './landing.component.html',
  styleUrl: './landing.component.css',
})
export class LandingComponent implements AfterViewInit, OnDestroy {
  @ViewChild('statsSection') statsSection?: ElementRef<HTMLElement>;

  features: Feature[] = [
    {
      icon: 'psychology',
      title: 'AI Fraud Detection',
      description:
        'Every transaction is scored in real time by an AI risk model that explains its own reasoning.',
    },
    {
      icon: 'lock',
      title: 'Secure Payments',
      description: 'Bank-grade authentication and encrypted transfers keep every payment protected.',
    },
    {
      icon: 'notifications_active',
      title: 'Real-time Notifications',
      description: 'Instant alerts for transactions, payments, and fraud reviews the moment they happen.',
    },
    {
      icon: 'insights',
      title: 'Smart Analytics',
      description: 'Monthly spending trends, credit utilization, and payment history at a glance.',
    },
    {
      icon: 'credit_card',
      title: 'Card Management',
      description: 'Issue, freeze, and monitor cards with full control over limits and statements.',
    },
    {
      icon: 'shield_person',
      title: 'Admin Access',
      description: 'Role-based administration with an auditable approval workflow for every admin.',
    },
  ];

  stats = signal<Stat[]>([
    { label: 'Transactions', target: 10, suffix: 'M+', value: 0 },
    { label: 'Fraud Detection Accuracy', target: 99.9, suffix: '%', value: 0 },
    { label: 'Customers', target: 500, suffix: 'K+', value: 0 },
    { label: 'Partner Banks', target: 150, suffix: '+', value: 0 },
  ]);

  steps: Step[] = [
    {
      icon: 'person_add',
      title: 'Create Account',
      description: 'Sign up in minutes with a secure, verified registration flow.',
    },
    {
      icon: 'add_card',
      title: 'Generate AI Credit Card',
      description: 'Instantly issue a virtual or physical card backed by AI risk monitoring.',
    },
    {
      icon: 'monitor_heart',
      title: 'Monitor Transactions Securely',
      description: 'Track every transaction with real-time fraud alerts and spending insights.',
    },
  ];

  testimonials: Testimonial[] = [
    {
      name: 'Priya Sharma',
      role: 'Small Business Owner',
      bank: 'Partner since 2023',
      quote:
        'The fraud detection caught a suspicious charge within seconds and blocked my card automatically. It genuinely feels like having a security team on call.',
      rating: 5,
    },
    {
      name: 'Arjun Mehta',
      role: 'Freelance Consultant',
      bank: 'Partner since 2022',
      quote:
        'Spending analytics changed how I manage cash flow. The monthly breakdown is the clearest I have used across any banking app.',
      rating: 5,
    },
    {
      name: 'Sana Iqbal',
      role: 'Product Manager',
      bank: 'Partner since 2024',
      quote:
        'Card management with instant freeze and statement downloads saved me during a lost-card scare. Support and UX both feel premium.',
      rating: 4,
    },
  ];

  activeTestimonial = signal(0);

  faqs = signal<Faq[]>([
    {
      question: 'How does AI fraud detection work?',
      answer:
        'Every transaction is scored against a risk model that considers merchant, location, amount, and behavioral patterns. High-risk transactions are flagged for review with an AI-generated explanation.',
      open: true,
    },
    {
      question: 'Is my data encrypted?',
      answer:
        'Yes. All traffic is encrypted in transit, credentials are hashed, and card details are never exposed in plain text across the platform.',
      open: false,
    },
    {
      question: 'Can I request administrator access?',
      answer:
        'Any customer can request admin access from their account. Requests are reviewed and approved by an existing administrator before any elevated permission is granted.',
      open: false,
    },
    {
      question: 'What happens if a transaction is flagged as fraud?',
      answer:
        'Flagged transactions pause pending review. An administrator approves or rejects the alert, and the cardholder is notified immediately either way.',
      open: false,
    },
  ]);

  private observer?: IntersectionObserver;
  private testimonialTimer?: ReturnType<typeof setInterval>;
  private countersAnimated = false;

  ngAfterViewInit(): void {
    this.observer = new IntersectionObserver(
      (entries) => {
        for (const entry of entries) {
          if (entry.isIntersecting) {
            entry.target.classList.add('in-view');

            if (entry.target === this.statsSection?.nativeElement) {
              this.animateCounters();
            }
          }
        }
      },
      { threshold: 0.2 },
    );

    document.querySelectorAll('.reveal').forEach((el) => this.observer?.observe(el));

    if (this.statsSection) {
      this.observer.observe(this.statsSection.nativeElement);
    }

    this.testimonialTimer = setInterval(() => this.nextTestimonial(), 6000);
  }

  ngOnDestroy(): void {
    this.observer?.disconnect();

    if (this.testimonialTimer) {
      clearInterval(this.testimonialTimer);
    }
  }

  scrollToPreview(): void {
    document.getElementById('dashboard-preview')?.scrollIntoView({ behavior: 'smooth' });
  }

  nextTestimonial(): void {
    this.activeTestimonial.update((i) => (i + 1) % this.testimonials.length);
  }

  prevTestimonial(): void {
    this.activeTestimonial.update((i) => (i - 1 + this.testimonials.length) % this.testimonials.length);
  }

  setTestimonial(index: number): void {
    this.activeTestimonial.set(index);
  }

  toggleFaq(index: number): void {
    this.faqs.update((list) => list.map((f, i) => (i === index ? { ...f, open: !f.open } : f)));
  }

  private animateCounters(): void {
    if (this.countersAnimated) {
      return;
    }

    this.countersAnimated = true;

    const duration = 1600;
    const start = performance.now();

    const tick = (now: number) => {
      const progress = Math.min((now - start) / duration, 1);
      const eased = 1 - Math.pow(1 - progress, 3);

      this.stats.update((list) =>
        list.map((stat) => ({
          ...stat,
          value: Math.round(stat.target * eased * 10) / 10,
        })),
      );

      if (progress < 1) {
        requestAnimationFrame(tick);
      }
    };

    requestAnimationFrame(tick);
  }
}

import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  private readonly formBuilder = inject(FormBuilder);
  private readonly router = inject(Router);

  readonly submitted = signal(false);
  readonly loginMessage = signal('');

  readonly loginForm = this.formBuilder.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
  });

  submit(): void {
    this.submitted.set(true);
    this.loginMessage.set('');

    if (this.loginForm.invalid) {
      this.loginMessage.set('Veuillez saisir un email valide et un mot de passe de 6 caractères minimum.');
      return;
    }

    this.loginMessage.set('Connexion réussie. Redirection...');
    window.setTimeout(() => {
      void this.router.navigate(['/']);
    }, 500);
  }
}

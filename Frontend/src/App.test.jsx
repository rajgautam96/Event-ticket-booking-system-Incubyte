import { describe, it, expect, beforeEach, afterEach } from 'vitest';
import { render, screen, cleanup } from '@testing-library/react';
import App from './App';

describe('App Component', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  afterEach(() => {
    cleanup();
  });

  it('redirects unauthenticated users to the Login page', () => {
    render(<App />);

    expect(screen.getByText(/EventPass/i)).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: /Welcome Back/i })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Sign In/i })).toBeInTheDocument();
  });

  it('renders navigation links for Login and Register when logged out', () => {
    render(<App />);

    expect(screen.getByRole('link', { name: /Login/i })).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: /Register/i }).length).toBeGreaterThan(0);
  });
});

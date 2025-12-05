import React from 'react';
import { render, screen } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import App from './App';

test('renders navigation', () => {
  render(
    <BrowserRouter>
      <App />
    </BrowserRouter>
  );
  const dashboardLink = screen.getByText(/dashboard/i);
  expect(dashboardLink).toBeInTheDocument();
});

test('renders positions link', () => {
  render(
    <BrowserRouter>
      <App />
    </BrowserRouter>
  );
  const positionsLink = screen.getByText(/your positions/i);
  expect(positionsLink).toBeInTheDocument();
});

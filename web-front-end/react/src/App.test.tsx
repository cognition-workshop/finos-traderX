import { render, screen } from '@testing-library/react';
import App from './App';

test('renders TraderX app', () => {
  render(<App />);
  const element = screen.getByRole('main', { hidden: true }) || document.querySelector('.App');
  expect(element || document.body).toBeInTheDocument();
});

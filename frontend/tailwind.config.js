/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        canvas: '#F8FAFC',
        surface: '#FFFFFF',
        subtle: '#F1F5F9',
        'text-primary': '#0F172A',
        'text-secondary': '#475569',
        'text-muted': '#94A3B8',
        'accent-primary': '#4F46E5',
        'accent-hover': '#4338CA',
        'accent-subtle': '#EEF2FF',
        border: '#E2E8F0',
        'border-hover': '#CBD5E1',
      },
      borderRadius: {
        card: '12px',
      },
    },
  },
  plugins: [],
}

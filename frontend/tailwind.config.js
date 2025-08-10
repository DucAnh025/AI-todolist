/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        'main-bg': '#0D0D0D',
        'sidebar-bg': '#171717', 
        'card-bg': '#212121',
        'primary-text': '#F5F5F5',
        'secondary-text': '#A3A3A3',
        'border-color': '#262626',
        'accent': '#3B82F6',
        'accent-hover': '#2563EB',
        'interactive-subtle': '#383838',
      },
      fontFamily: {
        'sans': ['Inter', 'sans-serif'],
      },
    },
  },
  plugins: [],
}
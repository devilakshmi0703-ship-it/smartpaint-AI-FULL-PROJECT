/** @type {import('tailwindcss').Config} */
export default {
  darkMode: 'class',
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        brand: {
          DEFAULT: '#1A237E',
          dark: '#000051',
          light: '#3949AB',
          soft: '#E8EAF6',
          accent: '#FF4081',
        },
        surface: {
          light: '#F4F6FC',
          dark: '#0F1117',
          cardDark: '#1E222E',
          panelDark: '#181B24',
          strokeLight: '#E0E4F0',
          strokeDark: '#2D3344',
        },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'Segoe UI', 'Roboto', 'sans-serif'],
      },
    },
  },
  plugins: [],
};

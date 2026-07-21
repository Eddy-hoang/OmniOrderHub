/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: '#003fb1',
          container: '#1a56db',
          fixed: '#dbe1ff',
        },
        secondary: {
          DEFAULT: '#006591',
          container: '#39b8fd',
        },
        background: '#faf8ff',
        surface: {
          DEFAULT: '#faf8ff',
          'container-lowest': '#ffffff',
          'container-low': '#f3f3fe',
          container: '#ededf8',
        },
        outline: {
          DEFAULT: '#737686',
          variant: '#c3c5d7',
        },
        error: {
          DEFAULT: '#ba1a1a',
          container: '#ffdad6',
        }
      },
      fontFamily: {
        sans: ['Inter', 'sans-serif'],
      },
      fontSize: {
        'display-lg': ['30px', { lineHeight: '38px', fontWeight: '700' }],
        'headline-md': ['24px', { lineHeight: '32px', fontWeight: '600' }],
        'body-lg': ['16px', { lineHeight: '24px', fontWeight: '400' }],
        'body-md': ['14px', { lineHeight: '20px', fontWeight: '400' }],
        'body-sm': ['13px', { lineHeight: '18px', fontWeight: '400' }],
        'label-md': ['12px', { lineHeight: '16px', fontWeight: '600' }],
        'mono-label': ['12px', { lineHeight: '16px', fontWeight: '500' }],
      },
      borderRadius: {
        lg: '8px',
      }
    },
  },
  plugins: [],
}

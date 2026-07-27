/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{ts,tsx}"],
  theme: {
    extend: {
      colors: {
        academy: {
          navy: "#12315f",
          blue: "#2563eb",
          sky: "#dbeafe",
          line: "#d7dde8",
          panel: "#f7f9fc",
        },
      },
    },
  },
  plugins: [],
};

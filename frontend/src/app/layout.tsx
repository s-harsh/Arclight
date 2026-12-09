import type { Metadata } from 'next';
import { Inter } from 'next/font/google';
import './globals.css';

const inter = Inter({ subsets: ['latin'], variable: '--font-inter', display: 'swap' });

export const metadata: Metadata = {
  title: 'ArchitectAI — System Design Interview Practice',
  description: 'Practice system design interviews on a whiteboard with an AI interviewer that asks real follow-up questions and scores your design.',
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en" className={inter.variable}>
      <body className="min-h-screen bg-slate-950 bg-grid-fade font-sans text-slate-100 antialiased">
        {children}
      </body>
    </html>
  );
}

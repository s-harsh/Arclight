'use client';

import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import { Boxes, LogOut } from 'lucide-react';
import { clearToken } from '@/lib/auth';
import Button from '@/components/ui/Button';

export default function Header({ showLogout = true }: { showLogout?: boolean }) {
  const router = useRouter();

  function handleLogout() {
    clearToken();
    router.replace('/login');
  }

  return (
    <header className="sticky top-0 z-20 border-b border-slate-800/80 bg-slate-950/80 backdrop-blur-md">
      <div className="mx-auto flex max-w-4xl items-center justify-between px-6 py-4">
        <Link href="/dashboard" className="group flex items-center gap-2.5">
          <motion.div
            whileHover={{ rotate: 8, scale: 1.05 }}
            className="flex h-8 w-8 items-center justify-center rounded-lg bg-gradient-to-br from-brand-500 to-brand-700 shadow-glow"
          >
            <Boxes className="h-4.5 w-4.5 text-white" strokeWidth={2.25} />
          </motion.div>
          <div className="leading-tight">
            <p className="text-sm font-semibold tracking-tight text-white">ArchitectAI</p>
            <p className="text-[11px] text-slate-500">System Design Practice</p>
          </div>
        </Link>
        {showLogout && (
          <Button variant="ghost" size="sm" onClick={handleLogout}>
            <LogOut className="h-3.5 w-3.5" />
            Log out
          </Button>
        )}
      </div>
    </header>
  );
}

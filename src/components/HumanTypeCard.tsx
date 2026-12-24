import type { ReactNode } from 'react';

interface HumanTypeCardProps {
  children: ReactNode;
  className?: string;
}

/** The app's standard bordered surface used for every grouped block of content. */
export function HumanTypeCard({ children, className = '' }: HumanTypeCardProps) {
  return (
    <div
      className={`w-full rounded-2xl bg-surface-container-low border border-outline-variant overflow-hidden ${className}`}
    >
      {children}
    </div>
  );
}

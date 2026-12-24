interface SectionHeaderProps {
  text: string;
  className?: string;
}

export function SectionHeader({ text, className = '' }: SectionHeaderProps) {
  return (
    <h2 className={`text-sm font-medium leading-5 text-primary px-1 ${className}`}>
      {text}
    </h2>
  );
}

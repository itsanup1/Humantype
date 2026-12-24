import type { ReactNode } from 'react';

interface SettingsItemProps {
  title: string;
  summary: string;
  enabled?: boolean;
  onClick?: () => void;
  leadingIcon?: ReactNode;
  trailingContent?: ReactNode;
  className?: string;
}

/**
 * A single row used on the Settings screen and the Home screen's settings entry.
 * Rows with no `onClick` are informational. Rows with `enabled = false` are shown
 * dimmed and marked disabled for assistive technologies.
 */
export function SettingsItem({
  title,
  summary,
  enabled = true,
  onClick,
  leadingIcon,
  trailingContent,
  className = '',
}: SettingsItemProps) {
  const content = (
    <>
      {leadingIcon && (
        <span className="shrink-0 w-6 h-6 flex items-center justify-center text-on-surface-variant">
          {leadingIcon}
        </span>
      )}
      <span className="flex-1 min-w-0 flex flex-col">
        <span className="text-base leading-6 font-normal text-on-surface">
          {title}
        </span>
        <span className="text-sm leading-5 text-on-surface-variant">
          {summary}
        </span>
      </span>
      {trailingContent && (
        <span className="shrink-0 flex items-center justify-center text-on-surface-variant">
          {trailingContent}
        </span>
      )}
    </>
  );

  const baseClassName = `w-full px-4 py-3.5 flex items-center gap-4 text-left ${
    enabled ? 'opacity-100' : 'opacity-50'
  } ${className}`;

  if (onClick && enabled) {
    return (
      <button
        type="button"
        onClick={onClick}
        className={`${baseClassName} hover:bg-on-surface/5 active:bg-on-surface/10 focus-visible:outline-2 focus-visible:outline-offset-[-2px] focus-visible:outline-primary cursor-pointer`}
      >
        {content}
      </button>
    );
  }

  return (
    <div
      className={baseClassName}
      aria-disabled={!enabled ? true : undefined}
    >
      {content}
    </div>
  );
}

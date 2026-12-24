import { ArrowBackIcon } from './Icons';
import { Strings } from '../strings';

interface HumanTypeTopBarProps {
  title: string;
  onNavigateBack: () => void;
}

/** Top bar with a back arrow, shared by every secondary screen. */
export function HumanTypeTopBar({ title, onNavigateBack }: HumanTypeTopBarProps) {
  return (
    <header className="sticky top-0 z-10 w-full bg-background">
      <div className="max-w-2xl mx-auto h-16 px-1 flex items-center gap-1">
        <button
          type="button"
          onClick={onNavigateBack}
          aria-label={Strings.navBack}
          className="w-12 h-12 rounded-full flex items-center justify-center text-on-surface hover:bg-on-surface/8 active:bg-on-surface/12 focus-visible:outline-2 focus-visible:outline-offset-[-2px] focus-visible:outline-primary cursor-pointer"
        >
          <ArrowBackIcon className="w-6 h-6" />
        </button>
        <h1 className="text-[22px] leading-7 font-semibold text-on-surface truncate">
          {title}
        </h1>
      </div>
    </header>
  );
}

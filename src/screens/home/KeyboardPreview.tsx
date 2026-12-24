import { HumanTypeCard } from '../../components/HumanTypeCard';
import { Strings } from '../../strings';

const LETTER_ROWS = ['QWERTYUIOP', 'ASDFGHJKL', 'ZXCVBNM'] as const;

/**
 * A static, non-interactive picture of a keyboard layout.
 * It has no click handlers and never produces text.
 */
export function KeyboardPreview() {
  return (
    <HumanTypeCard>
      <div className="p-4 flex flex-col gap-3">
        <h2 className="text-base leading-6 font-semibold text-on-surface">
          {Strings.homePreviewTitle}
        </h2>

        <div
          role="img"
          aria-label={Strings.homePreviewDescription}
          className="w-full rounded-2xl bg-surface-container-high p-2 flex flex-col gap-1.5 select-none"
        >
          {LETTER_ROWS.map((letters) => (
            <KeyRow key={letters} letters={letters} />
          ))}
          <SpaceRow />
        </div>

        <p className="text-xs leading-4 text-on-surface-variant">
          {Strings.homePreviewCaption}
        </p>
      </div>
    </HumanTypeCard>
  );
}

function KeyRow({ letters }: { letters: string }) {
  // Every row spans 10 key-widths so the rows line up like a real keyboard.
  const sideSpace = (10 - letters.length) / 2;

  return (
    <div className="w-full flex gap-1.5">
      {sideSpace > 0 && <div style={{ flex: sideSpace }} />}
      {letters.split('').map((letter) => (
        <Key key={letter} label={letter} />
      ))}
      {sideSpace > 0 && <div style={{ flex: sideSpace }} />}
    </div>
  );
}

function SpaceRow() {
  return (
    <div className="w-full flex gap-1.5">
      <div style={{ flex: 2 }} />
      <Key label="" flex={6} />
      <div style={{ flex: 2 }} />
    </div>
  );
}

function Key({ label, flex = 1 }: { label: string; flex?: number }) {
  return (
    <div
      style={{ flex }}
      className="h-10 rounded-lg bg-surface-container-lowest flex items-center justify-center text-sm font-medium text-on-surface"
    >
      {label}
    </div>
  );
}

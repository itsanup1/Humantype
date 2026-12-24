import { useId } from 'react';
import { HumanTypeCard } from '../../components/HumanTypeCard';
import { SettingsItem } from '../../components/SettingsItem';
import {
  ChevronRightIcon,
  KeyboardGlyph,
  PlayArrowIcon,
  SettingsIcon,
} from '../../components/Icons';
import { Strings } from '../../strings';
import { KeyboardStatusCard } from './KeyboardStatusCard';
import { KeyboardPreview } from './KeyboardPreview';

interface HomeScreenProps {
  text: string;
  onTextChange: (value: string) => void;
  onOpenSettings: () => void;
}

export function HomeScreen({
  text,
  onTextChange,
  onOpenSettings,
}: HomeScreenProps) {
  return (
    <main className="min-h-screen w-full bg-background">
      <div className="max-w-2xl mx-auto px-5 py-4 flex flex-col gap-5">
        <BrandHeader />

        <p className="text-base leading-6 text-on-surface-variant">
          {Strings.homeDescription}
        </p>

        <KeyboardStatusCard />

        <KeyboardPreview />

        <TextEditorSection text={text} onTextChange={onTextChange} />

        <StartTypingButton />

        <SettingsEntry onClick={onOpenSettings} />
      </div>
    </main>
  );
}

function BrandHeader() {
  return (
    <header className="w-full flex items-center gap-3.5">
      <div className="w-[52px] h-[52px] rounded-2xl bg-primary-container text-on-primary-container flex items-center justify-center shrink-0">
        <KeyboardGlyph className="w-[30px] h-[30px]" />
      </div>
      <h1 className="text-[28px] leading-9 font-semibold text-on-background">
        {Strings.appName}
      </h1>
    </header>
  );
}

function TextEditorSection({
  text,
  onTextChange,
}: {
  text: string;
  onTextChange: (value: string) => void;
}) {
  const textareaId = useId();
  const hintId = useId();

  return (
    <section className="flex flex-col gap-2">
      <h2 className="text-base leading-6 font-semibold text-on-background">
        {Strings.homeEditorTitle}
      </h2>
      <div className="flex flex-col gap-1">
        <div className="relative pt-2">
          <label
            htmlFor={textareaId}
            className="absolute top-0 left-3 px-1 bg-background text-xs leading-4 text-on-surface-variant"
          >
            {Strings.homeEditorLabel}
          </label>
          <textarea
            id={textareaId}
            aria-describedby={hintId}
            value={text}
            onChange={(e) => onTextChange(e.target.value)}
            placeholder={Strings.homeEditorPlaceholder}
            rows={5}
            className="w-full min-h-[160px] rounded-2xl border border-outline bg-transparent px-4 py-3.5 text-base leading-6 text-on-surface placeholder:text-on-surface-variant/75 resize-y focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary"
          />
        </div>
        <p
          id={hintId}
          className="text-xs leading-4 text-on-surface-variant px-4"
        >
          {Strings.homeEditorHint}
        </p>
      </div>
    </section>
  );
}

/**
 * Deliberately disabled: typing is not implemented in Stage 1, so this button
 * does nothing and cannot be pressed.
 */
function StartTypingButton() {
  return (
    <div className="w-full flex flex-col gap-2">
      <button
        type="button"
        disabled
        className="w-full h-[52px] rounded-full flex items-center justify-center gap-2 text-sm font-medium bg-on-surface/12 text-on-surface/38 cursor-not-allowed"
      >
        <PlayArrowIcon className="w-5 h-5" />
        <span>{Strings.homeStartTyping}</span>
      </button>
      <p className="text-xs leading-4 text-on-surface-variant px-1">
        {Strings.homeStartTypingHint}
      </p>
    </div>
  );
}

function SettingsEntry({ onClick }: { onClick: () => void }) {
  return (
    <HumanTypeCard>
      <SettingsItem
        title={Strings.homeSettingsTitle}
        summary={Strings.homeSettingsSummary}
        onClick={onClick}
        leadingIcon={<SettingsIcon className="w-6 h-6" />}
        trailingContent={<ChevronRightIcon className="w-6 h-6" />}
      />
    </HumanTypeCard>
  );
}

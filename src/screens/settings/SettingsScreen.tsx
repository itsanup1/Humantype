import { HumanTypeCard } from '../../components/HumanTypeCard';
import { HumanTypeTopBar } from '../../components/HumanTypeTopBar';
import { SectionHeader } from '../../components/SectionHeader';
import { SettingsItem } from '../../components/SettingsItem';
import { ChevronRightIcon, InfoIcon } from '../../components/Icons';
import { APP_INFO } from '../../core/appInfo';
import { Strings } from '../../strings';

interface SettingsScreenProps {
  onNavigateBack: () => void;
  onOpenAbout: () => void;
}

export function SettingsScreen({
  onNavigateBack,
  onOpenAbout,
}: SettingsScreenProps) {
  return (
    <div className="min-h-screen w-full bg-background flex flex-col">
      <HumanTypeTopBar
        title={Strings.settingsTitle}
        onNavigateBack={onNavigateBack}
      />

      <main className="w-full max-w-2xl mx-auto px-5 py-2 flex flex-col gap-2">
        <SectionHeader text={Strings.settingsSectionKeyboard} />
        <HumanTypeCard>
          {/* Disabled: there is no keyboard to enable yet. */}
          <SettingsItem
            title={Strings.settingsEnableKeyboardTitle}
            summary={Strings.settingsEnableKeyboardSummary}
            enabled={false}
          />
        </HumanTypeCard>

        <SectionHeader
          text={Strings.settingsSectionAppearance}
          className="pt-3"
        />
        <HumanTypeCard>
          <SettingsItem
            title={Strings.settingsThemeTitle}
            summary={Strings.settingsThemeSummary}
          />
        </HumanTypeCard>

        <SectionHeader
          text={Strings.settingsSectionPrivacy}
          className="pt-3"
        />
        <HumanTypeCard>
          <SettingsItem
            title={Strings.settingsOfflineTitle}
            summary={Strings.settingsOfflineSummary}
          />
        </HumanTypeCard>

        <SectionHeader
          text={Strings.settingsSectionAbout}
          className="pt-3"
        />
        <HumanTypeCard>
          <SettingsItem
            title={Strings.settingsAboutTitle}
            summary={Strings.settingsAboutSummary(APP_INFO.versionName)}
            onClick={onOpenAbout}
            leadingIcon={<InfoIcon className="w-6 h-6" />}
            trailingContent={<ChevronRightIcon className="w-6 h-6" />}
          />
        </HumanTypeCard>
      </main>
    </div>
  );
}

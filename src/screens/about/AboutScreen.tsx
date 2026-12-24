import { HumanTypeCard } from '../../components/HumanTypeCard';
import { HumanTypeTopBar } from '../../components/HumanTypeTopBar';
import { KeyboardGlyph } from '../../components/Icons';
import {
  APP_INFO,
  getDeviceDescription,
  getDisplayVersion,
} from '../../core/appInfo';
import { Strings } from '../../strings';

interface AboutScreenProps {
  onNavigateBack: () => void;
}

export function AboutScreen({ onNavigateBack }: AboutScreenProps) {
  const displayVersion = getDisplayVersion(APP_INFO);
  const deviceDescription = getDeviceDescription();

  return (
    <div className="min-h-screen w-full bg-background flex flex-col">
      <HumanTypeTopBar
        title={Strings.aboutTitle}
        onNavigateBack={onNavigateBack}
      />

      <main className="w-full max-w-2xl mx-auto px-5 py-2 flex flex-col gap-5">
        <AboutHeader displayVersion={displayVersion} />

        <HumanTypeCard>
          <InfoRow label={Strings.aboutVersionLabel} value={APP_INFO.versionName} />
          <RowDivider />
          <InfoRow
            label={Strings.aboutBuildLabel}
            value={String(APP_INFO.versionCode)}
          />
          <RowDivider />
          <InfoRow label={Strings.aboutPackageLabel} value={APP_INFO.packageName} />
          <RowDivider />
          <InfoRow
            label={Strings.aboutMinSdkLabel}
            value={Strings.aboutApiValue(APP_INFO.minSdk)}
          />
          <RowDivider />
          <InfoRow
            label={Strings.aboutTargetSdkLabel}
            value={Strings.aboutApiValue(APP_INFO.targetSdk)}
          />
          <RowDivider />
          <InfoRow label={Strings.aboutDeviceLabel} value={deviceDescription} />
        </HumanTypeCard>

        <HumanTypeCard>
          <div className="p-4 flex flex-col gap-1.5">
            <h2 className="text-base leading-6 font-semibold text-on-surface">
              {Strings.aboutStageTitle}
            </h2>
            <p className="text-sm leading-5 text-on-surface-variant">
              {Strings.aboutStageBody}
            </p>
          </div>
        </HumanTypeCard>

        <p className="text-sm leading-5 text-on-surface-variant px-1 pb-4">
          {Strings.aboutPrivacyBody}
        </p>
      </main>
    </div>
  );
}

function AboutHeader({ displayVersion }: { displayVersion: string }) {
  return (
    <div className="w-full pt-2 flex flex-col items-center gap-1.5 text-center">
      <div className="w-20 h-20 rounded-3xl bg-primary-container text-on-primary-container flex items-center justify-center">
        <KeyboardGlyph className="w-[46px] h-[46px]" />
      </div>
      <h1 className="text-[28px] leading-9 font-semibold text-on-background pt-2">
        {Strings.appName}
      </h1>
      <p className="text-sm leading-5 text-on-surface-variant">
        {Strings.settingsAboutSummary(displayVersion)}
      </p>
    </div>
  );
}

function InfoRow({ label, value }: { label: string; value: string }) {
  return (
    <div className="px-4 py-3 flex flex-col gap-0.5">
      <span className="text-xs leading-4 font-medium text-on-surface-variant">
        {label}
      </span>
      <span className="text-base leading-6 text-on-surface break-words tabular-nums">
        {value}
      </span>
    </div>
  );
}

function RowDivider() {
  return <hr className="mx-4 border-0 border-t border-outline-variant" />;
}

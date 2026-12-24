/**
 * Copy mirrored directly from app/src/main/res/values/strings.xml.
 */
export const Strings = {
  appName: 'HumanType',
  navBack: 'Back',

  // Home
  homeDescription:
    'HumanType is an offline keyboard that will insert your text into other apps one character at a time, the way a person types.',
  homeStatusTitle: 'Keyboard status',
  homeStatusValue: 'Not enabled yet',
  homeStatusDetail: 'The HumanType keyboard is not part of this version yet.',
  homePreviewTitle: 'Keyboard preview',
  homePreviewCaption: 'Placeholder only. These keys are not interactive.',
  homePreviewDescription: 'Placeholder keyboard preview. Not interactive.',
  homeEditorTitle: 'Text to type',
  homeEditorLabel: 'Your text',
  homeEditorPlaceholder: 'Paste or write text here…',
  homeEditorHint: 'This text is not saved or sent anywhere yet.',
  homeStartTyping: 'Start Typing',
  homeStartTypingHint: 'Unavailable until the keyboard is implemented.',
  homeSettingsTitle: 'Settings',
  homeSettingsSummary: 'Appearance, privacy and app information',

  // Settings
  settingsTitle: 'Settings',
  settingsSectionKeyboard: 'Keyboard',
  settingsEnableKeyboardTitle: 'Enable HumanType keyboard',
  settingsEnableKeyboardSummary: 'Not available yet',
  settingsSectionAppearance: 'Appearance',
  settingsThemeTitle: 'Theme',
  settingsThemeSummary: "Follows your device's light or dark setting",
  settingsSectionPrivacy: 'Privacy',
  settingsOfflineTitle: 'Offline by design',
  settingsOfflineSummary: 'No permissions, no network access, no ads and no analytics',
  settingsSectionAbout: 'About',
  settingsAboutTitle: 'About HumanType',
  settingsAboutSummary: (version: string) => `Version ${version}`,

  // About
  aboutTitle: 'About',
  aboutVersionLabel: 'Version',
  aboutBuildLabel: 'Build number',
  aboutPackageLabel: 'Package name',
  aboutMinSdkLabel: 'Minimum Android version',
  aboutTargetSdkLabel: 'Target Android version',
  aboutDeviceLabel: 'This device',
  aboutApiValue: (api: number) => `API level ${api}`,
  aboutStageTitle: 'Stage 1 foundation build',
  aboutStageBody:
    'This build contains the app shell only: navigation, theming and placeholder screens. The keyboard itself has not been implemented yet.',
  aboutPrivacyBody:
    'HumanType works fully offline. It requests no permissions and includes no advertising or analytics.',
} as const;

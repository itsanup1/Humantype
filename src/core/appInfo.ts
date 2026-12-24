/**
 * Read-only facts about the app, matching the original Android build configuration.
 */
export interface AppInfo {
  readonly versionName: string;
  readonly versionCode: number;
  readonly packageName: string;
  readonly minSdk: number;
  readonly targetSdk: number;
}

export const UNKNOWN_VERSION = 'Unknown';

/** Pure formatting helper matching AppInfo.formatVersion in Kotlin. */
export function formatVersion(
  versionName: string | null | undefined,
  versionCode: number | null | undefined,
): string {
  const name = versionName && versionName.trim().length > 0 ? versionName : UNKNOWN_VERSION;
  return versionCode == null ? name : `${name} (${versionCode})`;
}

/** Human-readable version, e.g. `0.1.0 (1)`. */
export function getDisplayVersion(info: AppInfo): string {
  return formatVersion(info.versionName, info.versionCode);
}

export const APP_INFO: AppInfo = {
  versionName: '0.1.0',
  versionCode: 1,
  packageName: 'com.humantype.keyboard',
  minSdk: 26,
  targetSdk: 37,
};

/** Returns a concise description of the current browser/device runtime. */
export function getDeviceDescription(): string {
  if (typeof navigator === 'undefined') {
    return 'Web browser';
  }
  const nav = navigator as Navigator & {
    userAgentData?: {
      platform?: string;
    };
  };
  const platform = nav.userAgentData?.platform || navigator.platform || 'Web';
  return `${platform} (Web browser)`;
}

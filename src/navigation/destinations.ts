/**
 * Every screen reachable through navigation. Matches Destination.kt.
 */
export type DestinationRoute = 'home' | 'settings' | 'about';

export const Destination = {
  Home: 'home' as const,
  Settings: 'settings' as const,
  About: 'about' as const,
  startDestination: 'home' as const,
  all: ['home', 'settings', 'about'] as const satisfies readonly DestinationRoute[],
};

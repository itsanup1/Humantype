import { useEffect, useRef, useState } from 'react';
import { Destination, type DestinationRoute } from './navigation/destinations';
import { HomeScreen } from './screens/home/HomeScreen';
import { SettingsScreen } from './screens/settings/SettingsScreen';
import { AboutScreen } from './screens/about/AboutScreen';

function routeFromHash(): DestinationRoute {
  const raw = window.location.hash.replace(/^#\/?/, '');
  if (raw === Destination.Settings) return Destination.Settings;
  if (raw === Destination.About) return Destination.About;
  return Destination.Home;
}

export default function App() {
  const [route, setRoute] = useState<DestinationRoute>(() => routeFromHash());
  // Held only in memory, matching Android's rememberSaveable behavior. Nothing is persisted.
  const [editorText, setEditorText] = useState('');
  const historyDepthRef = useRef(0);

  useEffect(() => {
    const handleHashChange = () => {
      setRoute(routeFromHash());
      window.scrollTo(0, 0);
    };
    window.addEventListener('hashchange', handleHashChange);
    return () => window.removeEventListener('hashchange', handleHashChange);
  }, []);

  const navigateTo = (destination: DestinationRoute) => {
    if (destination === route) return;
    historyDepthRef.current += 1;
    window.location.hash = destination === Destination.Home ? '' : `#/${destination}`;
    setRoute(destination);
    window.scrollTo(0, 0);
  };

  const navigateBack = (fallback: DestinationRoute) => {
    if (historyDepthRef.current > 0) {
      historyDepthRef.current -= 1;
      window.history.back();
    } else {
      window.location.hash = fallback === Destination.Home ? '' : `#/${fallback}`;
      setRoute(fallback);
      window.scrollTo(0, 0);
    }
  };

  if (route === Destination.Settings) {
    return (
      <SettingsScreen
        onNavigateBack={() => navigateBack(Destination.Home)}
        onOpenAbout={() => navigateTo(Destination.About)}
      />
    );
  }

  if (route === Destination.About) {
    return (
      <AboutScreen onNavigateBack={() => navigateBack(Destination.Settings)} />
    );
  }

  return (
    <HomeScreen
      text={editorText}
      onTextChange={setEditorText}
      onOpenSettings={() => navigateTo(Destination.Settings)}
    />
  );
}

import React, { useEffect, useState } from 'react';
import HomePage from './pages/HomePage.jsx';
import RoomPage from './pages/RoomPage.jsx';
import Header from './components/Header.jsx';

function parseRoute(pathname) {
  const match = pathname.match(/^\/r\/([A-Za-z0-9_-]+)\/?$/);
  if (match) {
    return { view: 'room', roomId: match[1] };
  }
  return { view: 'home', roomId: null };
}

export default function App() {
  const [route, setRoute] = useState(() => parseRoute(window.location.pathname));

  useEffect(() => {
    const onPopState = () => setRoute(parseRoute(window.location.pathname));
    window.addEventListener('popstate', onPopState);
    return () => window.removeEventListener('popstate', onPopState);
  }, []);

  const navigate = (path) => {
    window.history.pushState({}, '', path);
    setRoute(parseRoute(path));
  };

  return (
    <div className="app-shell">
      <Header onHome={() => navigate('/')} />
      <main className="main-content">
        {route.view === 'room' ? (
          <RoomPage roomId={route.roomId} onHome={() => navigate('/')} />
        ) : (
          <HomePage onRoomCreated={(id) => navigate(`/r/${id}`)} />
        )}
      </main>
      <footer className="footer">
        <span>ShareKari — No login required. Links expire automatically.</span>
      </footer>
    </div>
  );
}

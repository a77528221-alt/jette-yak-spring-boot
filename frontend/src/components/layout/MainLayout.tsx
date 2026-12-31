import { useState } from 'react';
import Navbar from './Navbar.tsx';
import Sidebar from './Sidebar.tsx';
import './MainLayout.css';
import type { ReactNode } from 'react';
import type { User } from '../../types/api.ts';

interface MainLayoutProps {
  children: ReactNode;
  isLoggedIn: boolean;
  user: User | null;
  onLogout: () => void;
}

export default function MainLayout({
  children,
  isLoggedIn,
  user,
  onLogout
}: MainLayoutProps) {
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);

  const toggleSidebar = () => {
    setIsSidebarOpen((prev) => !prev);
  };

  const closeSidebar = () => {
    setIsSidebarOpen(false);
  };

  return (
    <div className="main-layout-root">
      {/* 글로벌 상단 내비게이션 바 */}
      <Navbar
        onToggleSidebar={toggleSidebar}
        isSidebarOpen={isSidebarOpen}
        isLoggedIn={isLoggedIn}
        user={user}
        onLogout={onLogout}
      />

      {/* 글로벌 사이드바 드로어 */}
      <Sidebar
        isOpen={isSidebarOpen}
        onClose={closeSidebar}
        isLoggedIn={isLoggedIn}
        user={user}
        onLogout={onLogout}
      />

      {/* 메인 페이지 콘텐츠 래퍼 */}
      <main className="main-layout-content">
        <div className="main-content-container">
          {children}
        </div>
      </main>
    </div>
  );
}

import { useState, useEffect } from 'react';
import { Link, useLocation, NavLink } from 'react-router-dom';
import { useAuth } from '../../store/authStore';
import { Menu, X, ChevronDown, Code, Trophy, BookOpen, LogOut, User, LayoutDashboard, Settings, Shield, PenTool, Crown } from 'lucide-react';
import { clsx } from 'clsx';

interface NavItemDef {
  label: string;
  href: string;
  icon: React.ComponentType<{ className?: string }>;
  hasDropdown?: boolean;
  dropdownItems?: { label: string; href: string }[];
}

function getNavItems(roles: string[]): NavItemDef[] {
  const isAuthor = roles.some(r => ['AUTHOR', 'ADMIN', 'SUPERADMIN'].includes(r));
  const isAdmin = roles.some(r => ['ADMIN', 'SUPERADMIN'].includes(r));
  const isSuperadmin = roles.includes('SUPERADMIN');

  const items: NavItemDef[] = [
    { label: 'Learn', href: '/tracks', icon: BookOpen, hasDropdown: true, dropdownItems: [
      { label: 'Learning Tracks', href: '/tracks' },
      { label: 'Problem Catalog', href: '/problems' },
    ]},
    { label: 'Contests', href: '/contests', icon: Trophy },
    { label: 'Problems', href: '/problems', icon: Code },
  ];

  if (isAuthor) {
    items.push({ label: 'Author', href: '/author', icon: PenTool });
  }

  if (isAdmin) {
    items.push({ label: 'Admin', href: '/admin', icon: Shield });
  }

  if (isSuperadmin) {
    items.push({ label: 'Super Admin', href: '/superadmin', icon: Crown });
  }

  return items;
}

export function Header() {
  const { isAuthenticated, user, logout } = useAuth();
  const location = useLocation();
  const [isScrolled, setIsScrolled] = useState(false);
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false);
  const [activeDropdown, setActiveDropdown] = useState<string | null>(null);

  useEffect(() => {
    const handleScroll = () => setIsScrolled(window.scrollY > 20);
    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, []);

  const handleLogout = () => {
    logout();
    setIsMobileMenuOpen(false);
  };

  return (
    <header
      className={clsx(
        'fixed top-0 left-0 right-0 z-50 transition-all duration-normal',
        isScrolled
          ? 'bg-white/95 backdrop-blur-md shadow-card border-b border-surface-200'
          : 'bg-transparent'
      )}
    >
      <nav className="container-main" aria-label="Main navigation">
        <div className="flex h-16 lg:h-18 items-center justify-between">
          {/* Logo */}
          <Link to="/" className="flex items-center gap-2 shrink-0" aria-label="Sodak Platform Home">
            <div className="w-9 h-9 rounded-lg bg-gradient-to-br from-brand-600 to-brand-500 flex items-center justify-center">
              <Code className="w-5 h-5 text-white" strokeWidth={2.5} />
            </div>
            <span className="font-display font-bold text-heading-lg text-surface-900 hidden sm:block">
              Sodak
            </span>
          </Link>

          {/* Desktop Navigation — only show when logged in */}
          {isAuthenticated && (
            <div className="hidden lg:flex lg:items-center lg:gap-1">
              {getNavItems(user?.roles || []).map((item) => (
                <NavItem
                  key={item.label}
                  item={item}
                  isActive={location.pathname.startsWith(item.href)}
                  activeDropdown={activeDropdown}
                  setActiveDropdown={setActiveDropdown}
                />
              ))}
            </div>
          )}

          {/* Desktop Actions */}
          <div className="hidden lg:flex lg:items-center lg:gap-3">
            {isAuthenticated ? (
              <div className="flex items-center gap-2">
                <NavLink
                  to="/dashboard"
                  className={clsx(
                    'btn btn-ghost px-3 py-2',
                    location.pathname === '/dashboard' && 'bg-brand-50 text-brand-700'
                  )}
                >
                  <LayoutDashboard className="w-4 h-4" />
                  <span className="hidden sm:inline">Dashboard</span>
                </NavLink>
                <UserMenu user={user} onLogout={handleLogout} />
              </div>
            ) : (
              <div className="flex items-center gap-2">
                <NavLink to="/login" className="btn btn-ghost px-4 py-2">
                  Sign In
                </NavLink>
                <NavLink to="/register" className="btn btn-primary px-5 py-2">
                  Get Started
                </NavLink>
              </div>
            )}
          </div>

          {/* Mobile Menu Button */}
          <button
            className="lg:hidden btn btn-ghost p-2"
            onClick={() => setIsMobileMenuOpen(!isMobileMenuOpen)}
            aria-expanded={isMobileMenuOpen}
            aria-label={isMobileMenuOpen ? 'Close menu' : 'Open menu'}
          >
            {isMobileMenuOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
          </button>
        </div>

        {/* Mobile Menu */}
        {isMobileMenuOpen && (
          <div className="lg:hidden py-4 border-t border-surface-200 animate-slide-down">
            <div className="flex flex-col gap-4">
              {isAuthenticated && getNavItems(user?.roles || []).map((item) => (
                <MobileNavItem
                  key={item.label}
                  item={item}
                  isActive={location.pathname.startsWith(item.href)}
                  activeDropdown={activeDropdown}
                  setActiveDropdown={setActiveDropdown}
                />
              ))}
              <div className="pt-4 border-t border-surface-200 flex flex-col gap-3">
                {isAuthenticated ? (
                  <>
                    <NavLink
                      to="/dashboard"
                      className="btn btn-ghost justify-start"
                      onClick={() => setIsMobileMenuOpen(false)}
                    >
                      <LayoutDashboard className="w-5 h-5" />
                      Dashboard
                    </NavLink>
                    <UserMenu user={user} onLogout={handleLogout} mobile />
                  </>
                ) : (
                  <>
                    <NavLink
                      to="/login"
                      className="btn btn-outline justify-start"
                      onClick={() => setIsMobileMenuOpen(false)}
                    >
                      Sign In
                    </NavLink>
                    <NavLink
                      to="/register"
                      className="btn btn-primary justify-start"
                      onClick={() => setIsMobileMenuOpen(false)}
                    >
                      Get Started
                    </NavLink>
                  </>
                )}
              </div>
            </div>
          </div>
        )}
      </nav>
    </header>
  );
}

function NavItem({
  item,
  isActive,
  activeDropdown,
  setActiveDropdown,
}: {
  item: NavItemDef;
  isActive: boolean;
  activeDropdown: string | null;
  setActiveDropdown: (label: string | null) => void;
}) {
  const isOpen = activeDropdown === item.label;

  if (!item.hasDropdown) {
    return (
      <NavLink
        to={item.href}
        className={clsx(
          'px-3 py-2 rounded-lg text-body-sm font-medium transition-all duration-fast',
          isActive
            ? 'text-brand-600 bg-brand-50'
            : 'text-surface-600 hover:text-surface-900 hover:bg-surface-50'
        )}
        aria-current={isActive ? 'page' : undefined}
      >
        <span className="flex items-center gap-1.5">
          <item.icon className="w-4 h-4" />
          {item.label}
        </span>
      </NavLink>
    );
  }

  return (
    <div className="relative" onMouseEnter={() => setActiveDropdown(item.label)} onMouseLeave={() => setActiveDropdown(null)}>
      <button
        className={clsx(
          'flex items-center gap-1.5 px-3 py-2 rounded-lg text-body-sm font-medium transition-all duration-fast',
          isActive || isOpen
            ? 'text-brand-600 bg-brand-50'
            : 'text-surface-600 hover:text-surface-900 hover:bg-surface-50'
        )}
        onClick={() => setActiveDropdown(isOpen ? null : item.label)}
        aria-expanded={isOpen}
        aria-haspopup="true"
      >
        <item.icon className="w-4 h-4" />
        {item.label}
        <ChevronDown className={clsx('w-3.5 h-3.5 transition-transform', isOpen && 'rotate-180')} />
      </button>

      {isOpen && (
        <div className="absolute top-full left-0 pt-2 w-56">
          <div className="rounded-xl bg-white border border-surface-200 shadow-card-elevated py-2 animate-slide-down" role="menu">
            {item.dropdownItems?.map((child) => (
              <NavLink
                key={child.label}
                to={child.href}
                className="block px-4 py-2.5 text-body-sm text-surface-600 hover:text-brand-600 hover:bg-brand-50 transition-colors"
                role="menuitem"
                onClick={() => setActiveDropdown(null)}
              >
                {child.label}
              </NavLink>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}

function MobileNavItem({
  item,
  isActive,
  activeDropdown,
  setActiveDropdown,
}: {
  item: NavItemDef;
  isActive: boolean;
  activeDropdown: string | null;
  setActiveDropdown: (label: string | null) => void;
}) {
  const isOpen = activeDropdown === item.label;

  if (!item.hasDropdown) {
    return (
      <NavLink
        to={item.href}
        className={clsx(
          'flex items-center gap-3 px-3 py-2.5 rounded-lg text-body font-medium transition-colors',
          isActive
            ? 'text-brand-600 bg-brand-50'
            : 'text-surface-600 hover:text-surface-900 hover:bg-surface-50'
        )}
        onClick={() => setActiveDropdown(null)}
      >
        <item.icon className="w-5 h-5 shrink-0" />
        {item.label}
      </NavLink>
    );
  }

  return (
    <div>
      <button
        className={clsx(
          'w-full flex items-center justify-between px-3 py-2.5 rounded-lg text-body font-medium transition-colors',
          isActive || isOpen
            ? 'text-brand-600 bg-brand-50'
            : 'text-surface-600 hover:text-surface-900 hover:bg-surface-50'
        )}
        onClick={() => setActiveDropdown(isOpen ? null : item.label)}
        aria-expanded={isOpen}
      >
        <span className="flex items-center gap-3">
          <item.icon className="w-5 h-5 shrink-0" />
          {item.label}
        </span>
        <ChevronDown className={clsx('w-4 h-4 transition-transform', isOpen && 'rotate-180')} />
      </button>

      {isOpen && (
        <div className="mt-1 ml-8 border-l-2 border-brand-200 pl-3 animate-slide-down">
          {item.dropdownItems?.map((child) => (
            <NavLink
              key={child.label}
              to={child.href}
              className="block px-3 py-2 text-body-sm text-surface-600 hover:text-brand-600 transition-colors"
              onClick={() => setActiveDropdown(null)}
            >
              {child.label}
            </NavLink>
          ))}
        </div>
      )}
    </div>
  );
}

function UserMenu({
  user,
  onLogout,
  mobile = false,
}: {
  user: { email: string; firstName?: string; lastName?: string; userId: number; roles?: string[] } | null;
  onLogout: () => void;
  mobile?: boolean;
}) {
  const [isOpen, setIsOpen] = useState(false);
  const displayName = user ? `${user.firstName || ''} ${user.lastName || ''}`.trim() || user.email : 'User';
  const isAdmin = user?.roles?.some((r: string) => ['ADMIN', 'SUPERADMIN'].includes(r));

  if (mobile) {
    return (
      <div className="pt-4 border-t border-surface-200">
        <div className="px-3 py-2">
          <p className="text-body-sm font-medium text-surface-900">{displayName}</p>
          <p className="text-body-xs text-surface-500">{user?.email}</p>
        </div>
        <NavLink
          to="/profile"
          className="btn btn-ghost justify-start mx-3"
          onClick={() => setIsOpen(false)}
        >
          <User className="w-5 h-5" />
          Profile
        </NavLink>
        {isAdmin && (
          <NavLink
            to="/admin"
            className="btn btn-ghost justify-start mx-3"
            onClick={() => setIsOpen(false)}
          >
            <Shield className="w-5 h-5" />
            Admin Dashboard
          </NavLink>
        )}
        <button
          onClick={onLogout}
          className="btn btn-ghost justify-start mx-3 text-danger-500 hover:bg-danger-50"
        >
          <LogOut className="w-5 h-5" />
          Sign Out
        </button>
      </div>
    );
  }

  return (
    <div className="relative" onMouseEnter={() => setIsOpen(true)} onMouseLeave={() => setIsOpen(false)}>
      <button
        className="flex items-center gap-2 px-3 py-2 rounded-lg hover:bg-surface-100 transition-colors"
        aria-expanded={isOpen}
        aria-haspopup="true"
      >
        <div className="w-8 h-8 rounded-full bg-gradient-to-br from-brand-600 to-brand-500 flex items-center justify-center">
          <span className="text-white font-medium text-body-sm">
            {user?.firstName?.[0] || user?.email?.[0]?.toUpperCase() || 'U'}
          </span>
        </div>
        <span className="hidden sm:block text-body-sm font-medium text-surface-700">
          {displayName}
        </span>
        <ChevronDown className="w-3.5 h-3.5 text-surface-500" />
      </button>

      {isOpen && (
        <div className="absolute right-0 top-full pt-2 w-56">
          <div className="rounded-xl bg-white border border-surface-200 shadow-card-elevated py-2 animate-slide-down">
            <div className="px-4 py-3 border-b border-surface-200">
              <p className="text-body-sm font-medium text-surface-900">{displayName}</p>
              <p className="text-body-xs text-surface-500 truncate">{user?.email}</p>
            </div>
            <NavLink
              to="/dashboard"
              className="flex items-center gap-3 px-4 py-2.5 text-body-sm text-surface-600 hover:text-brand-600 hover:bg-brand-50 transition-colors"
              onClick={() => setIsOpen(false)}
            >
              <LayoutDashboard className="w-5 h-5" />
              Dashboard
            </NavLink>
            <NavLink
              to="/profile"
              className="flex items-center gap-3 px-4 py-2.5 text-body-sm text-surface-600 hover:text-brand-600 hover:bg-brand-50 transition-colors"
              onClick={() => setIsOpen(false)}
            >
              <User className="w-5 h-5" />
              Profile
            </NavLink>
            <NavLink
              to="/settings"
              className="flex items-center gap-3 px-4 py-2.5 text-body-sm text-surface-600 hover:text-brand-600 hover:bg-brand-50 transition-colors"
              onClick={() => setIsOpen(false)}
            >
              <Settings className="w-5 h-5" />
              Settings
            </NavLink>
            {isAdmin && (
              <NavLink
                to="/admin"
                className="flex items-center gap-3 px-4 py-2.5 text-body-sm text-surface-600 hover:text-brand-600 hover:bg-brand-50 transition-colors"
                onClick={() => setIsOpen(false)}
              >
                <Shield className="w-5 h-5" />
                Admin Dashboard
              </NavLink>
            )}
            <hr className="my-2 border-surface-200" />
            <button
              onClick={onLogout}
              className="w-full flex items-center gap-3 px-4 py-2.5 text-body-sm text-danger-500 hover:bg-danger-50 transition-colors"
            >
              <LogOut className="w-5 h-5" />
              Sign Out
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
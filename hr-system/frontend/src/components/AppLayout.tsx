import { Link, Outlet, useLocation, useNavigate } from "react-router-dom";
import { useEffect, useMemo, useRef, useState } from "react";
import type { UserInfo } from "../types";
import { DEFAULT_AVATAR_URL, resolvePhotoUrl } from "../photo-url";

interface AppLayoutProps {
  profile: UserInfo;
  onLogout: () => void;
}

const menus = [
  { to: "/dashboard", label: "Dashboard", icon: "ph ph-chart-pie-slice" },
  { to: "/pegawai", label: "Pegawai", icon: "ph ph-users" },
  { to: "/presensi", label: "Presensi", icon: "ph ph-calendar-check" },
  { to: "/akun/password", label: "Ubah Password", icon: "ph ph-lock-key" },
  { to: "/akun/foto", label: "Ubah Foto", icon: "ph ph-image" }
];

export default function AppLayout({ profile, onLogout }: AppLayoutProps) {
  const location = useLocation();
  const navigate = useNavigate();
  const menuRef = useRef<HTMLLIElement | null>(null);
  const [menuOpen, setMenuOpen] = useState(false);

  const initialAvatar = useMemo(() => resolvePhotoUrl(profile.photo), [profile.photo]);
  const [avatarSrc, setAvatarSrc] = useState(initialAvatar);

  useEffect(() => {
    setAvatarSrc(initialAvatar);
  }, [initialAvatar]);

  useEffect(() => {
    function handleOutsideClick(event: MouseEvent) {
      if (!menuRef.current) {
        return;
      }
      if (!menuRef.current.contains(event.target as Node)) {
        setMenuOpen(false);
      }
    }

    document.addEventListener("mousedown", handleOutsideClick);
    return () => document.removeEventListener("mousedown", handleOutsideClick);
  }, []);

  function goTo(path: string) {
    setMenuOpen(false);
    navigate(path);
  }

  return (
    <>
      <nav id="pc-sidebar" className="pc-sidebar">
        <div className="navbar-wrapper">
          <div className="m-header">
            <Link to="/dashboard" className="b-brand">
              HR System
              <span className="hr-brand-sub">Datta Able UI</span>
            </Link>
          </div>
          <div className="navbar-content">
            <ul className="pc-navbar">
              {menus.map((menu) => (
                <li key={menu.to} className={`pc-item ${location.pathname.startsWith(menu.to) ? "active" : ""}`}>
                  <Link to={menu.to} className="pc-link">
                    <span className="pc-micon">
                      <i className={menu.icon} />
                    </span>
                    <span className="pc-mtext">{menu.label}</span>
                  </Link>
                </li>
              ))}
            </ul>
          </div>
        </div>
      </nav>

      <header className="pc-header">
        <div className="header-wrapper">
          <div>
            <h6 className="mb-0">HR Management Portal</h6>
            <small className="text-muted">{profile.namaLengkap} • {profile.profile}</small>
          </div>
          <ul className="list-unstyled d-flex align-items-center mb-0">
            <li ref={menuRef} className="pc-h-item dropdown">
              <button
                type="button"
                className="pc-head-link profile-menu-trigger border-0 bg-transparent"
                onClick={() => setMenuOpen((prev) => !prev)}
                aria-expanded={menuOpen}
              >
                <img
                  src={avatarSrc}
                  alt="Profile"
                  className="user-avatar"
                  onError={() => setAvatarSrc(DEFAULT_AVATAR_URL)}
                />
              </button>

              <div className={`dropdown-menu dropdown-menu-end pc-h-dropdown dropdown-user-profile ${menuOpen ? "show" : ""}`}>
                <div className="dropdown-header bg-primary">
                  <div className="d-flex align-items-center gap-3">
                    <img
                      src={avatarSrc}
                      alt="Profile"
                      className="user-avatar"
                      onError={() => setAvatarSrc(DEFAULT_AVATAR_URL)}
                    />
                    <div>
                      <h6 className="text-white mb-0">{profile.namaLengkap}</h6>
                      <span className="text-white text-opacity-75">{profile.email}</span>
                    </div>
                  </div>
                </div>
                <div className="dropdown-body">
                  <button type="button" className="dropdown-item justify-content-start" onClick={() => goTo("/dashboard")}>
                    <i className="ph ph-gear me-2" />
                    Dashboard
                  </button>
                  <button type="button" className="dropdown-item justify-content-start" onClick={() => goTo("/akun/foto")}>
                    <i className="ph ph-image me-2" />
                    Ubah Foto
                  </button>
                  <button type="button" className="dropdown-item justify-content-start" onClick={() => goTo("/akun/password")}>
                    <i className="ph ph-lock-key me-2" />
                    Change Password
                  </button>
                  <div className="d-grid mt-3">
                    <button
                      type="button"
                      className="btn btn-primary"
                      onClick={() => {
                        setMenuOpen(false);
                        onLogout();
                      }}
                    >
                      <i className="ph ph-sign-out me-2" />
                      Logout
                    </button>
                  </div>
                </div>
              </div>
            </li>
          </ul>
        </div>
      </header>

      <div className="pc-container">
        <div className="pc-content">
          <Outlet />
        </div>
      </div>

      <footer className="pc-footer">
        <div className="footer-wrapper container-fluid py-2">
          <span>HR System • Datta Able inspired layout</span>
        </div>
      </footer>
    </>
  );
}

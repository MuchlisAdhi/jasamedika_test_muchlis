import { useEffect, useMemo, useState } from "react";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import AppLayout from "./components/AppLayout";
import { clearSession, getProfile, getToken, saveSession } from "./auth-storage";
import type { UserInfo } from "./types";
import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/DashboardPage";
import EmployeesPage from "./pages/EmployeesPage";
import PresensiPage from "./pages/PresensiPage";
import PasswordPage from "./pages/PasswordPage";
import ProfilePhotoPage from "./pages/ProfilePhotoPage";
import EmployeeFormPage from "./pages/EmployeeFormPage";
import EmployeePhotoPage from "./pages/EmployeePhotoPage";
import EmployeeDetailPage from "./pages/EmployeeDetailPage";

export default function App() {
  const [token, setToken] = useState<string | null>(() => getToken());
  const [profile, setProfile] = useState<UserInfo | null>(() => getProfile());

  useEffect(() => {
    document.body.setAttribute("data-pc-theme", "light");
    document.body.setAttribute("data-pc-preset", "preset-1");
  }, []);

  const isAuthenticated = useMemo(() => Boolean(token && profile), [token, profile]);

  function handleLogin(nextToken: string, nextProfile: UserInfo) {
    saveSession(nextToken, nextProfile);
    setToken(nextToken);
    setProfile(nextProfile);
  }

  function handleLogout() {
    clearSession();
    setToken(null);
    setProfile(null);
  }

  function handleProfileUpdate(nextProfile: UserInfo) {
    setProfile(nextProfile);
    if (token) {
      saveSession(token, nextProfile);
    }
  }

  if (!isAuthenticated || !token || !profile) {
    return <LoginPage onLogin={handleLogin} />;
  }

  return (
    <BrowserRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
      <Routes>
        <Route element={<AppLayout profile={profile} onLogout={handleLogout} />}>
          <Route path="/dashboard" element={<DashboardPage token={token} profile={profile} />} />
          <Route path="/pegawai" element={<EmployeesPage token={token} profile={profile} />} />
          <Route path="/pegawai/tambah" element={<EmployeeFormPage token={token} profile={profile} mode="add" />} />
          <Route path="/pegawai/:id" element={<EmployeeDetailPage token={token} profile={profile} />} />
          <Route path="/pegawai/:id/edit" element={<EmployeeFormPage token={token} profile={profile} mode="edit" />} />
          <Route path="/pegawai/:id/foto" element={<EmployeePhotoPage token={token} profile={profile} />} />
          <Route path="/presensi" element={<PresensiPage token={token} profile={profile} />} />
          <Route path="/akun/password" element={<PasswordPage token={token} />} />
          <Route path="/akun/foto" element={<ProfilePhotoPage token={token} profile={profile} onProfileUpdate={handleProfileUpdate} />} />
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

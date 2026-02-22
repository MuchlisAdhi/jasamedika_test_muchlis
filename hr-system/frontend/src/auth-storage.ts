import type { UserInfo } from "./types";

const TOKEN_KEY = "hr_token";
const PROFILE_KEY = "hr_profile";

export function saveSession(token: string, profile: UserInfo): void {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(PROFILE_KEY, JSON.stringify(profile));
}

export function clearSession(): void {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(PROFILE_KEY);
}

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function getProfile(): UserInfo | null {
  const raw = localStorage.getItem(PROFILE_KEY);
  if (!raw) {
    return null;
  }
  try {
    return JSON.parse(raw) as UserInfo;
  } catch {
    return null;
  }
}

export function isAdminOrHrd(profile: UserInfo | null): boolean {
  if (!profile) {
    return false;
  }
  return profile.profile === "ADMIN" || profile.namaDepartemen?.toUpperCase() === "HRD";
}



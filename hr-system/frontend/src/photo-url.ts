const API_BASE = (import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080").replace(/\/+$/, "");

export const DEFAULT_AVATAR_URL = "/default-avatar.png";

export function resolvePhotoUrl(photo: string | null | undefined): string {
  if (!photo || photo.trim().length === 0) {
    return DEFAULT_AVATAR_URL;
  }

  const normalizedPhoto = photo.trim();
  if (normalizedPhoto.startsWith("http://") || normalizedPhoto.startsWith("https://")) {
    return normalizedPhoto;
  }
  if (normalizedPhoto.startsWith("/")) {
    return `${API_BASE}${normalizedPhoto}`;
  }
  return `${API_BASE}/${normalizedPhoto}`;
}

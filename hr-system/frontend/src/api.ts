import type {
  ComboStatus,
  LoginResponse,
  PresensiAdminItem,
  PresensiItem,
  UserInfo,
  ApiErrorBody
} from "./types";

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

async function request<T>(path: string, init: RequestInit = {}, token?: string): Promise<T> {
  const headers = new Headers(init.headers ?? {});
  if (init.body && !(init.body instanceof FormData) && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/x-www-form-urlencoded");
  }
  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...init,
    headers
  });

  if (!response.ok) {
    let message = `Request gagal (${response.status})`;
    try {
      const payload = (await response.json()) as ApiErrorBody;
      if (payload.message) {
        message = payload.message;
      }
    } catch {
      // ignore parser failure
    }
    throw new Error(message);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return (await response.json()) as T;
}

function toFormBody(data: Record<string, string | number | undefined | null>): URLSearchParams {
  const body = new URLSearchParams();
  Object.entries(data).forEach(([key, value]) => {
    if (value !== undefined && value !== null && String(value).length > 0) {
      body.append(key, String(value));
    }
  });
  return body;
}

export function initData(payload: { namaAdmin: string; perusahaan: string }) {
  return request<{ email: string; password: string; profile: string }>("/api/auth/init-data", {
    method: "POST",
    body: toFormBody(payload)
  });
}

export function login(payload: { email: string; password: string }) {
  return request<LoginResponse>("/api/auth/login", {
    method: "POST",
    body: toFormBody(payload)
  });
}

export function ubahPasswordSendiri(
  token: string,
  payload: { passwordAsli: string; passwordBaru1: string; passwordBaru2: string }
) {
  return request<{ message: string }>(
    "/api/auth/ubah-password-sendiri",
    {
      method: "POST",
      body: toFormBody(payload)
    },
    token
  );
}

export async function getComboJabatan(token: string): Promise<Array<{ kdJabatan: number; namaJabatan: string }>> {
  return request("/api/pegawai/combo/jabatan", {}, token);
}

export async function getComboDepartemen(token: string): Promise<Array<{ kdDepartemen: number; namaDepartemen: string }>> {
  return request("/api/pegawai/combo/departemen", {}, token);
}

export async function getComboUnitKerja(token: string): Promise<Array<{ kdUnitKerja: number; namaUnitKerja: string }>> {
  return request("/api/pegawai/combo/unit-kerja", {}, token);
}

export async function getComboPendidikan(token: string): Promise<Array<{ kdPendidikan: number; namaPendidikan: string }>> {
  return request("/api/pegawai/combo/pendidikan", {}, token);
}

export async function getComboJenisKelamin(token: string): Promise<Array<{ kdJenisKelamin: number; namaJenisKelamin: string }>> {
  return request("/api/pegawai/combo/jenis-kelamin", {}, token);
}

export async function getPegawaiHrdCombo(token: string): Promise<Array<{ namaLengkap: string; kdJabatan: number; namaJabatan: string }>> {
  return request("/api/pegawai/combo/departemen-hrd", {}, token);
}

export async function getDaftarPegawai(token: string): Promise<UserInfo[]> {
  return request("/api/pegawai/daftar", {}, token);
}

export async function adminTambahPegawai(token: string, payload: Record<string, string | number>) {
  return request<UserInfo>(
    "/pegawai/admin-tambah-pegawai",
    {
      method: "POST",
      body: toFormBody(payload)
    },
    token
  );
}

export async function adminUbahPegawai(token: string, payload: Record<string, string | number>) {
  return request<UserInfo>(
    "/pegawai/admin-ubah-pegawai",
    {
      method: "POST",
      body: toFormBody(payload)
    },
    token
  );
}

export async function adminUbahPhoto(token: string, idUser: string, namaFile: string, file: File) {
  const form = new FormData();
  form.append("idUser", idUser);
  form.append("namaFile", namaFile);
  form.append("files", file);
  return request<UserInfo>("/pegawai/admin-ubah-photo", { method: "POST", body: form }, token);
}

export async function ubahPhotoSendiri(token: string, namaFile: string, file: File) {
  const form = new FormData();
  form.append("namaFile", namaFile);
  form.append("files", file);
  return request<UserInfo>("/pegawai/ubah-photo", { method: "POST", body: form }, token);
}

export async function getStatusAbsen(token: string, tglAwal: number, tglAkhir: number): Promise<ComboStatus[]> {
  return request(`/presensi/combo/status-absen?tglAwal=${tglAwal}&tglAkhir=${tglAkhir}`, {}, token);
}

export async function getDaftarPresensiAdmin(token: string, tglAwal: number, tglAkhir: number): Promise<PresensiAdminItem[]> {
  return request(`/presensi/daftar/admin?tglAwal=${tglAwal}&tglAkhir=${tglAkhir}`, {}, token);
}

export async function getDaftarPresensiPegawai(token: string, tglAwal: number, tglAkhir: number): Promise<PresensiItem[]> {
  return request(`/presensi/daftar/pegawai?tglAwal=${tglAwal}&tglAkhir=${tglAkhir}`, {}, token);
}

export async function checkIn(token: string) {
  return request<{ jamMasuk: string }>("/presensi/in", {}, token);
}

export async function checkOut(token: string) {
  return request<{ jamKeluar: string }>("/presensi/out", {}, token);
}

export async function abseni(token: string, payload: { tglAbsensi: number; kdStatus: number; keterangan?: string }) {
  return request<{ message: string }>(
    "/presensi/abseni",
    {
      method: "POST",
      body: toFormBody(payload)
    },
    token
  );
}



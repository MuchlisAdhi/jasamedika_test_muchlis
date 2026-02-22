export interface UserInfo {
  profile: string;
  idUser: string;
  namaLengkap: string;
  tempatLahir: string;
  tanggalLahir: number;
  email: string;
  password: string;
  nikUser: string;
  kdJabatan: number;
  namaJabatan: string;
  kdDepartemen: number;
  namaDepartemen: string;
  kdUnitKerja: number;
  namaUnitKerja: string;
  kdJenisKelamin: number;
  namaJenisKelamin: string;
  kdPendidikan: number;
  namaPendidikan: string;
  photo: string;
}

export interface LoginResponse {
  hasil: {
    token: string;
    info: UserInfo;
  };
}

export interface ComboOption {
  label: string;
  value: number;
}

export interface ComboStatus {
  kdStatus: number;
  namaStatus: string;
}

export interface PresensiItem {
  tglAbsensi: number;
  jamMasuk: string | null;
  jamKeluar: string | null;
  namaStatus: string;
  keterangan: string | null;
}

export interface PresensiAdminItem extends PresensiItem {
  idUser: string;
  namaLengkap: string;
}

export interface ApiErrorBody {
  message?: string;
}



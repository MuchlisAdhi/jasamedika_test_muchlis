import { useEffect, useMemo, useState } from "react";
import { getDaftarPegawai, getDaftarPresensiPegawai } from "../api";
import { isAdminOrHrd } from "../auth-storage";
import { dateInputToEpoch, epochToHumanDate, todayInputValue } from "../date-utils";
import type { PresensiItem, UserInfo } from "../types";

interface DashboardPageProps {
  token: string;
  profile: UserInfo;
}

export default function DashboardPage({ token, profile }: DashboardPageProps) {
  const [myToday, setMyToday] = useState<PresensiItem | null>(null);
  const [pegawaiCount, setPegawaiCount] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  const canSeePegawai = useMemo(() => isAdminOrHrd(profile), [profile]);

  useEffect(() => {
    const today = todayInputValue();
    const epoch = dateInputToEpoch(today);

    getDaftarPresensiPegawai(token, epoch, epoch)
      .then((rows) => setMyToday(rows[0] ?? null))
      .catch((err) => setError((err as Error).message));

    if (canSeePegawai) {
      getDaftarPegawai(token)
        .then((rows) => setPegawaiCount(rows.length))
        .catch(() => setPegawaiCount(null));
    }
  }, [token, canSeePegawai]);

  return (
    <>
      <div className="hr-page-title">
        <h4>Dashboard</h4>
        <p className="text-muted mb-0">Ringkasan profil dan status presensi hari ini</p>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="row g-3 mb-3">
        <div className="col-md-6 col-xl-3">
          <div className="card">
            <div className="card-body hr-metric">
              <div>
                <p className="mb-1 text-muted">Login Sebagai</p>
                <h6 className="mb-0">{profile.profile}</h6>
              </div>
              <div className="icon">
                <i className="ph ph-shield-check" />
              </div>
            </div>
          </div>
        </div>
        <div className="col-md-6 col-xl-3">
          <div className="card">
            <div className="card-body hr-metric">
              <div>
                <p className="mb-1 text-muted">Status Hari Ini</p>
                <h6 className="mb-0">{myToday?.namaStatus ?? "Belum ada"}</h6>
              </div>
              <div className="icon">
                <i className="ph ph-calendar-check" />
              </div>
            </div>
          </div>
        </div>
        <div className="col-md-6 col-xl-3">
          <div className="card">
            <div className="card-body hr-metric">
              <div>
                <p className="mb-1 text-muted">Jam Masuk</p>
                <h6 className="mb-0">{myToday?.jamMasuk ?? "-"}</h6>
              </div>
              <div className="icon">
                <i className="ph ph-clock" />
              </div>
            </div>
          </div>
        </div>
        <div className="col-md-6 col-xl-3">
          <div className="card">
            <div className="card-body hr-metric">
              <div>
                <p className="mb-1 text-muted">Total Pegawai</p>
                <h6 className="mb-0">{canSeePegawai ? (pegawaiCount ?? "-") : "N/A"}</h6>
              </div>
              <div className="icon">
                <i className="ph ph-users-three" />
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h5>Profil Login</h5>
        </div>
        <div className="card-body">
          <div className="table-responsive">
            <table className="table table-sm">
              <tbody>
                <tr><th>Nama</th><td>{profile.namaLengkap}</td></tr>
                <tr><th>Email</th><td>{profile.email}</td></tr>
                <tr><th>Departemen</th><td>{profile.namaDepartemen}</td></tr>
                <tr><th>Jabatan</th><td>{profile.namaJabatan}</td></tr>
                <tr><th>Tanggal Lahir</th><td>{epochToHumanDate(profile.tanggalLahir)}</td></tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </>
  );
}

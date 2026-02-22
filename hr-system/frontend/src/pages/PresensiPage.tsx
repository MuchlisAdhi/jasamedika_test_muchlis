import { FormEvent, useEffect, useMemo, useState } from "react";
import {
  abseni,
  checkIn,
  checkOut,
  getDaftarPresensiAdmin,
  getDaftarPresensiPegawai,
  getStatusAbsen
} from "../api";
import { isAdminOrHrd } from "../auth-storage";
import { dateInputToEpoch, epochToHumanDate, todayInputValue } from "../date-utils";
import { PresensiAdminItem, PresensiItem, UserInfo } from "../types";

interface PresensiPageProps {
  token: string;
  profile: UserInfo;
}

function firstDayOfCurrentMonth(): string {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  return `${year}-${month}-01`;
}

export default function PresensiPage({ token, profile }: PresensiPageProps) {
  const [tglAwal, setTglAwal] = useState(firstDayOfCurrentMonth());
  const [tglAkhir, setTglAkhir] = useState(todayInputValue());
  const [tglIzin, setTglIzin] = useState(todayInputValue());
  const [kdStatus, setKdStatus] = useState("");
  const [keterangan, setKeterangan] = useState("");
  const [statusList, setStatusList] = useState<Array<{ kdStatus: number; namaStatus: string }>>([]);
  const [riwayatSaya, setRiwayatSaya] = useState<PresensiItem[]>([]);
  const [riwayatAdmin, setRiwayatAdmin] = useState<PresensiAdminItem[]>([]);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const hasAdminView = useMemo(() => isAdminOrHrd(profile), [profile]);

  useEffect(() => {
    const awal = dateInputToEpoch(tglAwal);
    const akhir = dateInputToEpoch(tglAkhir);
    getStatusAbsen(token, awal, akhir)
      .then((rows) => {
        setStatusList(rows);
        if (rows.length > 0) {
          setKdStatus(String(rows[0].kdStatus));
        }
      })
      .catch((err) => setError((err as Error).message));
  }, [tglAwal, tglAkhir, token]);

  async function loadRiwayat() {
    setError(null);
    const awal = dateInputToEpoch(tglAwal);
    const akhir = dateInputToEpoch(tglAkhir);

    try {
      const myRows = await getDaftarPresensiPegawai(token, awal, akhir);
      setRiwayatSaya(myRows);

      if (hasAdminView) {
        const adminRows = await getDaftarPresensiAdmin(token, awal, akhir);
        setRiwayatAdmin(adminRows);
      }
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function handleCheckIn() {
    setError(null);
    setMessage(null);
    try {
      const result = await checkIn(token);
      setMessage(`Check-in berhasil pada jam ${result.jamMasuk}.`);
      await loadRiwayat();
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function handleCheckOut() {
    setError(null);
    setMessage(null);
    try {
      const result = await checkOut(token);
      setMessage(`Check-out berhasil pada jam ${result.jamKeluar}.`);
      await loadRiwayat();
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function handleAbseni(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setMessage(null);

    try {
      const result = await abseni(token, {
        tglAbsensi: dateInputToEpoch(tglIzin),
        kdStatus: Number(kdStatus),
        keterangan
      });
      setMessage(result.message);
      await loadRiwayat();
    } catch (err) {
      setError((err as Error).message);
    }
  }

  return (
    <>
      <div className="hr-page-title">
        <h4>Presensi & Absensi</h4>
        <p className="text-muted mb-0">Check-in/out, pengajuan izin, serta monitoring riwayat presensi.</p>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="row g-3 mb-3">
        <div className="col-xl-5">
          <div className="card h-100">
            <div className="card-header"><h5>Aksi Cepat</h5></div>
            <div className="card-body d-flex gap-2 flex-wrap">
              <button className="btn btn-primary" onClick={handleCheckIn}><i className="ph ph-sign-in me-1" />Check-In</button>
              <button className="btn btn-success" onClick={handleCheckOut}><i className="ph ph-sign-out me-1" />Check-Out</button>
              <button className="btn btn-outline-secondary" onClick={loadRiwayat}><i className="ph ph-arrows-clockwise me-1" />Refresh</button>
            </div>
          </div>
        </div>
        <div className="col-xl-7">
          <div className="card h-100">
            <div className="card-header"><h5>Form Izin / Sakit / Cuti</h5></div>
            <div className="card-body">
              <form onSubmit={handleAbseni}>
                <div className="row g-3">
                  <div className="col-md-4">
                    <label className="form-label">Tanggal</label>
                    <input type="date" className="form-control" value={tglIzin} onChange={(event) => setTglIzin(event.target.value)} />
                  </div>
                  <div className="col-md-4">
                    <label className="form-label">Status</label>
                    <select className="form-select" value={kdStatus} onChange={(event) => setKdStatus(event.target.value)}>
                      {statusList.map((item) => (
                        <option key={item.kdStatus} value={item.kdStatus}>{item.namaStatus}</option>
                      ))}
                    </select>
                  </div>
                  <div className="col-md-4">
                    <label className="form-label">Keterangan</label>
                    <input className="form-control" value={keterangan} onChange={(event) => setKeterangan(event.target.value)} placeholder="Alasan izin/sakit/cuti" />
                  </div>
                </div>
                <button className="btn btn-primary mt-3" type="submit">Kirim Pengajuan</button>
              </form>
            </div>
          </div>
        </div>
      </div>

      <div className="card mb-3">
        <div className="card-header d-flex flex-wrap gap-2 align-items-end justify-content-between">
          <h5 className="mb-0">Filter Riwayat</h5>
          <div className="d-flex flex-wrap gap-2">
            <div>
              <label className="form-label mb-1">Tanggal Awal</label>
              <input type="date" className="form-control" value={tglAwal} onChange={(event) => setTglAwal(event.target.value)} />
            </div>
            <div>
              <label className="form-label mb-1">Tanggal Akhir</label>
              <input type="date" className="form-control" value={tglAkhir} onChange={(event) => setTglAkhir(event.target.value)} />
            </div>
            <div className="align-self-end">
              <button className="btn btn-outline-primary" onClick={loadRiwayat}>Load Data</button>
            </div>
          </div>
        </div>
      </div>

      <div className="card mb-3">
        <div className="card-header"><h5>Riwayat Presensi Saya</h5></div>
        <div className="card-body hr-table-wrap">
          <table className="table table-striped">
            <thead>
              <tr>
                <th>Tanggal</th>
                <th>Jam Masuk</th>
                <th>Jam Keluar</th>
                <th>Status</th>
                <th>Keterangan</th>
              </tr>
            </thead>
            <tbody>
              {riwayatSaya.length === 0 && (
                <tr>
                  <td colSpan={5}>Belum ada data.</td>
                </tr>
              )}
              {riwayatSaya.map((item, index) => (
                <tr key={`${item.tglAbsensi}-${index}`}>
                  <td>{epochToHumanDate(item.tglAbsensi)}</td>
                  <td>{item.jamMasuk ?? "-"}</td>
                  <td>{item.jamKeluar ?? "-"}</td>
                  <td>{item.namaStatus}</td>
                  <td>{item.keterangan ?? "-"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {hasAdminView && (
        <div className="card">
          <div className="card-header"><h5>Riwayat Semua Pegawai (Admin/HRD)</h5></div>
          <div className="card-body hr-table-wrap">
            <table className="table table-hover">
              <thead>
                <tr>
                  <th>User</th>
                  <th>Nama</th>
                  <th>Tanggal</th>
                  <th>Jam Masuk</th>
                  <th>Jam Keluar</th>
                  <th>Status</th>
                  <th>Keterangan</th>
                </tr>
              </thead>
              <tbody>
                {riwayatAdmin.length === 0 && (
                  <tr>
                    <td colSpan={7}>Belum ada data.</td>
                  </tr>
                )}
                {riwayatAdmin.map((item, index) => (
                  <tr key={`${item.idUser}-${item.tglAbsensi}-${index}`}>
                    <td>{item.idUser}</td>
                    <td>{item.namaLengkap}</td>
                    <td>{epochToHumanDate(item.tglAbsensi)}</td>
                    <td>{item.jamMasuk ?? "-"}</td>
                    <td>{item.jamKeluar ?? "-"}</td>
                    <td>{item.namaStatus}</td>
                    <td>{item.keterangan ?? "-"}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </>
  );
}



import { useEffect, useMemo, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { getDaftarPegawai } from "../api";
import { isAdminOrHrd } from "../auth-storage";
import { epochToHumanDate } from "../date-utils";
import type { UserInfo } from "../types";

interface EmployeeDetailPageProps {
  token: string;
  profile: UserInfo;
}

export default function EmployeeDetailPage({ token, profile }: EmployeeDetailPageProps) {
  const { id } = useParams();
  const hasAccess = useMemo(() => isAdminOrHrd(profile), [profile]);
  const apiBase = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

  const [target, setTarget] = useState<UserInfo | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!hasAccess || !id) {
      setLoading(false);
      return;
    }

    setLoading(true);
    getDaftarPegawai(token)
      .then((rows) => {
        const user = rows.find((item) => item.idUser === id) ?? null;
        setTarget(user);
        if (!user) {
          setError("Data pegawai tidak ditemukan.");
        }
      })
      .catch((err) => setError((err as Error).message))
      .finally(() => setLoading(false));
  }, [hasAccess, id, token]);

  const photoUrl = useMemo(() => {
    if (!target?.photo) {
      return "/default-avatar.png";
    }
    if (target.photo.startsWith("http://") || target.photo.startsWith("https://")) {
      return target.photo;
    }
    return `${apiBase}${target.photo.startsWith("/") ? "" : "/"}${target.photo}`;
  }, [target?.photo, apiBase]);

  if (!hasAccess) {
    return <div className="alert alert-warning">Halaman ini hanya untuk Admin atau departemen HRD.</div>;
  }

  return (
    <>
      <div className="hr-page-title d-flex justify-content-between align-items-start">
        <div>
          <h4>Detail Pegawai</h4>
          <p className="text-muted mb-0">Detail lengkap pegawai dengan aksi lanjutan edit dan ubah foto.</p>
        </div>
        <Link to="/pegawai" className="btn btn-light">Kembali ke List</Link>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="card">
        <div className="card-body">
          {loading ? (
            <p>Memuat detail pegawai...</p>
          ) : target ? (
            <>
              <div className="d-flex flex-wrap align-items-center gap-3 mb-4">
                <img
                  src={photoUrl}
                  alt="Foto Pegawai"
                  className="user-avatar"
                  style={{ width: 88, height: 88 }}
                  onError={(e) => {
                    e.currentTarget.src = "/default-avatar.png";
                  }}
                />
                <div>
                  <h5 className="mb-1">{target.namaLengkap}</h5>
                  <span className="text-muted">{target.email}</span>
                </div>
                <div className="ms-auto d-flex gap-2">
                  <Link className="btn btn-primary" to={`/pegawai/${target.idUser}/edit`}>Edit Pegawai</Link>
                  <Link className="btn btn-outline-secondary" to={`/pegawai/${target.idUser}/foto`}>Ubah Foto</Link>
                </div>
              </div>

              <div className="table-responsive">
                <table className="table table-sm">
                  <tbody>
                    <tr><th>ID User</th><td>{target.idUser}</td></tr>
                    <tr><th>Nama Lengkap</th><td>{target.namaLengkap}</td></tr>
                    <tr><th>Email</th><td>{target.email}</td></tr>
                    <tr><th>NIK</th><td>{target.nikUser}</td></tr>
                    <tr><th>Tempat Lahir</th><td>{target.tempatLahir}</td></tr>
                    <tr><th>Tanggal Lahir</th><td>{epochToHumanDate(target.tanggalLahir)}</td></tr>
                    <tr><th>Jenis Kelamin</th><td>{target.namaJenisKelamin}</td></tr>
                    <tr><th>Pendidikan</th><td>{target.namaPendidikan}</td></tr>
                    <tr><th>Jabatan</th><td>{target.namaJabatan}</td></tr>
                    <tr><th>Departemen</th><td>{target.namaDepartemen}</td></tr>
                    <tr><th>Unit Kerja</th><td>{target.namaUnitKerja}</td></tr>
                    <tr><th>Profile</th><td>{target.profile}</td></tr>
                  </tbody>
                </table>
              </div>
            </>
          ) : (
            <p>Data pegawai tidak ditemukan.</p>
          )}
        </div>
      </div>
    </>
  );
}

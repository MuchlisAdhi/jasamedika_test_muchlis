import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { getDaftarPegawai } from "../api";
import { isAdminOrHrd } from "../auth-storage";
import { epochToHumanDate } from "../date-utils";
import type { UserInfo } from "../types";

interface EmployeesPageProps {
  token: string;
  profile: UserInfo;
}

export default function EmployeesPage({ token, profile }: EmployeesPageProps) {
  const [pegawai, setPegawai] = useState<UserInfo[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const hasAccess = useMemo(() => isAdminOrHrd(profile), [profile]);

  useEffect(() => {
    if (!hasAccess) {
      return;
    }

    setLoading(true);
    getDaftarPegawai(token)
      .then((rows) => setPegawai(rows))
      .catch((err) => setError((err as Error).message))
      .finally(() => setLoading(false));
  }, [hasAccess, token]);

  if (!hasAccess) {
    return <div className="alert alert-warning">Halaman ini hanya untuk Admin atau departemen HRD.</div>;
  }

  return (
    <>
      <div className="hr-page-title d-flex justify-content-between align-items-start">
        <div>
          <h4>Manajemen Pegawai</h4>
        </div>
        <Link className="btn btn-primary" to="/pegawai/tambah">
          <i className="ph ph-user-plus me-1" /> Tambah Pegawai
        </Link>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="card">
        <div className="card-body">
          {loading ? (
            <p>Memuat data...</p>
          ) : (
            <div className="hr-table-wrap">
              <table className="table table-hover">
                <thead>
                  <tr>
                    <th>Nama</th>
                    <th>Email</th>
                    <th>Departemen</th>
                    <th>Jabatan</th>
                    <th>Tanggal Lahir</th>
                    <th>Aksi</th>
                  </tr>
                </thead>
                <tbody>
                  {pegawai.map((item) => (
                    <tr key={item.idUser}>
                      <td>{item.namaLengkap}</td>
                      <td>{item.email}</td>
                      <td>{item.namaDepartemen}</td>
                      <td>{item.namaJabatan}</td>
                      <td>{epochToHumanDate(item.tanggalLahir)}</td>
                      <td>
                        <Link className="btn btn-sm btn-outline-primary" to={`/pegawai/${item.idUser}`}>
                          Detail
                        </Link>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </>
  );
}

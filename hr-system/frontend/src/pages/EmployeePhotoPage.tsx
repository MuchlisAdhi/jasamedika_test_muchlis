import { FormEvent, useEffect, useMemo, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { adminUbahPhoto, getDaftarPegawai } from "../api";
import { isAdminOrHrd } from "../auth-storage";
import type { UserInfo } from "../types";

interface EmployeePhotoPageProps {
  token: string;
  profile: UserInfo;
}

export default function EmployeePhotoPage({ token, profile }: EmployeePhotoPageProps) {
  const { id } = useParams();
  const hasAccess = useMemo(() => isAdminOrHrd(profile), [profile]);
  const apiBase = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

  const [target, setTarget] = useState<UserInfo | null>(null);
  const [namaFile, setNamaFile] = useState("photo");
  const [photoFile, setPhotoFile] = useState<File | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!hasAccess || !id) {
      return;
    }

    getDaftarPegawai(token)
      .then((rows) => {
        const user = rows.find((item) => item.idUser === id) ?? null;
        setTarget(user);
        if (!user) {
          setError("Data pegawai tidak ditemukan.");
        }
      })
      .catch((err) => setError((err as Error).message));
  }, [hasAccess, id, token]);

  const preview = useMemo(() => {
    if (photoFile) {
      return URL.createObjectURL(photoFile);
    }
    if (!target?.photo) {
      return "/default-avatar.png";
    }
    if (target.photo.startsWith("http://") || target.photo.startsWith("https://")) {
      return target.photo;
    }
    return `${apiBase}${target.photo.startsWith("/") ? "" : "/"}${target.photo}`;
  }, [photoFile, target?.photo, apiBase]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setMessage(null);
    setError(null);

    if (!target?.idUser) {
      setError("Target pegawai tidak valid.");
      return;
    }
    if (!photoFile) {
      setError("Silakan pilih file image terlebih dahulu.");
      return;
    }

    try {
      await adminUbahPhoto(token, target.idUser, namaFile, photoFile);
      setMessage("Foto pegawai berhasil diperbarui.");
      setPhotoFile(null);
    } catch (err) {
      setError((err as Error).message);
    }
  }

  if (!hasAccess) {
    return <div className="alert alert-warning">Halaman ini hanya untuk Admin atau departemen HRD.</div>;
  }

  return (
    <>
      <div className="hr-page-title d-flex justify-content-between align-items-start">
        <div>
          <h4>Ubah Foto Pegawai</h4>
        </div>
        <Link to={id ? `/pegawai/${id}` : "/pegawai"} className="btn btn-light">Kembali</Link>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="card">
        <div className="card-body" style={{ maxWidth: "640px" }}>
          {target ? (
            <>
              <div className="d-flex align-items-center gap-3 mb-3">
                <img src={preview} alt="Preview" className="user-avatar" style={{ width: 72, height: 72 }} />
                <div>
                  <h6 className="mb-1">{target.namaLengkap}</h6>
                  <span className="text-muted">{target.email}</span>
                </div>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="mb-3">
                  <label className="form-label">Nama File</label>
                  <input className="form-control" value={namaFile} onChange={(e) => setNamaFile(e.target.value)} />
                </div>
                <div className="mb-3">
                  <label className="form-label">File Image</label>
                  <input type="file" className="form-control" accept="image/*" onChange={(e) => setPhotoFile(e.target.files?.[0] ?? null)} />
                </div>
                <button className="btn btn-primary" type="submit">Upload Foto</button>
              </form>
            </>
          ) : (
            <p>Memuat data pegawai...</p>
          )}
        </div>
      </div>
    </>
  );
}

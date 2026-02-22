import { FormEvent, useEffect, useState } from "react";
import { ubahPhotoSendiri } from "../api";
import { DEFAULT_AVATAR_URL, resolvePhotoUrl } from "../photo-url";
import type { UserInfo } from "../types";

interface ProfilePhotoPageProps {
  token: string;
  profile: UserInfo;
  onProfileUpdate: (profile: UserInfo) => void;
}

export default function ProfilePhotoPage({ token, profile, onProfileUpdate }: ProfilePhotoPageProps) {
  const [photoFile, setPhotoFile] = useState<File | null>(null);
  const [namaFile, setNamaFile] = useState("self-photo");
  const [preview, setPreview] = useState<string>(() => resolvePhotoUrl(profile.photo));
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!photoFile) {
      setPreview(resolvePhotoUrl(profile.photo));
      return;
    }

    const objectUrl = URL.createObjectURL(photoFile);
    setPreview(objectUrl);
    return () => URL.revokeObjectURL(objectUrl);
  }, [photoFile, profile.photo]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setMessage(null);

    if (!photoFile) {
      setError("Silakan pilih file image terlebih dahulu.");
      return;
    }

    try {
      const updated = await ubahPhotoSendiri(token, namaFile, photoFile);
      onProfileUpdate(updated);
      setPhotoFile(null);
      setMessage("Foto profil berhasil diperbarui.");
    } catch (err) {
      setError((err as Error).message);
    }
  }

  return (
    <>
      <div className="hr-page-title">
        <h4>Ubah Foto Profil</h4>
        <p className="text-muted mb-0">Upload foto baru untuk avatar akun Anda.</p>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="card">
        <div className="card-body" style={{ maxWidth: "640px" }}>
          <div className="d-flex align-items-center gap-3 mb-3">
            <img
              src={preview}
              alt="Preview"
              className="user-avatar"
              style={{ width: 72, height: 72 }}
              onError={(e) => {
                e.currentTarget.src = DEFAULT_AVATAR_URL;
              }}
            />
            <div>
              <h6 className="mb-1">{profile.namaLengkap}</h6>
              <span className="text-muted">{profile.email}</span>
            </div>
          </div>
          <form onSubmit={handleSubmit}>
            <div className="mb-3">
              <label className="form-label">Nama File</label>
              <input className="form-control" value={namaFile} onChange={(e) => setNamaFile(e.target.value)} />
            </div>
            <div className="mb-3">
              <label className="form-label">File Image</label>
              <input type="file" accept="image/*" className="form-control" onChange={(e) => setPhotoFile(e.target.files?.[0] ?? null)} />
            </div>
            <button className="btn btn-primary" type="submit">Upload Foto</button>
          </form>
        </div>
      </div>
    </>
  );
}

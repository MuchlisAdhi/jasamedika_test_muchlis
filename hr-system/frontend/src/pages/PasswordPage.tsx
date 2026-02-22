import { FormEvent, useState } from "react";
import { ubahPasswordSendiri } from "../api";

interface PasswordPageProps {
  token: string;
}

export default function PasswordPage({ token }: PasswordPageProps) {
  const [passwordAsli, setPasswordAsli] = useState("");
  const [passwordBaru1, setPasswordBaru1] = useState("");
  const [passwordBaru2, setPasswordBaru2] = useState("");
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setMessage(null);
    setError(null);

    if (!passwordAsli.trim() || !passwordBaru1.trim() || !passwordBaru2.trim()) {
      setError("Semua field password wajib diisi.");
      return;
    }

    try {
      const result = await ubahPasswordSendiri(token, { passwordAsli, passwordBaru1, passwordBaru2 });
      setMessage(result.message);
      setPasswordAsli("");
      setPasswordBaru1("");
      setPasswordBaru2("");
    } catch (err) {
      setError((err as Error).message);
    }
  }

  return (
    <>
      <div className="hr-page-title">
        <h4>Ubah Password</h4>
        <p className="text-muted mb-0">Perbarui password akun Anda secara mandiri.</p>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="card">
        <div className="card-body" style={{ maxWidth: "560px" }}>
          <form onSubmit={handleSubmit}>
            <div className="mb-3">
              <label className="form-label">Password Asli</label>
              <input type="password" className="form-control" value={passwordAsli} onChange={(e) => setPasswordAsli(e.target.value)} />
            </div>
            <div className="mb-3">
              <label className="form-label">Password Baru</label>
              <input type="password" className="form-control" value={passwordBaru1} onChange={(e) => setPasswordBaru1(e.target.value)} />
            </div>
            <div className="mb-3">
              <label className="form-label">Konfirmasi Password Baru</label>
              <input type="password" className="form-control" value={passwordBaru2} onChange={(e) => setPasswordBaru2(e.target.value)} />
            </div>
            <button className="btn btn-primary" type="submit">Simpan Password</button>
          </form>
        </div>
      </div>
    </>
  );
}

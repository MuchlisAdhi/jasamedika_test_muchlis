import { FormEvent, useState } from "react";
import { initData, login } from "../api";
import type { UserInfo } from "../types";

interface LoginPageProps {
  onLogin: (token: string, profile: UserInfo) => void;
}

export default function LoginPage({ onLogin }: LoginPageProps) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [namaAdmin, setNamaAdmin] = useState("");
  const [perusahaan, setPerusahaan] = useState("");
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleLogin(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setMessage(null);

    const cleanedEmail = email.trim();
    const cleanedPassword = password.trim();
    if (!cleanedEmail || !cleanedPassword) {
      setError("Email dan password wajib diisi.");
      return;
    }

    try {
      setLoading(true);
      const result = await login({ email: cleanedEmail, password: cleanedPassword });
      onLogin(result.hasil.token, result.hasil.info);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  async function handleInitData(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setMessage(null);

    try {
      setLoading(true);
      const result = await initData({ namaAdmin, perusahaan });
      setEmail(result.email);
      setPassword(result.password);
      setMessage(`Data awal berhasil dibuat. Email: ${result.email} | Password: ${result.password}`);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-main">
      <div className="auth-wrapper v1">
        <div className="auth-form">
          <div className="position-relative">
            <div className="auth-bg">
              <span className="r" />
              <span className="r s" />
              <span className="r s" />
              <span className="r" />
            </div>

            <div className="card">
              <div className="card-body">
                <div className="text-center mb-3">
                  <h4 className="mb-1">Sign In</h4>
                  <p className="text-muted mb-0">Datta Able style login</p>
                </div>

                {message && <div className="alert alert-success">{message}</div>}
                {error && <div className="alert alert-danger">{error}</div>}

                <form onSubmit={handleLogin} className="mb-4">
                  <div className="mb-3">
                    <label className="form-label">Email Address</label>
                    <input
                      className="form-control"
                      value={email}
                      onChange={(event) => setEmail(event.target.value)}
                      placeholder="name@example.com"
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Password</label>
                    <input
                      type="password"
                      className="form-control"
                      value={password}
                      onChange={(event) => setPassword(event.target.value)}
                      placeholder="••••••••"
                    />
                  </div>
                  <div className="d-grid">
                    <button className="btn btn-primary" type="submit" disabled={loading}>
                      {loading ? "Processing..." : "Sign In"}
                    </button>
                  </div>
                </form>

                <div className="saprator mb-3">
                  <span>Init Data</span>
                </div>

                <form onSubmit={handleInitData}>
                  <div className="mb-3">
                    <label className="form-label">Nama Admin</label>
                    <input className="form-control" value={namaAdmin} onChange={(event) => setNamaAdmin(event.target.value)} />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Perusahaan</label>
                    <input className="form-control" value={perusahaan} onChange={(event) => setPerusahaan(event.target.value)} />
                  </div>
                  <div className="d-grid">
                    <button className="btn btn-outline-primary" type="submit" disabled={loading}>
                      {loading ? "Processing..." : "Init Data Perusahaan"}
                    </button>
                  </div>
                </form>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}



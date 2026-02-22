import { FormEvent, useEffect, useMemo, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import {
  adminTambahPegawai,
  adminUbahPegawai,
  getComboDepartemen,
  getComboJabatan,
  getComboJenisKelamin,
  getComboPendidikan,
  getComboUnitKerja,
  getDaftarPegawai
} from "../api";
import { isAdminOrHrd } from "../auth-storage";
import { dateInputToEpoch, epochToDateInput } from "../date-utils";
import type { UserInfo } from "../types";

interface EmployeeFormPageProps {
  token: string;
  profile: UserInfo;
  mode: "add" | "edit";
}

interface FormState {
  idUser?: string;
  namaLengkap: string;
  email: string;
  tempatLahir: string;
  tanggalLahir: string;
  kdJenisKelamin: string;
  kdPendidikan: string;
  kdJabatan: string;
  kdDepartemen: string;
  kdUnitKerja: string;
  password: string;
  passwordC: string;
  nikUser: string;
}

const emptyForm: FormState = {
  namaLengkap: "",
  email: "",
  tempatLahir: "",
  tanggalLahir: "",
  kdJenisKelamin: "",
  kdPendidikan: "",
  kdJabatan: "",
  kdDepartemen: "",
  kdUnitKerja: "",
  password: "",
  passwordC: "",
  nikUser: ""
};

export default function EmployeeFormPage({ token, profile, mode }: EmployeeFormPageProps) {
  const navigate = useNavigate();
  const { id } = useParams();
  const hasAccess = useMemo(() => isAdminOrHrd(profile), [profile]);

  const [formState, setFormState] = useState<FormState>(emptyForm);
  const [comboJabatan, setComboJabatan] = useState<Array<{ kdJabatan: number; namaJabatan: string }>>([]);
  const [comboDepartemen, setComboDepartemen] = useState<Array<{ kdDepartemen: number; namaDepartemen: string }>>([]);
  const [comboUnitKerja, setComboUnitKerja] = useState<Array<{ kdUnitKerja: number; namaUnitKerja: string }>>([]);
  const [comboPendidikan, setComboPendidikan] = useState<Array<{ kdPendidikan: number; namaPendidikan: string }>>([]);
  const [comboJenisKelamin, setComboJenisKelamin] = useState<Array<{ kdJenisKelamin: number; namaJenisKelamin: string }>>([]);

  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!hasAccess) {
      return;
    }

    setLoading(true);
    Promise.all([
      getComboJabatan(token),
      getComboDepartemen(token),
      getComboUnitKerja(token),
      getComboPendidikan(token),
      getComboJenisKelamin(token)
    ])
      .then(([jabatan, departemen, unitKerja, pendidikan, jenisKelamin]) => {
        setComboJabatan(jabatan);
        setComboDepartemen(departemen);
        setComboUnitKerja(unitKerja);
        setComboPendidikan(pendidikan);
        setComboJenisKelamin(jenisKelamin);
      })
      .catch((err) => setError((err as Error).message))
      .finally(() => setLoading(false));
  }, [hasAccess, token]);

  useEffect(() => {
    if (mode !== "edit" || !id || !hasAccess) {
      return;
    }

    getDaftarPegawai(token)
      .then((rows) => {
        const target = rows.find((item) => item.idUser === id);
        if (!target) {
          setError("Data pegawai tidak ditemukan.");
          return;
        }

        setFormState({
          idUser: target.idUser,
          namaLengkap: target.namaLengkap,
          email: target.email,
          tempatLahir: target.tempatLahir,
          tanggalLahir: epochToDateInput(target.tanggalLahir),
          kdJenisKelamin: String(target.kdJenisKelamin),
          kdPendidikan: String(target.kdPendidikan),
          kdJabatan: String(target.kdJabatan),
          kdDepartemen: String(target.kdDepartemen),
          kdUnitKerja: String(target.kdUnitKerja),
          password: "",
          passwordC: "",
          nikUser: target.nikUser
        });
      })
      .catch((err) => setError((err as Error).message));
  }, [mode, id, hasAccess, token]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setMessage(null);
    setError(null);

    const payload: Record<string, string | number> = {
      namaLengkap: formState.namaLengkap,
      email: formState.email,
      tempatLahir: formState.tempatLahir,
      tanggalLahir: dateInputToEpoch(formState.tanggalLahir),
      kdJenisKelamin: Number(formState.kdJenisKelamin),
      kdPendidikan: Number(formState.kdPendidikan),
      kdJabatan: Number(formState.kdJabatan),
      kdDepartemen: Number(formState.kdDepartemen),
      kdUnitKerja: Number(formState.kdUnitKerja),
      nikUser: formState.nikUser,
      password: formState.password,
      passwordC: formState.passwordC
    };

    try {
      if (mode === "add") {
        await adminTambahPegawai(token, payload);
        setMessage("Pegawai berhasil ditambahkan.");
        setTimeout(() => navigate("/pegawai"), 700);
      } else {
        payload.idUser = formState.idUser ?? id ?? "";
        if (!formState.password) {
          delete payload.password;
          delete payload.passwordC;
        }
        await adminUbahPegawai(token, payload);
        setMessage("Data pegawai berhasil diubah.");
        setTimeout(() => navigate("/pegawai"), 700);
      }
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
          <h4>{mode === "add" ? "Tambah Pegawai" : "Edit Pegawai"}</h4>
        </div>
        <Link to={mode === "edit" && id ? `/pegawai/${id}` : "/pegawai"} className="btn btn-light">Kembali</Link>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="card">
        <div className="card-body">
          {loading ? (
            <p>Memuat data master...</p>
          ) : (
            <form onSubmit={handleSubmit}>
              <div className="row g-3">
                <div className="col-md-6"><label className="form-label">Nama Lengkap</label><input className="form-control" value={formState.namaLengkap} onChange={(e) => setFormState({ ...formState, namaLengkap: e.target.value })} /></div>
                <div className="col-md-6"><label className="form-label">Email</label><input className="form-control" value={formState.email} onChange={(e) => setFormState({ ...formState, email: e.target.value })} /></div>
                <div className="col-md-6"><label className="form-label">Tempat Lahir</label><input className="form-control" value={formState.tempatLahir} onChange={(e) => setFormState({ ...formState, tempatLahir: e.target.value })} /></div>
                <div className="col-md-6"><label className="form-label">Tanggal Lahir</label><input type="date" className="form-control" value={formState.tanggalLahir} onChange={(e) => setFormState({ ...formState, tanggalLahir: e.target.value })} /></div>
                <div className="col-md-6"><label className="form-label">NIK</label><input className="form-control" value={formState.nikUser} onChange={(e) => setFormState({ ...formState, nikUser: e.target.value })} /></div>
                <div className="col-md-6"><label className="form-label">Jabatan</label><select className="form-select" value={formState.kdJabatan} onChange={(e) => setFormState({ ...formState, kdJabatan: e.target.value })}><option value="">Pilih</option>{comboJabatan.map((i) => <option key={i.kdJabatan} value={i.kdJabatan}>{i.namaJabatan}</option>)}</select></div>
                <div className="col-md-6"><label className="form-label">Departemen</label><select className="form-select" value={formState.kdDepartemen} onChange={(e) => setFormState({ ...formState, kdDepartemen: e.target.value })}><option value="">Pilih</option>{comboDepartemen.map((i) => <option key={i.kdDepartemen} value={i.kdDepartemen}>{i.namaDepartemen}</option>)}</select></div>
                <div className="col-md-6"><label className="form-label">Unit Kerja</label><select className="form-select" value={formState.kdUnitKerja} onChange={(e) => setFormState({ ...formState, kdUnitKerja: e.target.value })}><option value="">Pilih</option>{comboUnitKerja.map((i) => <option key={i.kdUnitKerja} value={i.kdUnitKerja}>{i.namaUnitKerja}</option>)}</select></div>
                <div className="col-md-6"><label className="form-label">Jenis Kelamin</label><select className="form-select" value={formState.kdJenisKelamin} onChange={(e) => setFormState({ ...formState, kdJenisKelamin: e.target.value })}><option value="">Pilih</option>{comboJenisKelamin.map((i) => <option key={i.kdJenisKelamin} value={i.kdJenisKelamin}>{i.namaJenisKelamin}</option>)}</select></div>
                <div className="col-md-6"><label className="form-label">Pendidikan</label><select className="form-select" value={formState.kdPendidikan} onChange={(e) => setFormState({ ...formState, kdPendidikan: e.target.value })}><option value="">Pilih</option>{comboPendidikan.map((i) => <option key={i.kdPendidikan} value={i.kdPendidikan}>{i.namaPendidikan}</option>)}</select></div>
                <div className="col-md-6"><label className="form-label">Password {mode === "edit" ? "(opsional)" : ""}</label><input type="password" className="form-control" value={formState.password} onChange={(e) => setFormState({ ...formState, password: e.target.value })} /></div>
                <div className="col-md-6"><label className="form-label">Konfirmasi Password</label><input type="password" className="form-control" value={formState.passwordC} onChange={(e) => setFormState({ ...formState, passwordC: e.target.value })} /></div>
              </div>

              <div className="d-flex justify-content-end gap-2 mt-4">
                <Link to={mode === "edit" && id ? `/pegawai/${id}` : "/pegawai"} className="btn btn-light">Batal</Link>
                <button type="submit" className="btn btn-primary">Simpan</button>
              </div>
            </form>
          )}
        </div>
      </div>
    </>
  );
}

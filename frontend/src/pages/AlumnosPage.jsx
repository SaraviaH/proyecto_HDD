import { useEffect, useState } from 'react';
import { Pencil, Plus, Search, Trash2, UserX, X } from 'lucide-react';
import {
  actualizarAlumno,
  crearAlumno,
  desactivarAlumno,
  eliminarAlumno,
  listarAlumnos,
} from '../api/alumnosApi';
import { useAuth } from '../context/AuthContext';

const EMPTY_FORM = {
  codigo: '',
  nombres: '',
  apellidos: '',
  dni: '',
  correo: '',
  carrera: '',
  ciclo: 1,
  estado: 'ACTIVO',
};

export default function AlumnosPage() {
  const { isAdmin } = useAuth();
  const [pageData, setPageData] = useState({ contenido: [], pagina: 0, totalPaginas: 0, totalElementos: 0 });
  const [termino, setTermino] = useState('');
  const [carrera, setCarrera] = useState('');
  const [estado, setEstado] = useState('');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);

  async function cargar(targetPage = page) {
    setLoading(true);
    setError('');
    try {
      const data = await listarAlumnos({ termino, carrera, estado, page: targetPage, size: 10 });
      setPageData(data);
    } catch (err) {
      setError(err.message || 'Error al cargar alumnos');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    cargar(page);
  }, [page, estado]);

  function handleBuscar(e) {
    e.preventDefault();
    setPage(0);
    cargar(0);
  }

  function abrirCrear() {
    setEditingId(null);
    setForm(EMPTY_FORM);
    setError('');
    setModalOpen(true);
  }

  function abrirEditar(alumno) {
    setEditingId(alumno.id);
    setForm({
      codigo: alumno.codigo,
      nombres: alumno.nombres,
      apellidos: alumno.apellidos,
      dni: alumno.dni,
      correo: alumno.correo,
      carrera: alumno.carrera,
      ciclo: alumno.ciclo,
      estado: alumno.estado,
    });
    setError('');
    setModalOpen(true);
  }

  async function handleGuardar(e) {
    e.preventDefault();
    setSaving(true);
    setError('');
    setSuccess('');
    try {
      const payload = { ...form, ciclo: Number(form.ciclo) };
      if (editingId) {
        await actualizarAlumno(editingId, payload);
        setSuccess('Alumno actualizado correctamente.');
      } else {
        await crearAlumno(payload);
        setSuccess('Alumno registrado correctamente.');
      }
      setModalOpen(false);
      cargar(page);
    } catch (err) {
      setError(err.message || 'No se pudo guardar el alumno');
    } finally {
      setSaving(false);
    }
  }

  async function handleDesactivar(alumno) {
    setError('');
    setSuccess('');
    try {
      await desactivarAlumno(alumno.id);
      setSuccess(`Alumno ${alumno.codigo} desactivado.`);
      cargar(page);
    } catch (err) {
      setError(err.message || 'No se pudo desactivar el alumno');
    }
  }

  async function handleEliminar(alumno) {
    if (!window.confirm(`¿Eliminar definitivamente al alumno ${alumno.codigo}?`)) return;
    setError('');
    setSuccess('');
    try {
      await eliminarAlumno(alumno.id);
      setSuccess(`Alumno ${alumno.codigo} eliminado definitivamente.`);
      cargar(page);
    } catch (err) {
      setError(err.message || 'No se pudo eliminar el alumno');
    }
  }

  return (
    <div>
      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card">
        <div className="card-header">
          <h3>Directorio de Alumnos ({pageData.totalElementos})</h3>
          <button type="button" className="btn btn-primary" onClick={abrirCrear}>
            <Plus size={16} />
            <span>Nuevo Alumno</span>
          </button>
        </div>

        <form className="toolbar" onSubmit={handleBuscar}>
          <input
            type="text"
            className="input"
            placeholder="Buscar por código, DNI o nombre..."
            value={termino}
            onChange={(e) => setTermino(e.target.value)}
            style={{ minWidth: 230 }}
          />
          <input
            type="text"
            className="input"
            placeholder="Filtrar por carrera..."
            value={carrera}
            onChange={(e) => setCarrera(e.target.value)}
          />
          <select
            className="select"
            value={estado}
            onChange={(e) => {
              setEstado(e.target.value);
              setPage(0);
            }}
          >
            <option value="">Todos los estados</option>
            <option value="ACTIVO">Activo</option>
            <option value="INACTIVO">Inactivo</option>
          </select>
          <button type="submit" className="btn btn-secondary">
            <Search size={15} />
            <span>Buscar</span>
          </button>
        </form>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Código</th>
                <th>Apellidos y Nombres</th>
                <th>DNI</th>
                <th>Correo</th>
                <th>Carrera</th>
                <th>Ciclo</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {!loading && pageData.contenido.length === 0 ? (
                <tr>
                  <td colSpan="8" className="empty-state">
                    No se encontraron alumnos registrados.
                  </td>
                </tr>
              ) : (
                pageData.contenido.map((a) => (
                  <tr key={a.id}>
                    <td><strong>{a.codigo}</strong></td>
                    <td>{a.apellidos}, {a.nombres}</td>
                    <td>{a.dni}</td>
                    <td>{a.correo}</td>
                    <td>{a.carrera}</td>
                    <td>{a.ciclo}°</td>
                    <td>
                      <span className={`badge ${a.estado === 'ACTIVO' ? 'badge-success' : 'badge-danger'}`}>
                        {a.estado}
                      </span>
                    </td>
                    <td>
                      <div className="actions-cell">
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => abrirEditar(a)}
                          title="Editar"
                        >
                          <Pencil size={14} />
                        </button>
                        {a.estado === 'ACTIVO' && (
                          <button
                            type="button"
                            className="btn btn-secondary btn-sm"
                            onClick={() => handleDesactivar(a)}
                            title="Desactivar"
                          >
                            <UserX size={14} />
                          </button>
                        )}
                        {isAdmin && a.estado === 'INACTIVO' && (
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={() => handleEliminar(a)}
                            title="Eliminar definitivamente"
                          >
                            <Trash2 size={14} />
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        <div className="pagination">
          <span>
            Página {pageData.totalPaginas === 0 ? 0 : pageData.pagina + 1} de {pageData.totalPaginas}
          </span>
          <div className="pagination-buttons">
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              disabled={page <= 0}
              onClick={() => setPage((p) => p - 1)}
            >
              Anterior
            </button>
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              disabled={pageData.ultima || pageData.totalPaginas === 0}
              onClick={() => setPage((p) => p + 1)}
            >
              Siguiente
            </button>
          </div>
        </div>
      </div>

      {modalOpen && (
        <div className="modal-backdrop">
          <div className="modal">
            <div className="modal-header">
              <h3>{editingId ? 'Editar Alumno' : 'Registrar Alumno'}</h3>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => setModalOpen(false)}>
                <X size={16} />
              </button>
            </div>
            <form onSubmit={handleGuardar}>
              <div className="modal-body">
                <div className="form-grid">
                  <div className="form-group">
                    <label>Código</label>
                    <input
                      className="input"
                      value={form.codigo}
                      onChange={(e) => setForm({ ...form, codigo: e.target.value })}
                      placeholder="U2026001"
                      required
                    />
                  </div>
                  <div className="form-group">
                    <label>DNI</label>
                    <input
                      className="input"
                      value={form.dni}
                      onChange={(e) => setForm({ ...form, dni: e.target.value })}
                      placeholder="8 a 15 dígitos"
                      required
                    />
                  </div>
                  <div className="form-group">
                    <label>Nombres</label>
                    <input
                      className="input"
                      value={form.nombres}
                      onChange={(e) => setForm({ ...form, nombres: e.target.value })}
                      required
                    />
                  </div>
                  <div className="form-group">
                    <label>Apellidos</label>
                    <input
                      className="input"
                      value={form.apellidos}
                      onChange={(e) => setForm({ ...form, apellidos: e.target.value })}
                      required
                    />
                  </div>
                  <div className="form-group">
                    <label>Correo</label>
                    <input
                      type="email"
                      className="input"
                      value={form.correo}
                      onChange={(e) => setForm({ ...form, correo: e.target.value })}
                      required
                    />
                  </div>
                  <div className="form-group">
                    <label>Carrera</label>
                    <input
                      className="input"
                      value={form.carrera}
                      onChange={(e) => setForm({ ...form, carrera: e.target.value })}
                      required
                    />
                  </div>
                  <div className="form-group">
                    <label>Ciclo (1 - 12)</label>
                    <input
                      type="number"
                      min="1"
                      max="12"
                      className="input"
                      value={form.ciclo}
                      onChange={(e) => setForm({ ...form, ciclo: e.target.value })}
                      required
                    />
                  </div>
                  <div className="form-group">
                    <label>Estado</label>
                    <select
                      className="select"
                      value={form.estado}
                      onChange={(e) => setForm({ ...form, estado: e.target.value })}
                    >
                      <option value="ACTIVO">ACTIVO</option>
                      <option value="INACTIVO">INACTIVO</option>
                    </select>
                  </div>
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>
                  Cancelar
                </button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Guardando...' : 'Guardar'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

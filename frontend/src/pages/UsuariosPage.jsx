import { useEffect, useState } from 'react';
import { Pencil, Plus, UserCheck, UserX, X } from 'lucide-react';
import {
  activarUsuario,
  actualizarUsuario,
  crearUsuario,
  desactivarUsuario,
  listarUsuarios,
} from '../api/usuariosApi';

const EMPTY_FORM = {
  username: '',
  nombreCompleto: '',
  email: '',
  password: '',
  rol: 'OPERADOR',
};

export default function UsuariosPage() {
  const [pageData, setPageData] = useState({ contenido: [], pagina: 0, totalPaginas: 0, totalElementos: 0 });
  const [activoFiltro, setActivoFiltro] = useState('');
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
      const data = await listarUsuarios({ activo: activoFiltro, page: targetPage, size: 10 });
      setPageData(data);
    } catch (err) {
      setError(err.message || 'Error al cargar usuarios');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    cargar(page);
  }, [page, activoFiltro]);

  function abrirCrear() {
    setEditingId(null);
    setForm(EMPTY_FORM);
    setError('');
    setModalOpen(true);
  }

  function abrirEditar(u) {
    setEditingId(u.id);
    setForm({
      username: u.username,
      nombreCompleto: u.nombreCompleto,
      email: u.email,
      password: '',
      rol: u.rol,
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
      if (editingId) {
        const payload = {
          nombreCompleto: form.nombreCompleto,
          email: form.email,
          rol: form.rol,
          ...(form.password.trim() ? { nuevaPassword: form.password } : {}),
        };
        await actualizarUsuario(editingId, payload);
        setSuccess('Usuario actualizado correctamente.');
      } else {
        await crearUsuario({
          username: form.username,
          nombreCompleto: form.nombreCompleto,
          email: form.email,
          password: form.password,
          rol: form.rol,
        });
        setSuccess('Usuario creado correctamente.');
      }
      setModalOpen(false);
      cargar(page);
    } catch (err) {
      setError(err.message || 'No se pudo guardar el usuario');
    } finally {
      setSaving(false);
    }
  }

  async function handleToggleEstado(u) {
    setError('');
    setSuccess('');
    try {
      if (u.activo) {
        await desactivarUsuario(u.id);
        setSuccess(`Cuenta @${u.username} desactivada.`);
      } else {
        await activarUsuario(u.id);
        setSuccess(`Cuenta @${u.username} activada.`);
      }
      cargar(page);
    } catch (err) {
      setError(err.message || 'No se pudo cambiar el estado del usuario');
    }
  }

  return (
    <div>
      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card">
        <div className="card-header">
          <h3>Cuentas de Usuario ({pageData.totalElementos})</h3>
          <button type="button" className="btn btn-primary" onClick={abrirCrear}>
            <Plus size={16} />
            <span>Nuevo Usuario</span>
          </button>
        </div>

        <div className="toolbar">
          <select
            className="select"
            value={activoFiltro}
            onChange={(e) => {
              setActivoFiltro(e.target.value);
              setPage(0);
            }}
          >
            <option value="">Todos los estados</option>
            <option value="true">Activos</option>
            <option value="false">Inactivos</option>
          </select>
        </div>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Usuario</th>
                <th>Nombre Completo</th>
                <th>Correo</th>
                <th>Rol</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {!loading && pageData.contenido.length === 0 ? (
                <tr>
                  <td colSpan="6" className="empty-state">
                    No se encontraron usuarios.
                  </td>
                </tr>
              ) : (
                pageData.contenido.map((u) => (
                  <tr key={u.id}>
                    <td><strong>@{u.username}</strong></td>
                    <td>{u.nombreCompleto}</td>
                    <td>{u.email}</td>
                    <td>
                      <span className={`badge ${u.rol === 'ADMIN' ? 'badge-info' : 'badge-warning'}`}>
                        {u.rol}
                      </span>
                    </td>
                    <td>
                      <span className={`badge ${u.activo ? 'badge-success' : 'badge-danger'}`}>
                        {u.activo ? 'ACTIVO' : 'INACTIVO'}
                      </span>
                    </td>
                    <td>
                      <div className="actions-cell">
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => abrirEditar(u)}
                          title="Editar"
                        >
                          <Pencil size={14} />
                        </button>
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => handleToggleEstado(u)}
                          title={u.activo ? 'Desactivar' : 'Activar'}
                        >
                          {u.activo ? <UserX size={14} /> : <UserCheck size={14} />}
                        </button>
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
              <h3>{editingId ? 'Editar Usuario' : 'Crear Usuario'}</h3>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => setModalOpen(false)}>
                <X size={16} />
              </button>
            </div>
            <form onSubmit={handleGuardar}>
              <div className="modal-body">
                {!editingId && (
                  <div className="form-group">
                    <label>Nombre de usuario</label>
                    <input
                      className="input"
                      value={form.username}
                      onChange={(e) => setForm({ ...form, username: e.target.value })}
                      required
                    />
                  </div>
                )}
                <div className="form-group">
                  <label>Nombre completo</label>
                  <input
                    className="input"
                    value={form.nombreCompleto}
                    onChange={(e) => setForm({ ...form, nombreCompleto: e.target.value })}
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Correo electrónico</label>
                  <input
                    type="email"
                    className="input"
                    value={form.email}
                    onChange={(e) => setForm({ ...form, email: e.target.value })}
                    required
                  />
                </div>
                <div className="form-grid">
                  <div className="form-group">
                    <label>Rol</label>
                    <select
                      className="select"
                      value={form.rol}
                      onChange={(e) => setForm({ ...form, rol: e.target.value })}
                    >
                      <option value="OPERADOR">OPERADOR</option>
                      <option value="ADMIN">ADMIN</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label>{editingId ? 'Nueva contraseña (opcional)' : 'Contraseña (mín. 8)'}</label>
                    <input
                      type="password"
                      className="input"
                      value={form.password}
                      onChange={(e) => setForm({ ...form, password: e.target.value })}
                      required={!editingId}
                      minLength={editingId ? undefined : 8}
                    />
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

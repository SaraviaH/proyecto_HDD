import { useEffect, useState } from 'react';
import { RefreshCw } from 'lucide-react';
import { listarAuditoria } from '../api/auditoriaApi';

const BADGE_ACCION = {
  LOGIN: 'badge-info',
  CREAR: 'badge-success',
  EDITAR: 'badge-warning',
  ELIMINAR: 'badge-danger',
};

function formatearFecha(iso) {
  if (!iso) return '—';
  return new Date(iso).toLocaleString('es-PE', {
    dateStyle: 'short',
    timeStyle: 'medium',
  });
}

export default function AuditoriaPage() {
  const [pageData, setPageData] = useState({ contenido: [], pagina: 0, totalPaginas: 0, totalElementos: 0 });
  const [modulo, setModulo] = useState('');
  const [accion, setAccion] = useState('');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  async function cargar(targetPage = page) {
    setLoading(true);
    setError('');
    try {
      const data = await listarAuditoria({ modulo, accion, page: targetPage, size: 15 });
      setPageData(data);
    } catch (err) {
      setError(err.message || 'No se pudo cargar la auditoría');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    cargar(page);
  }, [page, modulo, accion]);

  return (
    <div>
      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h3>Historial Cronológico de Auditoría ({pageData.totalElementos})</h3>
          <button
            type="button"
            className="btn btn-secondary btn-sm"
            onClick={() => cargar(page)}
            disabled={loading}
          >
            <RefreshCw size={14} />
            <span>{loading ? 'Cargando...' : 'Actualizar'}</span>
          </button>
        </div>

        <div className="toolbar">
          <select
            className="select"
            value={modulo}
            onChange={(e) => {
              setModulo(e.target.value);
              setAccion('');
              setPage(0);
            }}
          >
            <option value="">Todos los módulos</option>
            <option value="AUTENTICACION">AUTENTICACION</option>
            <option value="USUARIOS">USUARIOS</option>
            <option value="ALUMNOS">ALUMNOS</option>
          </select>

          <select
            className="select"
            value={accion}
            onChange={(e) => {
              setAccion(e.target.value);
              setModulo('');
              setPage(0);
            }}
          >
            <option value="">Todas las acciones</option>
            <option value="LOGIN">LOGIN</option>
            <option value="CREAR">CREAR</option>
            <option value="EDITAR">EDITAR</option>
            <option value="ELIMINAR">ELIMINAR</option>
          </select>
        </div>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Fecha y hora</th>
                <th>Usuario</th>
                <th>Acción</th>
                <th>Módulo</th>
                <th>Registro ID</th>
                <th>Detalle</th>
              </tr>
            </thead>
            <tbody>
              {!loading && pageData.contenido.length === 0 ? (
                <tr>
                  <td colSpan="7" className="empty-state">
                    No hay eventos de auditoría para el filtro seleccionado.
                  </td>
                </tr>
              ) : (
                pageData.contenido.map((ev) => (
                  <tr key={ev.id}>
                    <td>#{ev.id}</td>
                    <td>{formatearFecha(ev.fechaHora)}</td>
                    <td><strong>@{ev.username}</strong></td>
                    <td>
                      <span className={`badge ${BADGE_ACCION[ev.accion] || 'badge-info'}`}>
                        {ev.accion}
                      </span>
                    </td>
                    <td>{ev.modulo}</td>
                    <td>{ev.registroId ?? '—'}</td>
                    <td>{ev.detalle || '—'}</td>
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
    </div>
  );
}

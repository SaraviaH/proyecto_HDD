import { useEffect, useState } from 'react';
import { RefreshCw, UserCheck, UserX, Users } from 'lucide-react';
import { obtenerResumenDashboard } from '../api/dashboardApi';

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

export default function DashboardPage() {
  const [resumen, setResumen] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  async function cargarResumen() {
    setLoading(true);
    setError('');
    try {
      const data = await obtenerResumenDashboard();
      setResumen(data);
    } catch (err) {
      setError(err.message || 'No se pudo cargar el resumen');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    cargarResumen();
  }, []);

  return (
    <div>
      {error && <div className="alert alert-error">{error}</div>}

      <div className="kpi-grid">
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Usuarios Activos</div>
            <div className="kpi-value">{resumen ? resumen.totalUsuariosActivos : '—'}</div>
          </div>
          <div className="kpi-icon blue">
            <Users size={22} />
          </div>
        </div>

        <div className="kpi-card">
          <div>
            <div className="kpi-label">Alumnos Activos</div>
            <div className="kpi-value">{resumen ? resumen.totalAlumnosActivos : '—'}</div>
          </div>
          <div className="kpi-icon green">
            <UserCheck size={22} />
          </div>
        </div>

        <div className="kpi-card">
          <div>
            <div className="kpi-label">Alumnos Inactivos</div>
            <div className="kpi-value">{resumen ? resumen.totalAlumnosInactivos : '—'}</div>
          </div>
          <div className="kpi-icon amber">
            <UserX size={22} />
          </div>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h3>Últimas Acciones Registradas</h3>
          <button
            type="button"
            className="btn btn-secondary btn-sm"
            onClick={cargarResumen}
            disabled={loading}
          >
            <RefreshCw size={14} />
            <span>{loading ? 'Actualizando...' : 'Actualizar'}</span>
          </button>
        </div>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Fecha y hora</th>
                <th>Usuario</th>
                <th>Acción</th>
                <th>Módulo</th>
                <th>Detalle</th>
              </tr>
            </thead>
            <tbody>
              {!loading && (!resumen?.ultimasAcciones || resumen.ultimasAcciones.length === 0) ? (
                <tr>
                  <td colSpan="5" className="empty-state">
                    No existen registros recientes de actividad.
                  </td>
                </tr>
              ) : (
                (resumen?.ultimasAcciones || []).map((item) => (
                  <tr key={item.id}>
                    <td>{formatearFecha(item.fechaHora)}</td>
                    <td>
                      <strong>{item.username}</strong>
                    </td>
                    <td>
                      <span className={`badge ${BADGE_ACCION[item.accion] || 'badge-info'}`}>
                        {item.accion}
                      </span>
                    </td>
                    <td>{item.modulo}</td>
                    <td>{item.detalle || '—'}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

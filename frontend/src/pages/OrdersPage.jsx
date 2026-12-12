import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiRequest } from '../api';
import { useStore } from '../context/StoreContext';

export default function OrdersPage() {
  const { user, authReady } = useStore();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!authReady) return;
    if (!user) {
      setLoading(false);
      return;
    }
    apiRequest('/orders')
      .then(setOrders)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [user, authReady]);

  if (!authReady || loading) {
    return (
      <div className="container page">
        <p style={{ color: 'var(--muted)' }}>Loading orders...</p>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="container page">
        <div className="empty-state card">
          <h2>Sign in to view your orders</h2>
          <Link to="/login?redirect=/orders" className="btn btn-primary" style={{ marginTop: 16 }}>
            Sign In
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container page">
      <h1 style={{ fontSize: 24, marginBottom: 20 }}>Your Orders</h1>

      {error && <div className="alert alert-error">{error}</div>}

      {orders.length === 0 ? (
        <div className="empty-state card">
          <h2>No orders yet</h2>
          <p>Once you place an order, it will appear here.</p>
          <Link to="/" className="btn btn-primary" style={{ marginTop: 16 }}>
            Shop Now
          </Link>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
          {orders.map((order) => (
            <div key={order.id} className="card">
              <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', gap: 12, marginBottom: 14 }}>
                <div>
                  <strong>{order.orderNumber}</strong>
                  <div style={{ fontSize: 13, color: 'var(--muted)' }}>
                    {new Date(order.createdAt).toLocaleString()} · {order.shippingAddress}
                  </div>
                </div>
                <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                  <span className="status-badge">{order.status}</span>
                  <strong>${Number(order.totalAmount).toFixed(2)}</strong>
                </div>
              </div>

              {order.items.map((item, idx) => (
                <div key={idx} className="summary-row" style={{ marginBottom: 6 }}>
                  <span>
                    {item.productName} (Size {item.size}) × {item.quantity}
                  </span>
                  <span>${Number(item.lineTotal).toFixed(2)}</span>
                </div>
              ))}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

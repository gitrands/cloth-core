import { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { apiRequest } from '../api';

export default function OrderConfirmedPage() {
  const { id } = useParams();
  const location = useLocation();
  const [order, setOrder] = useState(location.state?.order || null);
  const [loading, setLoading] = useState(!location.state?.order);
  const [error, setError] = useState('');

  useEffect(() => {
    if (order) return;
    apiRequest(`/orders/${id}`)
      .then(setOrder)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [id, order]);

  if (loading) {
    return (
      <div className="container page">
        <p style={{ color: 'var(--muted)' }}>Loading confirmation...</p>
      </div>
    );
  }

  if (error || !order) {
    return (
      <div className="container page">
        <div className="alert alert-error">{error || 'Order not found'}</div>
        <Link to="/" className="btn btn-primary">
          Back to Store
        </Link>
      </div>
    );
  }

  return (
    <div className="container page">
      <div className="card confirmed-box">
        <div className="confirmed-icon">✓</div>
        <h1 style={{ fontSize: 26, marginBottom: 6 }}>Order Confirmed</h1>
        <p style={{ color: 'var(--muted)', marginBottom: 14 }}>
          Thank you for your purchase. Your dummy payment was accepted and your order is confirmed.
        </p>

        <div style={{ display: 'flex', justifyContent: 'center', gap: 10, marginBottom: 24 }}>
          <span className="status-badge">Order {order.orderNumber}</span>
          <span className="status-badge">Payment: {order.paymentStatus}</span>
        </div>

        <div style={{ textAlign: 'left', borderTop: '1px solid var(--border)', paddingTop: 18 }}>
          <div style={{ fontSize: 13, color: 'var(--muted)', marginBottom: 12 }}>
            Shipping to: <strong style={{ color: 'var(--text)' }}>{order.shippingAddress}</strong>
          </div>

          {order.items.map((item, idx) => (
            <div key={idx} className="summary-row">
              <span>
                {item.productName} (Size {item.size}) × {item.quantity}
              </span>
              <span>${Number(item.lineTotal).toFixed(2)}</span>
            </div>
          ))}

          <div className="summary-row summary-total">
            <span>Total Paid</span>
            <span>${Number(order.totalAmount).toFixed(2)}</span>
          </div>
        </div>

        <div style={{ display: 'flex', gap: 12, justifyContent: 'center', marginTop: 24 }}>
          <Link to="/" className="btn btn-primary">
            Continue Shopping
          </Link>
          <Link to="/orders" className="btn btn-outline">
            View All Orders
          </Link>
        </div>
      </div>
    </div>
  );
}

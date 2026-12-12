import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useStore } from '../context/StoreContext';

export default function CheckoutPage() {
  const { user, authReady, cart, checkout } = useStore();
  const navigate = useNavigate();

  const [shippingAddress, setShippingAddress] = useState('221B Baker Street, New York, NY 10001');
  const [paying, setPaying] = useState(false);
  const [error, setError] = useState('');

  if (!authReady) {
    return (
      <div className="container page">
        <p style={{ color: 'var(--muted)' }}>Loading...</p>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="container page">
        <div className="empty-state card">
          <h2>Sign in to checkout</h2>
          <Link to="/login?redirect=/checkout" className="btn btn-primary" style={{ marginTop: 16 }}>
            Sign In
          </Link>
        </div>
      </div>
    );
  }

  if (cart.items.length === 0) {
    return (
      <div className="container page">
        <div className="empty-state card">
          <h2>Nothing to check out</h2>
          <p>Add some items to your cart first.</p>
          <Link to="/" className="btn btn-primary" style={{ marginTop: 16 }}>
            Browse Catalog
          </Link>
        </div>
      </div>
    );
  }

  const handlePay = async (e) => {
    e.preventDefault();
    setPaying(true);
    setError('');
    try {
      const order = await checkout(shippingAddress);
      navigate(`/orders/${order.id}/confirmed`, { state: { order } });
    } catch (err) {
      setError(err.message);
      setPaying(false);
    }
  };

  return (
    <div className="container page">
      <Link to="/cart" className="back-link">
        ← Back to cart
      </Link>
      <h1 style={{ fontSize: 24, marginBottom: 20 }}>Checkout</h1>

      {error && <div className="alert alert-error">{error}</div>}

      <form className="two-col" onSubmit={handlePay}>
        <div className="card">
          <h2 style={{ fontSize: 18, marginBottom: 14 }}>Delivery Details</h2>
          <div className="form-group">
            <label htmlFor="shippingAddress">Shipping Address</label>
            <input
              id="shippingAddress"
              type="text"
              className="form-input"
              value={shippingAddress}
              onChange={(e) => setShippingAddress(e.target.value)}
              required
            />
          </div>

          <h2 style={{ fontSize: 18, margin: '24px 0 12px' }}>Dummy Payment</h2>
          <div className="dummy-pay-box">
            <strong>Test Mode:</strong> No real card or payment details are required. Clicking{' '}
            <strong>Pay</strong> will immediately complete the dummy payment and confirm your order.
          </div>

          <button type="submit" className="btn btn-primary btn-full" disabled={paying}>
            {paying ? 'Processing Payment...' : `Pay $${Number(cart.subtotal).toFixed(2)}`}
          </button>
        </div>

        <div className="card">
          <h2 style={{ fontSize: 18, marginBottom: 14 }}>Order Summary</h2>
          {cart.items.map((item) => (
            <div key={item.id} className="summary-row">
              <span>
                {item.productName} ({item.size}) × {item.quantity}
              </span>
              <span>${Number(item.lineTotal).toFixed(2)}</span>
            </div>
          ))}
          <div className="summary-row summary-total">
            <span>Total Due</span>
            <span>${Number(cart.subtotal).toFixed(2)}</span>
          </div>
        </div>
      </form>
    </div>
  );
}

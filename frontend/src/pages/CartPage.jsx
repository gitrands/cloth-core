import { Link, useNavigate } from 'react-router-dom';
import { useStore } from '../context/StoreContext';

export default function CartPage() {
  const { user, authReady, cart, updateCartItem, removeCartItem } = useStore();
  const navigate = useNavigate();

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
          <h2>Sign in to view your cart</h2>
          <p>Your shopping bag is saved to your account.</p>
          <Link to="/login?redirect=/cart" className="btn btn-primary" style={{ marginTop: 16 }}>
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
          <h2>Your cart is empty</h2>
          <p>Explore our men&apos;s collection and add items to get started.</p>
          <Link to="/" className="btn btn-primary" style={{ marginTop: 16 }}>
            Browse Catalog
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container page">
      <h1 style={{ fontSize: 24, marginBottom: 20 }}>Your Cart ({cart.totalItems})</h1>

      <div className="two-col">
        <div className="card">
          {cart.items.map((item) => (
            <div key={item.id} className="cart-item">
              <Link to={`/products/${item.productId}`}>
                <img src={item.imageUrl} alt={item.productName} className="cart-thumb" />
              </Link>
              <div className="cart-item-info">
                <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12 }}>
                  <Link to={`/products/${item.productId}`} style={{ fontWeight: 600 }}>
                    {item.productName}
                  </Link>
                  <span style={{ fontWeight: 600 }}>${Number(item.lineTotal).toFixed(2)}</span>
                </div>
                <div style={{ fontSize: 13, color: 'var(--muted)' }}>
                  Size: {item.size} · {item.color} · ${Number(item.unitPrice).toFixed(2)} each
                </div>

                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginTop: 'auto', paddingTop: 10 }}>
                  <div className="qty-row" style={{ marginTop: 0 }}>
                    <button
                      type="button"
                      className="qty-btn"
                      onClick={() =>
                        item.quantity > 1
                          ? updateCartItem(item.id, item.quantity - 1)
                          : removeCartItem(item.id)
                      }
                    >
                      −
                    </button>
                    <span className="qty-value">{item.quantity}</span>
                    <button
                      type="button"
                      className="qty-btn"
                      onClick={() => updateCartItem(item.id, item.quantity + 1)}
                    >
                      +
                    </button>
                  </div>
                  <button
                    type="button"
                    className="btn btn-ghost btn-sm"
                    onClick={() => removeCartItem(item.id)}
                  >
                    Remove
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>

        <div className="card">
          <h2 style={{ fontSize: 18, marginBottom: 16 }}>Order Summary</h2>
          <div className="summary-row">
            <span>Items ({cart.totalItems})</span>
            <span>${Number(cart.subtotal).toFixed(2)}</span>
          </div>
          <div className="summary-row">
            <span>Shipping</span>
            <span>Free</span>
          </div>
          <div className="summary-row summary-total">
            <span>Total</span>
            <span>${Number(cart.subtotal).toFixed(2)}</span>
          </div>

          <button
            type="button"
            className="btn btn-primary btn-full"
            style={{ marginTop: 16 }}
            onClick={() => navigate('/checkout')}
          >
            Proceed to Checkout
          </button>
        </div>
      </div>
    </div>
  );
}

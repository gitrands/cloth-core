import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { apiRequest } from '../api';
import { useStore } from '../context/StoreContext';

export default function ProductPreviewPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, addToCart } = useStore();

  const [product, setProduct] = useState(null);
  const [size, setSize] = useState('');
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [addedMsg, setAddedMsg] = useState('');

  useEffect(() => {
    setLoading(true);
    setError('');
    setAddedMsg('');
    apiRequest(`/products/${id}`)
      .then((data) => {
        setProduct(data);
        setSize(data.sizes?.[0] || '');
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [id]);

  const handleAddToCart = async () => {
    if (!user) {
      navigate(`/login?redirect=/products/${id}`);
      return;
    }
    setSubmitting(true);
    setError('');
    setAddedMsg('');
    try {
      await addToCart(product.id, size, quantity);
      setAddedMsg(`Added ${quantity} × ${product.name} (Size ${size}) to your cart.`);
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="container page">
        <p style={{ color: 'var(--muted)' }}>Loading product preview...</p>
      </div>
    );
  }

  if (!product) {
    return (
      <div className="container page">
        <div className="alert alert-error">{error || 'Product not found'}</div>
        <Link to="/" className="btn btn-outline">
          Back to catalog
        </Link>
      </div>
    );
  }

  return (
    <div className="container page">
      <Link to="/" className="back-link">
        ← Back to catalog
      </Link>

      <div className="preview-layout">
        <div className="preview-image-wrap">
          <img src={product.imageUrl} alt={product.name} className="product-image" />
        </div>

        <div className="preview-details">
          <span className="product-meta">
            {product.category} · {product.color}
          </span>
          <h1>{product.name}</h1>
          <div className="preview-price">${Number(product.price).toFixed(2)}</div>
          <p className="preview-desc">{product.description}</p>

          <div>
            <div style={{ fontSize: 13, fontWeight: 600 }}>Size</div>
            <div className="size-grid">
              {product.sizes.map((s) => (
                <button
                  key={s}
                  type="button"
                  className={`size-btn ${size === s ? 'active' : ''}`}
                  onClick={() => setSize(s)}
                >
                  {s}
                </button>
              ))}
            </div>
          </div>

          <div>
            <div style={{ fontSize: 13, fontWeight: 600 }}>Quantity</div>
            <div className="qty-row">
              <button
                type="button"
                className="qty-btn"
                onClick={() => setQuantity((q) => Math.max(1, q - 1))}
              >
                −
              </button>
              <span className="qty-value">{quantity}</span>
              <button
                type="button"
                className="qty-btn"
                onClick={() => setQuantity((q) => q + 1)}
              >
                +
              </button>
            </div>
          </div>

          {error && <div className="alert alert-error">{error}</div>}
          {addedMsg && (
            <div className="alert alert-success">
              {addedMsg}{' '}
              <Link to="/cart" style={{ textDecoration: 'underline', fontWeight: 600 }}>
                View Cart
              </Link>
            </div>
          )}

          <div style={{ display: 'flex', gap: 12, marginTop: 8 }}>
            <button
              type="button"
              className="btn btn-primary btn-full"
              disabled={submitting || !size}
              onClick={handleAddToCart}
            >
              {submitting ? 'Adding...' : user ? 'Add to Cart' : 'Sign in to Add to Cart'}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}

import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { apiRequest } from '../api';

export default function CatalogPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const query = searchParams.get('q') || '';
  const selectedCategory = searchParams.get('category') || 'All';
  const sort = searchParams.get('sort') || '';

  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    apiRequest('/products/categories')
      .then((cats) => setCategories(['All', ...cats]))
      .catch(() => setCategories(['All']));
  }, []);

  useEffect(() => {
    setLoading(true);
    setError('');
    const params = new URLSearchParams();
    if (selectedCategory && selectedCategory !== 'All') params.set('category', selectedCategory);
    if (query) params.set('q', query);
    if (sort) params.set('sort', sort);

    const qs = params.toString();
    apiRequest(`/products${qs ? `?${qs}` : ''}`)
      .then(setProducts)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [selectedCategory, query, sort]);

  const updateParam = (key, value) => {
    const next = new URLSearchParams(searchParams);
    if (!value || value === 'All') {
      next.delete(key);
    } else {
      next.set(key, value);
    }
    setSearchParams(next);
  };

  const clearFilters = () => setSearchParams({});

  return (
    <div className="container page">
      <div className="catalog-header">
        <div className="catalog-title">
          <h1>{query ? `Search results for "${query}"` : "Men's Collection"}</h1>
          <p>
            {loading ? 'Loading catalog...' : `${products.length} item${products.length === 1 ? '' : 's'}`}
          </p>
        </div>
        {(query || selectedCategory !== 'All' || sort) && (
          <button type="button" className="btn btn-outline btn-sm" onClick={clearFilters}>
            Clear filters
          </button>
        )}
      </div>

      <div className="filter-bar">
        <div className="category-pills">
          {categories.map((cat) => (
            <button
              key={cat}
              type="button"
              className={`pill ${selectedCategory === cat ? 'active' : ''}`}
              onClick={() => updateParam('category', cat)}
            >
              {cat}
            </button>
          ))}
        </div>

        <select
          className="sort-select"
          value={sort}
          onChange={(e) => updateParam('sort', e.target.value)}
          aria-label="Sort products"
        >
          <option value="">Sort: Featured</option>
          <option value="price_asc">Price: Low to High</option>
          <option value="price_desc">Price: High to Low</option>
        </select>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {!loading && products.length === 0 ? (
        <div className="empty-state card">
          <h2>No products found</h2>
          <p>Try a different search term or clear your category filter.</p>
          <button type="button" className="btn btn-primary" style={{ marginTop: 16 }} onClick={clearFilters}>
            Show all products
          </button>
        </div>
      ) : (
        <div className="product-grid">
          {products.map((product) => (
            <Link key={product.id} to={`/products/${product.id}`} className="product-card">
              <div className="product-image-wrap">
                <img
                  src={product.imageUrl}
                  alt={product.name}
                  className="product-image"
                  loading="lazy"
                />
              </div>
              <div className="product-info">
                <span className="product-meta">
                  {product.category} · {product.color}
                </span>
                <div className="product-name">{product.name}</div>
                <div className="product-price">${Number(product.price).toFixed(2)}</div>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}

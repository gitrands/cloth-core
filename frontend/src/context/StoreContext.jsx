import { createContext, useContext, useEffect, useState, useCallback } from 'react';
import { apiRequest } from '../api';

const StoreContext = createContext(null);

const EMPTY_CART = { items: [], totalItems: 0, subtotal: 0 };

export function StoreProvider({ children }) {
  const [user, setUser] = useState(null);
  const [authReady, setAuthReady] = useState(false);
  const [cart, setCart] = useState(EMPTY_CART);

  const refreshCart = useCallback(async (tokenOverride) => {
    const token = tokenOverride ?? localStorage.getItem('token');
    if (!token) {
      setCart(EMPTY_CART);
      return;
    }
    try {
      const data = await apiRequest('/cart', { token });
      setCart(data);
    } catch {
      setCart(EMPTY_CART);
    }
  }, []);

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (!token) {
      setAuthReady(true);
      return;
    }
    apiRequest('/auth/me', { token })
      .then((u) => {
        setUser(u);
        return refreshCart(token);
      })
      .catch(() => {
        localStorage.removeItem('token');
        setUser(null);
        setCart(EMPTY_CART);
      })
      .finally(() => setAuthReady(true));
  }, [refreshCart]);

  const login = async (email, password) => {
    const res = await apiRequest('/auth/login', {
      method: 'POST',
      body: { email, password },
    });
    localStorage.setItem('token', res.token);
    setUser(res.user);
    await refreshCart(res.token);
    return res.user;
  };

  const register = async (name, email, password) => {
    const res = await apiRequest('/auth/register', {
      method: 'POST',
      body: { name, email, password },
    });
    localStorage.setItem('token', res.token);
    setUser(res.user);
    await refreshCart(res.token);
    return res.user;
  };

  const logout = () => {
    localStorage.removeItem('token');
    setUser(null);
    setCart(EMPTY_CART);
  };

  const addToCart = async (productId, size, quantity = 1) => {
    const updated = await apiRequest('/cart/items', {
      method: 'POST',
      body: { productId, size, quantity },
    });
    setCart(updated);
    return updated;
  };

  const updateCartItem = async (itemId, quantity) => {
    const updated = await apiRequest(`/cart/items/${itemId}`, {
      method: 'PUT',
      body: { quantity },
    });
    setCart(updated);
    return updated;
  };

  const removeCartItem = async (itemId) => {
    const updated = await apiRequest(`/cart/items/${itemId}`, {
      method: 'DELETE',
    });
    setCart(updated);
    return updated;
  };

  const checkout = async (shippingAddress) => {
    const order = await apiRequest('/orders/checkout', {
      method: 'POST',
      body: { shippingAddress },
    });
    setCart(EMPTY_CART);
    return order;
  };

  return (
    <StoreContext.Provider
      value={{
        user,
        authReady,
        cart,
        login,
        register,
        logout,
        refreshCart,
        addToCart,
        updateCartItem,
        removeCartItem,
        checkout,
      }}
    >
      {children}
    </StoreContext.Provider>
  );
}

export function useStore() {
  const ctx = useContext(StoreContext);
  if (!ctx) throw new Error('useStore must be used inside StoreProvider');
  return ctx;
}

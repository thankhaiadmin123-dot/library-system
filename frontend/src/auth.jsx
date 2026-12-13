import { createContext, useContext, useState } from 'react';
import { session } from './api.js';

const AuthCtx = createContext(null);
export const useAuth = () => useContext(AuthCtx);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => (session.token() ? session.user() : null));

  const login = (data) => {
    session.save(data);
    setUser({ username: data.username, role: data.role });
  };
  const logout = () => {
    session.clear();
    setUser(null);
  };
  const isStaff = user?.role === 'ADMIN' || user?.role === 'LIBRARIAN';

  return <AuthCtx.Provider value={{ user, login, logout, isStaff }}>{children}</AuthCtx.Provider>;
}

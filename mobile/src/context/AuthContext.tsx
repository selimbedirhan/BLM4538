/**
 * AuthContext — Global Kimlik Doğrulama State Yönetimi
 *
 * React Context API kullanarak uygulamanın her yerinden
 * kullanıcı oturum bilgisine erişim sağlar.
 *
 * Sorumlulukları:
 * 1. JWT token'ı SecureStore'da saklamak / okumak
 * 2. Kullanıcı bilgilerini (userId, username, email) tutmak
 * 3. login(), register(), logout() fonksiyonlarını sağlamak
 * 4. Uygulama açıldığında mevcut token'ı kontrol etmek
 */

import React, { createContext, useContext, useEffect, useState } from 'react';
import * as SecureStore from 'expo-secure-store';
import {
  loginUser,
  registerUser,
  LoginData,
  RegisterData,
  AuthResponseData,
} from '../api/authApi';

// ------------------------------------------------------------------
//  Kullanıcı Bilgi Arayüzü
// ------------------------------------------------------------------
interface UserInfo {
  userId: string;
  username: string;
  email: string;
  displayName: string;
}

// ------------------------------------------------------------------
//  Context Tip Tanımı
// ------------------------------------------------------------------
interface AuthContextType {
  /** Oturum açmış kullanıcının bilgileri (null ise oturum kapalı) */
  user: UserInfo | null;
  /** JWT token */
  token: string | null;
  /** Başlangıçta token kontrolü yapılırken true */
  isLoading: boolean;
  /** Oturum açık mı? */
  isAuthenticated: boolean;
  /** Giriş yap */
  login: (data: LoginData) => Promise<void>;
  /** Kayıt ol */
  register: (data: RegisterData) => Promise<void>;
  /** Çıkış yap */
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

// ------------------------------------------------------------------
//  AuthProvider — Context Provider bileşeni
// ------------------------------------------------------------------
export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<UserInfo | null>(null);
  const [token, setToken] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  // ----------------------------------------------------------------
  //  Uygulama açıldığında SecureStore'dan kayıtlı oturum bilgisini oku
  // ----------------------------------------------------------------
  useEffect(() => {
    loadStoredAuth();
  }, []);

  const loadStoredAuth = async () => {
    try {
      const storedToken = await SecureStore.getItemAsync('authToken');
      const storedUser = await SecureStore.getItemAsync('userInfo');

      if (storedToken && storedUser) {
        setToken(storedToken);
        setUser(JSON.parse(storedUser));
      }
    } catch (error) {
      console.log('Kayıtlı oturum okunamadı:', error);
    } finally {
      setIsLoading(false);
    }
  };

  // ----------------------------------------------------------------
  //  Auth yanıtını state ve SecureStore'a kaydet
  // ----------------------------------------------------------------
  const handleAuthSuccess = async (authData: AuthResponseData) => {
    const userInfo: UserInfo = {
      userId: authData.userId,
      username: authData.username,
      email: authData.email,
      displayName: authData.displayName,
    };

    setToken(authData.token);
    setUser(userInfo);

    await SecureStore.setItemAsync('authToken', authData.token);
    await SecureStore.setItemAsync('userInfo', JSON.stringify(userInfo));
  };

  // ----------------------------------------------------------------
  //  Giriş Yap
  // ----------------------------------------------------------------
  const login = async (data: LoginData): Promise<void> => {
    const authData = await loginUser(data);
    await handleAuthSuccess(authData);
  };

  // ----------------------------------------------------------------
  //  Kayıt Ol
  // ----------------------------------------------------------------
  const register = async (data: RegisterData): Promise<void> => {
    const authData = await registerUser(data);
    await handleAuthSuccess(authData);
  };

  // ----------------------------------------------------------------
  //  Çıkış Yap — Token ve kullanıcı bilgilerini temizle
  // ----------------------------------------------------------------
  const logout = async (): Promise<void> => {
    setToken(null);
    setUser(null);
    await SecureStore.deleteItemAsync('authToken');
    await SecureStore.deleteItemAsync('userInfo');
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        isLoading,
        isAuthenticated: !!token,
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

// ------------------------------------------------------------------
//  useAuth Hook — Context'e kolay erişim
// ------------------------------------------------------------------
export const useAuth = (): AuthContextType => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth hook\'u AuthProvider içinde kullanılmalıdır');
  }
  return context;
};

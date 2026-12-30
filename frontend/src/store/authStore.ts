import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';
import { api } from '../services/api';
import React, { ReactNode, useEffect } from 'react';

export interface User {
  userId: number;
  email: string;
  firstName?: string;
  lastName?: string;
  roles: string[];
  accountStatus: string;
}

export function getDisplayName(user: User | null): string {
  if (!user) return '';
  if (user.firstName && user.lastName) return `${user.firstName} ${user.lastName}`;
  if (user.firstName) return user.firstName;
  return user.email;
}

interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (data: RegisterData) => Promise<void>;
  logout: () => Promise<void>;
  refreshAccessToken: () => Promise<void>;
  setUser: (user: User) => void;
  setTokens: (accessToken: string, refreshToken: string) => void;
  initializeAuth: () => Promise<void>;
}

interface RegisterData {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      user: null,
      accessToken: null,
      refreshToken: null,
      isAuthenticated: false,
      isLoading: true,

      login: async (email: string, password: string) => {
        const response = await api.post('/auth/login', { email, password });
        const { accessToken, refreshToken } = response.data;

        const userResponse = await api.get('/me', {
          headers: { Authorization: `Bearer ${accessToken}` }
        });

        set({
          user: userResponse.data,
          accessToken,
          refreshToken,
          isAuthenticated: true,
        });
      },

      register: async (data: RegisterData) => {
        await api.post('/auth/register', data);
        // After registration, user needs to login
      },

      logout: async () => {
        const { refreshToken } = get();
        if (refreshToken) {
          try {
            await api.post('/auth/logout', null, {
              headers: { Authorization: `Bearer ${refreshToken}` }
            });
          } catch {
            // Ignore logout errors
          }
        }
        set({
          user: null,
          accessToken: null,
          refreshToken: null,
          isAuthenticated: false,
        });
      },

      refreshAccessToken: async () => {
        const { refreshToken } = get();
        if (!refreshToken) throw new Error('No refresh token');

        const response = await api.post('/auth/refresh', null, {
          headers: { Authorization: `Bearer ${refreshToken}` }
        });

        const { accessToken: newAccessToken, refreshToken: newRefreshToken } = response.data;
        set({ accessToken: newAccessToken, refreshToken: newRefreshToken });
      },

      setUser: (user: User) => set({ user }),

      setTokens: (accessToken: string, refreshToken: string) =>
        set({ accessToken, refreshToken }),

      initializeAuth: async () => {
        const { accessToken, refreshToken } = get();
        if (!accessToken || !refreshToken) {
          set({ isLoading: false });
          return;
        }

        try {
          // Try to refresh token first
          await get().refreshAccessToken();

          // Then fetch user
          const userResponse = await api.get('/me');
          set({ user: userResponse.data, isAuthenticated: true });
        } catch {
          // If refresh fails, clear auth
          set({
            user: null,
            accessToken: null,
            refreshToken: null,
            isAuthenticated: false
          });
        } finally {
          set({ isLoading: false });
        }
      },
    }),
    {
      name: 'sodak-auth',
      storage: createJSONStorage(() => localStorage),
      partialize: (state) => ({
        user: state.user,
        accessToken: state.accessToken,
        refreshToken: state.refreshToken,
        isAuthenticated: state.isAuthenticated,
      }),
    }
  )
);

// Export useAuth as alias for useAuthStore
export const useAuth = useAuthStore;

// AuthProvider component
interface AuthProviderProps {
  children: ReactNode;
}

export function AuthProvider({ children }: AuthProviderProps) {
  useEffect(() => {
    useAuthStore.getState().initializeAuth();
  }, []);

  return React.createElement(React.Fragment, null, children);
}

// Initialize auth on app start
export function initializeAuth() {
  useAuthStore.getState().initializeAuth();
}
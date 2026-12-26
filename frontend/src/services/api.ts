import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios';
import { useAuthStore } from '../store/authStore';

const API_BASE_URL = (import.meta as any).env?.VITE_API_URL || '/api/v1';

export const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
api.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const { accessToken } = useAuthStore.getState();
    if (accessToken && config.headers) {
      config.headers.Authorization = `Bearer ${accessToken}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor to handle token refresh
let isRefreshing = false;
let failedQueue: Array<{
  resolve: (token: string) => void;
  reject: (error: Error) => void;
}> = [];

const processQueue = (error: Error | null, token: string | null = null) => {
  failedQueue.forEach((prom) => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token!);
    }
  });
  failedQueue = [];
};

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const originalRequest = error.config as InternalAxiosRequestConfig & { _retry?: boolean };

    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        // Queue the request
        return new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject });
        }).then((token) => {
          originalRequest.headers.Authorization = `Bearer ${token}`;
          return api(originalRequest);
        }).catch((err) => {
          return Promise.reject(err);
        });
      }

      originalRequest._retry = true;
      isRefreshing = true;

      try {
        await useAuthStore.getState().refreshAccessToken();
        const { accessToken } = useAuthStore.getState();
        processQueue(null, accessToken);
        originalRequest.headers.Authorization = `Bearer ${accessToken}`;
        return api(originalRequest);
      } catch (refreshError) {
        processQueue(refreshError as Error, null);
        useAuthStore.getState().logout();
        window.location.href = '/login';
        return Promise.reject(refreshError);
      } finally {
        isRefreshing = false;
      }
    }

    return Promise.reject(error);
  }
);

// API helper functions
export const apiHelpers = {
  // Auth
  auth: {
    login: (email: string, password: string) =>
      api.post('/auth/login', { email, password }),
    register: (data: { email: string; password: string; firstName: string; lastName: string }) =>
      api.post('/auth/register', data),
    refresh: (refreshToken: string) =>
      api.post('/auth/refresh', null, { headers: { Authorization: `Bearer ${refreshToken}` } }),
    logout: (refreshToken: string) =>
      api.post('/auth/logout', null, { headers: { Authorization: `Bearer ${refreshToken}` } }),
    me: () => api.get('/me'),
  },

  // Problems
  problems: {
    list: (params?: { page?: number; size?: number; difficulty?: string; tagId?: number; search?: string }) =>
      api.get('/problems', { params }),
    get: (slug: string) => api.get(`/problems/${slug}`),
    create: (data: any) => api.post('/author/problems', data),
    update: (problemId: number, data: any) => api.put(`/author/problems/${problemId}`, data),
    publish: (problemId: number) => api.post(`/author/problems/${problemId}/publish`),
    delete: (problemId: number) => api.delete(`/author/problems/${problemId}`),
    run: (slug: string, data: { sourceCode: string; languageId: number; customInput?: string }) =>
      api.post(`/problems/${slug}/run`, data),
    submit: (slug: string, data: { sourceCode: string; languageId: number; verifiedRunId: number }) =>
      api.post(`/problems/${slug}/submissions`, data),
    submissions: (slug: string, params?: { page?: number; size?: number }) =>
      api.get(`/problems/${slug}/submissions`, { params }),
  },

  // Contests
  contests: {
    list: (params?: { page?: number; size?: number; status?: string }) =>
      api.get('/contests', { params }),
    get: (contestId: number) => api.get(`/contests/${contestId}`),
    register: (contestId: number) => api.post(`/contests/${contestId}/registrations`),
    unregister: (contestId: number) => api.delete(`/contests/${contestId}/registrations/me`),
    problems: (contestId: number) => api.get(`/contests/${contestId}/problems`),
    problem: (contestId: number, slug: string) => api.get(`/contests/${contestId}/problems/${slug}`),
    run: (contestId: number, slug: string, data: { sourceCode: string; languageId: number }) =>
      api.post(`/contests/${contestId}/problems/${slug}/run`, data),
    submit: (contestId: number, slug: string, data: { sourceCode: string; languageId: number; verifiedRunId: number }) =>
      api.post(`/contests/${contestId}/problems/${slug}/submissions`, data),
    leaderboard: (contestId: number, params?: { page?: number; size?: number }) =>
      api.get(`/contests/${contestId}/leaderboard`, { params }),
    myStatus: (contestId: number) => api.get(`/contests/${contestId}/me/status`),
    finish: (contestId: number) => api.post(`/contests/${contestId}/finish`),
  },

  // Tracks
  tracks: {
    list: (params?: { page?: number; size?: number; status?: string }) =>
      api.get('/tracks', { params }),
    get: (trackId: number) => api.get(`/tracks/${trackId}`),
    enroll: (trackId: number) => api.post(`/tracks/${trackId}/enroll`),
    problem: (trackId: number, slug: string) => api.get(`/tracks/${trackId}/problems/${slug}`),
    myStatus: (trackId: number) => api.get(`/tracks/${trackId}/enrollment`),
    myEnrollments: (params?: { status?: string; page?: number; size?: number }) =>
      api.get('/tracks/my/enrollments', { params }),
  },

  // Submissions
  submissions: {
    get: (submissionId: number) => api.get(`/submissions/${submissionId}`),
    list: (params?: { page?: number; size?: number }) => api.get('/submissions', { params }),
  },

  // Languages & Tags
  languages: {
    list: () => api.get('/languages'),
  },
  tags: {
    list: () => api.get('/tags'),
  },

  // Companies
  companies: {
    list: () => api.get('/companies'),
    problems: (slug: string, params?: { page?: number; size?: number }) =>
      api.get(`/companies/${slug}/problems`, { params }),
  },

  // User Profile & Statistics
  profile: {
    get: () => api.get('/me'),
    update: (data: any) => api.patch('/me', data),
    stats: {
      overall: (userId: number) => api.get(`/users/${userId}/statistics/overall`),
      problems: (userId: number) => api.get(`/users/${userId}/statistics/problems`),
      contests: (userId: number) => api.get(`/users/${userId}/statistics/contests`),
    },
    notifications: {
      list: (params?: { page?: number; size?: number; unreadOnly?: boolean }) =>
        api.get('/me/notifications', { params }),
      markRead: (notificationId: number) => api.patch(`/me/notifications/${notificationId}/read`),
    },
  },

  // Admin
  admin: {
    users: {
      list: (params?: { page?: number; size?: number; status?: string; includeDeleted?: boolean }) =>
        api.get('/admin/users', { params }),
      pending: (params?: { page?: number; size?: number }) =>
        api.get('/admin/users/pending', { params }),
      approve: (userId: number) => api.post(`/admin/users/${userId}/approve`),
      reject: (userId: number, reason: string) => api.post(`/admin/users/${userId}/reject`, { rejectionReason: reason }),
      assign: (userId: number, data: any) => api.post(`/admin/users/${userId}`, data),
      disable: (userId: number) => api.delete(`/admin/users/${userId}`),
    },
    companies: {
      import: (data: any) => api.post('/admin/companies/import', data),
    },
    access: {
      grantTrack: (userId: number, trackId: number, data: any) =>
        api.post(`/admin/users/${userId}/access/tracks/${trackId}`, data),
      revokeTrack: (userId: number, trackId: number) =>
        api.delete(`/admin/users/${userId}/access/tracks/${trackId}`),
      grantProblem: (userId: number, problemId: number, data: any) =>
        api.post(`/admin/users/${userId}/access/problems/${problemId}`, data),
      revokeProblem: (userId: number, problemId: number) =>
        api.delete(`/admin/users/${userId}/access/problems/${problemId}`),
    },
  },

  // Superadmin
  superadmin: {
    admins: {
      list: (params?: { page?: number; size?: number }) => api.get('/superadmin/admins', { params }),
      assign: (userId: number) => api.post(`/superadmin/admins/${userId}`),
      revoke: (userId: number) => api.delete(`/superadmin/admins/${userId}`),
      users: (adminId: number, params?: { page?: number; size?: number }) =>
        api.get(`/superadmin/admins/${adminId}/users`, { params }),
    },
    authors: {
      list: (params?: { page?: number; size?: number }) => api.get('/superadmin/authors', { params }),
      assign: (userId: number) => api.post(`/superadmin/authors/${userId}`),
      revoke: (userId: number) => api.delete(`/superadmin/authors/${userId}`),
      problems: (authorId: number, params?: { page?: number; size?: number }) =>
        api.get(`/superadmin/authors/${authorId}/problems`, { params }),
      tracks: (authorId: number, params?: { page?: number; size?: number }) =>
        api.get(`/superadmin/authors/${authorId}/tracks`, { params }),
    },
    auditLogs: (params?: { page?: number; size?: number; action?: string; targetType?: string }) =>
      api.get('/superadmin/audit-logs', { params }),
    collegeExport: (collegeId: number) =>
      api.get(`/superadmin/colleges/${collegeId}/performance/export`, { responseType: 'blob' }),
  },

  // Author
  author: {
    problems: {
      list: (params?: { page?: number; size?: number }) => api.get('/author/problems', { params }),
      create: (data: any) => api.post('/author/problems', data),
      update: (problemId: number, data: any) => api.patch(`/author/problems/${problemId}`, data),
      delete: (problemId: number) => api.delete(`/author/problems/${problemId}`),
      publish: (problemId: number) => api.post(`/author/problems/${problemId}/publish`),
      companies: (problemId: number, data: any) => api.put(`/author/problems/${problemId}/companies`, data),
      generators: {
        list: (problemId: number) => api.get(`/author/problems/${problemId}/generators`),
        create: (problemId: number, data: any) => api.post(`/author/problems/${problemId}/generators`, data),
      },
      testcases: {
        generateInputs: (problemId: number, data: any) =>
          api.post(`/author/problems/${problemId}/testcases/generate-inputs`, data),
        generateOutputs: (problemId: number, data: any) =>
          api.post(`/author/problems/${problemId}/testcases/generate-outputs`, data),
        create: (problemId: number, data: any) => api.post(`/author/problems/${problemId}/testcases`, data),
        batches: (problemId: number) => api.get(`/author/problems/${problemId}/testcase-batches`),
      },
      solution: (problemId: number, data: { sourceCode: string; languageId: number }) =>
        api.put(`/author/problems/${problemId}/solution`, data),
    },
    contests: {
      list: (params?: { page?: number; size?: number }) => api.get('/author/contests', { params }),
      create: (data: any) => api.post('/author/contests', data),
      get: (contestId: number) => api.get(`/author/contests/${contestId}`),
      update: (contestId: number, data: any) => api.patch(`/author/contests/${contestId}`, data),
      delete: (contestId: number) => api.delete(`/author/contests/${contestId}`),
      publish: (contestId: number) => api.post(`/author/contests/${contestId}/publish`),
      end: (contestId: number) => api.post(`/author/contests/${contestId}/end`),
      schedule: (contestId: number, data: any) => api.patch(`/author/contests/${contestId}/schedule`, data),
      problems: {
        add: (contestId: number, data: any) => api.post(`/author/contests/${contestId}/problems`, data),
        remove: (contestId: number, problemId: number) => api.delete(`/author/contests/${contestId}/problems/${problemId}`),
      },
    },
    tracks: {
      list: (params?: { page?: number; size?: number }) => api.get('/author/tracks', { params }),
      create: (data: any) => api.post('/author/tracks', data),
      get: (trackId: number) => api.get(`/author/tracks/${trackId}`),
      update: (trackId: number, data: any) => api.patch(`/author/tracks/${trackId}`, data),
      delete: (trackId: number) => api.delete(`/author/tracks/${trackId}`),
      publish: (trackId: number) => api.post(`/author/tracks/${trackId}/publish`),
      problems: {
        add: (trackId: number, data: any) => api.post(`/author/tracks/${trackId}/problems`, data),
        remove: (trackId: number, problemId: number) => api.delete(`/author/tracks/${trackId}/problems/${problemId}`),
        languages: (trackId: number, problemId: number, data: any) =>
          api.put(`/author/tracks/${trackId}/problems/${problemId}/languages`, data),
      },
    },
  },
};

export default api;
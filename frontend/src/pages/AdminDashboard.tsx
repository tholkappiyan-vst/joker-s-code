import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';
import { Users, UserCheck, UserX, Shield, Search, Loader2, AlertTriangle } from 'lucide-react';
import { useAuthStore } from '../store/authStore';

interface AdminUser {
  userId: number;
  email: string;
  accountStatus: 'ACTIVE' | 'DISABLED' | 'PENDING';
  createdAt: string;
  approvedAt: string | null;
  approvedBy: number | null;
  rejectedAt: string | null;
  rejectedBy: number | null;
  rejectionReason: string | null;
  deletedAt: string | null;
  roles: string[];
  firstName: string | null;
  lastName: string | null;
  collegeDomain: string | null;
}

interface PageResponse<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

interface PendingUserResponse {
  content: AdminUser[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

export function AdminDashboard() {
  const { user } = useAuthStore();
  const queryClient = useQueryClient();
  const [currentPage, setCurrentPage] = useState(0);
  const [pageSize, setPageSize] = useState(20);
  const [statusFilter, setStatusFilter] = useState<string>('');
  const [searchQuery, setSearchQuery] = useState('');
  const [showPending, setShowPending] = useState(false);

  const { data: usersData, isLoading: usersLoading } = useQuery({
    queryKey: ['adminUsers', currentPage, pageSize, statusFilter],
    queryFn: async () => {
      const params = { page: currentPage, size: pageSize };
      if (statusFilter) (params as any).status = statusFilter;
      const response = await apiHelpers.admin.users.list(params);
      return response.data.data as PageResponse<AdminUser>;
    },
    enabled: !showPending,
  });

  const { data: pendingData, isLoading: pendingLoading } = useQuery({
    queryKey: ['pendingUsers', currentPage, pageSize],
    queryFn: async () => {
      const params = { page: currentPage, size: pageSize };
      const response = await apiHelpers.admin.users.pending(params);
      return response.data.data as PendingUserResponse;
    },
    enabled: showPending,
  });

  const approveMutation = useMutation({
    mutationFn: (userId: number) => apiHelpers.admin.users.approve(userId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['adminUsers'] });
      queryClient.invalidateQueries({ queryKey: ['pendingUsers'] });
    },
  });

  const rejectMutation = useMutation({
    mutationFn: ({ userId, reason }: { userId: number; reason: string }) =>
      apiHelpers.admin.users.reject(userId, reason),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['adminUsers'] });
      queryClient.invalidateQueries({ queryKey: ['pendingUsers'] });
    },
  });

  const assignRoleMutation = useMutation({
    mutationFn: ({ userId, roleName }: { userId: number; roleName: string }) =>
      apiHelpers.admin.users.assign(userId, { roleName }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['adminUsers'] });
    },
  });

  const disableMutation = useMutation({
    mutationFn: (userId: number) => apiHelpers.admin.users.disable(userId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['adminUsers'] });
    },
  });

  const handleApprove = (userId: number) => {
    if (window.confirm('Approve this user?')) {
      approveMutation.mutate(userId);
    }
  };

  const handleReject = (userId: number) => {
    const reason = window.prompt('Enter rejection reason:');
    if (reason) {
      rejectMutation.mutate({ userId, reason });
    }
  };

  const handleAssignRole = (userId: number, currentRoles: string[]) => {
    const availableRoles = ['CANDIDATE', 'AUTHOR', 'ADMIN'];
    const missingRoles = availableRoles.filter(r => !currentRoles.includes(r));
    if (missingRoles.length === 0) {
      alert('User already has all available roles');
      return;
    }
    const role = window.prompt(`Assign role (${missingRoles.join(', ')}):`);
    if (role && missingRoles.includes(role.toUpperCase())) {
      assignRoleMutation.mutate({ userId, roleName: role.toUpperCase() });
    }
  };

  const handleDisable = (userId: number) => {
    if (window.confirm('Disable this user? This action cannot be undone.')) {
      disableMutation.mutate(userId);
    }
  };

  const data = showPending ? pendingData : usersData;
  const isLoading = showPending ? pendingLoading : usersLoading;

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'ACTIVE': return 'text-green-600 bg-green-100';
      case 'DISABLED': return 'text-red-600 bg-red-100';
      case 'PENDING': return 'text-yellow-600 bg-yellow-100';
      default: return 'text-gray-600 bg-gray-100';
    }
  };

  const getRoleBadge = (role: string) => {
    switch (role) {
      case 'ADMIN': return 'bg-purple-100 text-purple-700';
      case 'AUTHOR': return 'bg-blue-100 text-blue-700';
      case 'CANDIDATE': return 'bg-green-100 text-green-700';
      case 'SUPERADMIN': return 'bg-red-100 text-red-700';
      default: return 'bg-gray-100 text-gray-700';
    }
  };

  if (!user || !user.roles?.some(r => ['ADMIN', 'SUPERADMIN'].includes(r))) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50">
        <div className="text-center">
          <Shield className="mx-auto h-12 w-12 text-gray-400" />
          <h1 className="mt-4 text-xl font-semibold text-gray-900">Access Denied</h1>
          <p className="mt-2 text-gray-600">Admin privileges required</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">Admin Dashboard</h1>
            <p className="mt-1 text-gray-600">Manage users and platform operations</p>
          </div>
          <div className="flex gap-3">
            <button
              onClick={() => { setShowPending(!showPending); setCurrentPage(0); }}
              className={`px-4 py-2 rounded-lg font-medium transition-colors ${
                showPending
                  ? 'bg-purple-600 text-white'
                  : 'bg-white text-gray-700 border border-gray-300 hover:bg-gray-50'
              }`}
            >
              {showPending ? 'All Users' : 'Pending Approval'}
              {showPending && pendingData && (
                <span className="ml-2 px-2 py-0.5 text-xs bg-purple-200 text-purple-800 rounded-full">
                  {pendingData.totalElements}
                </span>
              )}
            </button>
          </div>
        </div>

        {/* Filters */}
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-4 mb-6">
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="flex-1">
              <label className="block text-sm font-medium text-gray-700 mb-1">Search</label>
              <div className="relative">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 h-5 w-5" />
                <input
                  type="text"
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  placeholder="Search by email or name..."
                  className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-purple-500"
                />
              </div>
            </div>
            {!showPending && (
              <div className="sm:w-48">
                <label className="block text-sm font-medium text-gray-700 mb-1">Status</label>
                <select
                  value={statusFilter}
                  onChange={(e) => { setStatusFilter(e.target.value); setCurrentPage(0); }}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-purple-500"
                >
                  <option value="">All Statuses</option>
                  <option value="ACTIVE">Active</option>
                  <option value="DISABLED">Disabled</option>
                  <option value="PENDING">Pending</option>
                </select>
              </div>
            )}
            <div className="sm:w-40">
              <label className="block text-sm font-medium text-gray-700 mb-1">Page Size</label>
              <select
                value={pageSize}
                onChange={(e) => { setPageSize(Number(e.target.value)); setCurrentPage(0); }}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-purple-500"
              >
                <option value={10}>10</option>
                <option value={20}>20</option>
                <option value={50}>50</option>
                <option value={100}>100</option>
              </select>
            </div>
          </div>
        </div>

        {/* Users Table */}
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 overflow-hidden">
          {isLoading ? (
            <div className="flex items-center justify-center py-12">
              <Loader2 className="h-8 w-8 animate-spin text-purple-600" />
              <span className="ml-3 text-gray-600">Loading users...</span>
            </div>
          ) : data?.content.length === 0 ? (
            <div className="flex flex-col items-center justify-center py-12">
              <Users className="h-12 w-12 text-gray-400" />
              <h3 className="mt-4 text-lg font-medium text-gray-900">
                {showPending ? 'No pending users' : 'No users found'}
              </h3>
              <p className="mt-1 text-gray-500">
                {showPending
                  ? 'All users have been reviewed'
                  : 'Try adjusting your filters'}
              </p>
            </div>
          ) : (
            <>
              <div className="overflow-x-auto">
                <table className="min-w-full divide-y divide-gray-200">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">User</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Roles</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">College</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Created</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="bg-white divide-y divide-gray-200">
                    {data?.content.map((adminUser) => (
                      <tr key={adminUser.userId} className="hover:bg-gray-50">
                        <td className="px-6 py-4 whitespace-nowrap">
                          <div className="flex items-center">
                            <div className="flex-shrink-0 h-10 w-10">
                              <div className="h-10 w-10 rounded-full bg-purple-100 flex items-center justify-center">
                                <span className="text-purple-700 font-medium">
                                  {adminUser.firstName?.[0] || adminUser.email[0].toUpperCase()}
                                </span>
                              </div>
                            </div>
                            <div className="ml-4">
                              <div className="text-sm font-medium text-gray-900">
                                {adminUser.firstName && adminUser.lastName
                                  ? `${adminUser.firstName} ${adminUser.lastName}`
                                  : adminUser.email}
                              </div>
                              <div className="text-sm text-gray-500">{adminUser.email}</div>
                            </div>
                          </div>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          <span className={`inline-flex px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(adminUser.accountStatus)}`}>
                            {adminUser.accountStatus}
                          </span>
                          {adminUser.deletedAt && (
                            <span className="ml-2 inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-gray-100 text-gray-700">
                              Deleted
                            </span>
                          )}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          <div className="flex flex-wrap gap-1">
                            {adminUser.roles.map((role) => (
                              <span key={role} className={`inline-flex px-2 py-0.5 text-xs font-medium rounded ${getRoleBadge(role)}`}>
                                {role}
                              </span>
                            ))}
                          </div>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600">
                          {adminUser.collegeDomain || '-'}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600">
                          {new Date(adminUser.createdAt).toLocaleDateString()}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                          <div className="flex items-center gap-2">
                            {adminUser.accountStatus === 'PENDING' && (
                              <>
                                <button
                                  onClick={() => handleApprove(adminUser.userId)}
                                  disabled={approveMutation.isPending}
                                  className="text-green-600 hover:text-green-900 disabled:opacity-50"
                                  title="Approve"
                                >
                                  <UserCheck className="h-5 w-5" />
                                </button>
                                <button
                                  onClick={() => handleReject(adminUser.userId)}
                                  disabled={rejectMutation.isPending}
                                  className="text-red-600 hover:text-red-900 disabled:opacity-50"
                                  title="Reject"
                                >
                                  <UserX className="h-5 w-5" />
                                </button>
                              </>
                            )}
                            {adminUser.accountStatus !== 'PENDING' && (
                              <>
                                <button
                                  onClick={() => handleAssignRole(adminUser.userId, adminUser.roles)}
                                  disabled={assignRoleMutation.isPending}
                                  className="text-blue-600 hover:text-blue-900 disabled:opacity-50"
                                  title="Assign Role"
                                >
                                  <Shield className="h-5 w-5" />
                                </button>
                                {adminUser.accountStatus === 'ACTIVE' && (
                                  <button
                                    onClick={() => handleDisable(adminUser.userId)}
                                    disabled={disableMutation.isPending}
                                    className="text-red-600 hover:text-red-900 disabled:opacity-50"
                                    title="Disable"
                                  >
                                    <AlertTriangle className="h-5 w-5" />
                                  </button>
                                )}
                              </>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              {/* Pagination */}
              {data && data.totalPages > 1 && (
                <div className="px-6 py-4 border-t border-gray-200 flex items-center justify-between">
                  <div className="text-sm text-gray-700">
                    Showing {data.pageNumber * data.pageSize + 1} to{' '}
                    {Math.min((data.pageNumber + 1) * data.pageSize, data.totalElements)} of{' '}
                    {data.totalElements} results
                  </div>
                  <div className="flex gap-2">
                    <button
                      onClick={() => setCurrentPage(p => p - 1)}
                      disabled={data.first || isLoading}
                      className="px-3 py-1 text-sm border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50"
                    >
                      Previous
                    </button>
                    <button
                      onClick={() => setCurrentPage(p => p + 1)}
                      disabled={data.last || isLoading}
                      className="px-3 py-1 text-sm border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50"
                    >
                      Next
                    </button>
                  </div>
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}

export default AdminDashboard;
import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';
import { useAuthStore } from '../store/authStore';
import { toast } from 'react-hot-toast';
import { Shield, Users, BookOpen, Loader2, ChevronDown, ChevronRight, Trash2, Plus, FileText, Eye } from 'lucide-react';

type Tab = 'admins' | 'authors' | 'audit-logs';

export default function SuperadminDashboard() {
  const { user } = useAuthStore();
  const queryClient = useQueryClient();
  const [activeTab, setActiveTab] = useState<Tab>('admins');

  if (!user || !user.roles?.includes('SUPERADMIN')) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50">
        <div className="text-center">
          <Shield className="mx-auto h-12 w-12 text-gray-400" />
          <h1 className="mt-4 text-xl font-semibold text-gray-900">Access Denied</h1>
          <p className="mt-2 text-gray-600">Superadmin privileges required</p>
        </div>
      </div>
    );
  }

  const tabs: { id: Tab; label: string; icon: React.ReactNode }[] = [
    { id: 'admins', label: 'Manage Admins', icon: <Shield className="w-4 h-4" /> },
    { id: 'authors', label: 'Manage Authors', icon: <BookOpen className="w-4 h-4" /> },
    { id: 'audit-logs', label: 'Audit Logs', icon: <FileText className="w-4 h-4" /> },
  ];

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900">Superadmin Dashboard</h1>
          <p className="mt-1 text-gray-600">Manage admins, authors, and view audit logs</p>
        </div>

        <div className="border-b border-gray-200 mb-6">
          <nav className="flex gap-6">
            {tabs.map((tab) => (
              <button
                key={tab.id}
                onClick={() => setActiveTab(tab.id)}
                className={`flex items-center gap-2 py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
                  activeTab === tab.id
                    ? 'border-primary-600 text-primary-600'
                    : 'border-transparent text-gray-500 hover:text-gray-700'
                }`}
              >
                {tab.icon}
                {tab.label}
              </button>
            ))}
          </nav>
        </div>

        {activeTab === 'admins' && <ManageAdminsTab queryClient={queryClient} />}
        {activeTab === 'authors' && <ManageAuthorsTab queryClient={queryClient} />}
        {activeTab === 'audit-logs' && <AuditLogsTab />}
      </div>
    </div>
  );
}

function ManageAdminsTab({ queryClient }: { queryClient: ReturnType<typeof useQueryClient> }) {
  const [page, setPage] = useState(0);
  const [assignUserId, setAssignUserId] = useState('');
  const [expandedAdmin, setExpandedAdmin] = useState<number | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['superadmin-admins', page],
    queryFn: () => apiHelpers.superadmin.admins.list({ page, size: 20 }),
  });

  const { data: adminUsers } = useQuery({
    queryKey: ['superadmin-admin-users', expandedAdmin],
    queryFn: () => apiHelpers.superadmin.admins.users(expandedAdmin!, { page: 0, size: 50 }),
    enabled: expandedAdmin !== null,
  });

  const assignMutation = useMutation({
    mutationFn: (userId: number) => apiHelpers.superadmin.admins.assign(userId),
    onSuccess: () => {
      toast.success('Admin role assigned');
      queryClient.invalidateQueries({ queryKey: ['superadmin-admins'] });
      setAssignUserId('');
    },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Failed to assign admin'),
  });

  const revokeMutation = useMutation({
    mutationFn: (userId: number) => apiHelpers.superadmin.admins.revoke(userId),
    onSuccess: () => {
      toast.success('Admin role revoked');
      queryClient.invalidateQueries({ queryKey: ['superadmin-admins'] });
    },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Failed to revoke admin'),
  });

  const handleAssign = () => {
    const id = parseInt(assignUserId);
    if (!id || isNaN(id)) { toast.error('Enter a valid user ID'); return; }
    assignMutation.mutate(id);
  };

  const handleRevoke = (userId: number) => {
    if (window.confirm('Revoke admin role from this user?')) {
      revokeMutation.mutate(userId);
    }
  };

  return (
    <div className="space-y-6">
      {/* Assign Admin */}
      <div className="bg-white rounded-lg border border-gray-200 p-6">
        <h3 className="text-lg font-semibold text-gray-900 mb-4">Assign Admin Role</h3>
        <div className="flex gap-3">
          <input
            type="number"
            value={assignUserId}
            onChange={(e) => setAssignUserId(e.target.value)}
            placeholder="User ID"
            className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 w-48"
          />
          <button
            onClick={handleAssign}
            disabled={assignMutation.isPending}
            className="px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 disabled:opacity-50 transition-colors flex items-center gap-2"
          >
            <Plus className="w-4 h-4" />
            {assignMutation.isPending ? 'Assigning...' : 'Assign Admin'}
          </button>
        </div>
      </div>

      {/* Admins List */}
      <div className="bg-white rounded-lg border border-gray-200 overflow-hidden">
        {isLoading ? (
          <div className="flex items-center justify-center py-12">
            <Loader2 className="h-8 w-8 animate-spin text-primary-600" />
            <span className="ml-3 text-gray-600">Loading admins...</span>
          </div>
        ) : data?.data?.content?.length === 0 ? (
          <div className="flex flex-col items-center justify-center py-12">
            <Users className="h-12 w-12 text-gray-400" />
            <h3 className="mt-4 text-lg font-medium text-gray-900">No admins found</h3>
          </div>
        ) : (
          <>
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Admin</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Assigned Users</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {data?.data?.content?.map((admin: any) => (
                  <AdminRow
                    key={admin.userId}
                    admin={admin}
                    isExpanded={expandedAdmin === admin.userId}
                    onToggle={() => setExpandedAdmin(expandedAdmin === admin.userId ? null : admin.userId)}
                    onRevoke={() => handleRevoke(admin.userId)}
                    revoking={revokeMutation.isPending}
                    users={expandedAdmin === admin.userId ? adminUsers?.data?.content : null}
                  />
                ))}
              </tbody>
            </table>

            {(data?.data?.totalPages ?? 0) > 1 && (
              <Pagination page={page} totalPages={data!.data!.totalPages} onPageChange={setPage} />
            )}
          </>
        )}
      </div>
    </div>
  );
}

function AdminRow({ admin, isExpanded, onToggle, onRevoke, revoking, users }: {
  admin: any; isExpanded: boolean; onToggle: () => void; onRevoke: () => void; revoking: boolean; users: any[] | null;
}) {
  return (
    <>
      <tr className="hover:bg-gray-50">
        <td className="px-6 py-4">
          <div className="flex items-center">
            <div className="h-10 w-10 rounded-full bg-purple-100 flex items-center justify-center">
              <span className="text-purple-700 font-medium">
                {admin.firstName?.[0] || admin.email?.[0]?.toUpperCase() || 'A'}
              </span>
            </div>
            <div className="ml-4">
              <div className="text-sm font-medium text-gray-900">
                {admin.firstName && admin.lastName ? `${admin.firstName} ${admin.lastName}` : admin.email}
              </div>
              <div className="text-sm text-gray-500">{admin.email}</div>
            </div>
          </div>
        </td>
        <td className="px-6 py-4">
          <button onClick={onToggle} className="flex items-center gap-1 text-sm text-primary-600 hover:text-primary-700">
            {isExpanded ? <ChevronDown className="w-4 h-4" /> : <ChevronRight className="w-4 h-4" />}
            View Users
          </button>
        </td>
        <td className="px-6 py-4">
          <button
            onClick={onRevoke}
            disabled={revoking}
            className="text-red-600 hover:text-red-900 disabled:opacity-50"
            title="Revoke Admin"
          >
            <Trash2 className="h-5 w-5" />
          </button>
        </td>
      </tr>
      {isExpanded && (
        <tr>
          <td colSpan={3} className="px-6 py-4 bg-gray-50">
            {!users ? (
              <div className="flex items-center gap-2 text-sm text-gray-500">
                <Loader2 className="w-4 h-4 animate-spin" /> Loading users...
              </div>
            ) : users.length === 0 ? (
              <p className="text-sm text-gray-500">No users assigned to this admin</p>
            ) : (
              <div className="space-y-2">
                <p className="text-xs font-medium text-gray-500 uppercase">Assigned Users ({users.length})</p>
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-2">
                  {users.map((u: any) => (
                    <div key={u.userId} className="flex items-center gap-2 p-2 bg-white rounded border border-gray-200 text-sm">
                      <span className="font-medium text-gray-900">{u.firstName || u.email}</span>
                      <span className="text-gray-500 truncate">{u.email}</span>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </td>
        </tr>
      )}
    </>
  );
}

function ManageAuthorsTab({ queryClient }: { queryClient: ReturnType<typeof useQueryClient> }) {
  const [page, setPage] = useState(0);
  const [assignUserId, setAssignUserId] = useState('');
  const [expandedAuthor, setExpandedAuthor] = useState<{ id: number; type: 'problems' | 'tracks' } | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['superadmin-authors', page],
    queryFn: () => apiHelpers.superadmin.authors.list({ page, size: 20 }),
  });

  const { data: authorDetails } = useQuery({
    queryKey: ['superadmin-author-details', expandedAuthor?.id, expandedAuthor?.type],
    queryFn: () => {
      if (!expandedAuthor) return null;
      return expandedAuthor.type === 'problems'
        ? apiHelpers.superadmin.authors.problems(expandedAuthor.id, { page: 0, size: 50 })
        : apiHelpers.superadmin.authors.tracks(expandedAuthor.id, { page: 0, size: 50 });
    },
    enabled: expandedAuthor !== null,
  });

  const assignMutation = useMutation({
    mutationFn: (userId: number) => apiHelpers.superadmin.authors.assign(userId),
    onSuccess: () => {
      toast.success('Author role assigned');
      queryClient.invalidateQueries({ queryKey: ['superadmin-authors'] });
      setAssignUserId('');
    },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Failed to assign author'),
  });

  const revokeMutation = useMutation({
    mutationFn: (userId: number) => apiHelpers.superadmin.authors.revoke(userId),
    onSuccess: () => {
      toast.success('Author role revoked');
      queryClient.invalidateQueries({ queryKey: ['superadmin-authors'] });
    },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Failed to revoke author'),
  });

  const handleAssign = () => {
    const id = parseInt(assignUserId);
    if (!id || isNaN(id)) { toast.error('Enter a valid user ID'); return; }
    assignMutation.mutate(id);
  };

  const handleRevoke = (userId: number) => {
    if (window.confirm('Revoke author role from this user?')) {
      revokeMutation.mutate(userId);
    }
  };

  const toggleExpand = (authorId: number, type: 'problems' | 'tracks') => {
    if (expandedAuthor?.id === authorId && expandedAuthor.type === type) {
      setExpandedAuthor(null);
    } else {
      setExpandedAuthor({ id: authorId, type });
    }
  };

  return (
    <div className="space-y-6">
      {/* Assign Author */}
      <div className="bg-white rounded-lg border border-gray-200 p-6">
        <h3 className="text-lg font-semibold text-gray-900 mb-4">Assign Author Role</h3>
        <div className="flex gap-3">
          <input
            type="number"
            value={assignUserId}
            onChange={(e) => setAssignUserId(e.target.value)}
            placeholder="User ID"
            className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 w-48"
          />
          <button
            onClick={handleAssign}
            disabled={assignMutation.isPending}
            className="px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 disabled:opacity-50 transition-colors flex items-center gap-2"
          >
            <Plus className="w-4 h-4" />
            {assignMutation.isPending ? 'Assigning...' : 'Assign Author'}
          </button>
        </div>
      </div>

      {/* Authors List */}
      <div className="bg-white rounded-lg border border-gray-200 overflow-hidden">
        {isLoading ? (
          <div className="flex items-center justify-center py-12">
            <Loader2 className="h-8 w-8 animate-spin text-primary-600" />
            <span className="ml-3 text-gray-600">Loading authors...</span>
          </div>
        ) : data?.data?.content?.length === 0 ? (
          <div className="flex flex-col items-center justify-center py-12">
            <BookOpen className="h-12 w-12 text-gray-400" />
            <h3 className="mt-4 text-lg font-medium text-gray-900">No authors found</h3>
          </div>
        ) : (
          <>
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Author</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Content</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {data?.data?.content?.map((author: any) => (
                  <AuthorRow
                    key={author.userId}
                    author={author}
                    expandedAuthor={expandedAuthor}
                    onToggle={toggleExpand}
                    onRevoke={() => handleRevoke(author.userId)}
                    revoking={revokeMutation.isPending}
                    details={expandedAuthor?.id === author.userId ? authorDetails?.data?.content : null}
                    detailsType={expandedAuthor?.id === author.userId ? expandedAuthor!.type : null}
                  />
                ))}
              </tbody>
            </table>

            {(data?.data?.totalPages ?? 0) > 1 && (
              <Pagination page={page} totalPages={data!.data!.totalPages} onPageChange={setPage} />
            )}
          </>
        )}
      </div>
    </div>
  );
}

function AuthorRow({ author, expandedAuthor, onToggle, onRevoke, revoking, details, detailsType }: {
  author: any;
  expandedAuthor: { id: number; type: string } | null;
  onToggle: (id: number, type: 'problems' | 'tracks') => void;
  onRevoke: () => void;
  revoking: boolean;
  details: any[] | null;
  detailsType: string | null;
}) {
  const isExpanded = expandedAuthor?.id === author.userId;

  return (
    <>
      <tr className="hover:bg-gray-50">
        <td className="px-6 py-4">
          <div className="flex items-center">
            <div className="h-10 w-10 rounded-full bg-blue-100 flex items-center justify-center">
              <span className="text-blue-700 font-medium">
                {author.firstName?.[0] || author.email?.[0]?.toUpperCase() || 'A'}
              </span>
            </div>
            <div className="ml-4">
              <div className="text-sm font-medium text-gray-900">
                {author.firstName && author.lastName ? `${author.firstName} ${author.lastName}` : author.email}
              </div>
              <div className="text-sm text-gray-500">{author.email}</div>
            </div>
          </div>
        </td>
        <td className="px-6 py-4">
          <div className="flex items-center gap-3">
            <button
              onClick={() => onToggle(author.userId, 'problems')}
              className={`flex items-center gap-1 text-sm ${isExpanded && detailsType === 'problems' ? 'text-primary-700 font-medium' : 'text-primary-600'} hover:text-primary-700`}
            >
              <Eye className="w-4 h-4" />
              Problems
            </button>
            <button
              onClick={() => onToggle(author.userId, 'tracks')}
              className={`flex items-center gap-1 text-sm ${isExpanded && detailsType === 'tracks' ? 'text-primary-700 font-medium' : 'text-primary-600'} hover:text-primary-700`}
            >
              <Eye className="w-4 h-4" />
              Tracks
            </button>
          </div>
        </td>
        <td className="px-6 py-4">
          <button
            onClick={onRevoke}
            disabled={revoking}
            className="text-red-600 hover:text-red-900 disabled:opacity-50"
            title="Revoke Author"
          >
            <Trash2 className="h-5 w-5" />
          </button>
        </td>
      </tr>
      {isExpanded && (
        <tr>
          <td colSpan={3} className="px-6 py-4 bg-gray-50">
            {!details ? (
              <div className="flex items-center gap-2 text-sm text-gray-500">
                <Loader2 className="w-4 h-4 animate-spin" /> Loading {detailsType}...
              </div>
            ) : details.length === 0 ? (
              <p className="text-sm text-gray-500">No {detailsType} by this author</p>
            ) : (
              <div className="space-y-2">
                <p className="text-xs font-medium text-gray-500 uppercase">{detailsType} ({details.length})</p>
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-2">
                  {details.map((item: any) => (
                    <div key={item.problemId || item.trackId} className="p-3 bg-white rounded border border-gray-200">
                      <p className="text-sm font-medium text-gray-900">{item.title || item.trackName}</p>
                      {item.difficulty && (
                        <span className={`mt-1 inline-block px-2 py-0.5 rounded-full text-xs font-medium ${
                          item.difficulty === 'EASY' ? 'bg-green-100 text-green-700' :
                          item.difficulty === 'MEDIUM' ? 'bg-yellow-100 text-yellow-700' :
                          'bg-red-100 text-red-700'
                        }`}>
                          {item.difficulty}
                        </span>
                      )}
                      {item.status && (
                        <span className={`mt-1 inline-block ml-1 px-2 py-0.5 rounded-full text-xs font-medium ${
                          item.status === 'PUBLISHED' ? 'bg-green-100 text-green-700' : 'bg-yellow-100 text-yellow-700'
                        }`}>
                          {item.status}
                        </span>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            )}
          </td>
        </tr>
      )}
    </>
  );
}

function AuditLogsTab() {
  const [page, setPage] = useState(0);
  const [actionFilter, setActionFilter] = useState('');
  const [targetTypeFilter, setTargetTypeFilter] = useState('');

  const { data, isLoading } = useQuery({
    queryKey: ['superadmin-audit-logs', page, actionFilter, targetTypeFilter],
    queryFn: () => apiHelpers.superadmin.auditLogs({
      page,
      size: 25,
      action: actionFilter || undefined,
      targetType: targetTypeFilter || undefined,
    }),
  });

  return (
    <div className="space-y-6">
      {/* Filters */}
      <div className="bg-white rounded-lg border border-gray-200 p-4">
        <div className="flex flex-col sm:flex-row gap-4">
          <div className="sm:w-48">
            <label className="block text-sm font-medium text-gray-700 mb-1">Action</label>
            <select
              value={actionFilter}
              onChange={(e) => { setActionFilter(e.target.value); setPage(0); }}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
            >
              <option value="">All Actions</option>
              <option value="CREATE">Create</option>
              <option value="UPDATE">Update</option>
              <option value="DELETE">Delete</option>
              <option value="APPROVE">Approve</option>
              <option value="REJECT">Reject</option>
              <option value="PUBLISH">Publish</option>
              <option value="ASSIGN_ROLE">Assign Role</option>
              <option value="REVOKE_ROLE">Revoke Role</option>
            </select>
          </div>
          <div className="sm:w-48">
            <label className="block text-sm font-medium text-gray-700 mb-1">Target Type</label>
            <select
              value={targetTypeFilter}
              onChange={(e) => { setTargetTypeFilter(e.target.value); setPage(0); }}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
            >
              <option value="">All Types</option>
              <option value="USER">User</option>
              <option value="PROBLEM">Problem</option>
              <option value="CONTEST">Contest</option>
              <option value="TRACK">Track</option>
            </select>
          </div>
        </div>
      </div>

      {/* Logs Table */}
      <div className="bg-white rounded-lg border border-gray-200 overflow-hidden">
        {isLoading ? (
          <div className="flex items-center justify-center py-12">
            <Loader2 className="h-8 w-8 animate-spin text-primary-600" />
            <span className="ml-3 text-gray-600">Loading audit logs...</span>
          </div>
        ) : data?.data?.content?.length === 0 ? (
          <div className="flex flex-col items-center justify-center py-12">
            <FileText className="h-12 w-12 text-gray-400" />
            <h3 className="mt-4 text-lg font-medium text-gray-900">No audit logs found</h3>
            <p className="mt-1 text-gray-500">Try adjusting your filters</p>
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Timestamp</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Action</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Target Type</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Performed By</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Details</th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {data?.data?.content?.map((log: any, idx: number) => (
                    <tr key={log.auditLogId || idx} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600">
                        {new Date(log.createdAt || log.timestamp).toLocaleString()}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                          log.action === 'CREATE' ? 'bg-green-100 text-green-700' :
                          log.action === 'DELETE' ? 'bg-red-100 text-red-700' :
                          log.action === 'UPDATE' ? 'bg-blue-100 text-blue-700' :
                          log.action === 'APPROVE' ? 'bg-green-100 text-green-700' :
                          log.action === 'REJECT' ? 'bg-red-100 text-red-700' :
                          'bg-gray-100 text-gray-700'
                        }`}>
                          {log.action}
                        </span>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600">
                        {log.targetType}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                        {log.performedByEmail || log.performedBy || '-'}
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-500 max-w-xs truncate">
                        {log.details || log.description || '-'}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {(data?.data?.totalPages ?? 0) > 1 && (
              <Pagination page={page} totalPages={data!.data!.totalPages} onPageChange={setPage} />
            )}
          </>
        )}
      </div>
    </div>
  );
}

function Pagination({ page, totalPages, onPageChange }: { page: number; totalPages: number; onPageChange: (p: number) => void }) {
  return (
    <div className="px-6 py-4 border-t border-gray-200 flex items-center justify-between">
      <span className="text-sm text-gray-700">Page {page + 1} of {totalPages}</span>
      <div className="flex gap-2">
        <button
          onClick={() => onPageChange(page - 1)}
          disabled={page === 0}
          className="px-3 py-1 text-sm border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50"
        >
          Previous
        </button>
        <button
          onClick={() => onPageChange(page + 1)}
          disabled={page >= totalPages - 1}
          className="px-3 py-1 text-sm border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50"
        >
          Next
        </button>
      </div>
    </div>
  );
}

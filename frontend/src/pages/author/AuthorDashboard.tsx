import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { apiHelpers } from '../../services/api';
import { useAuthStore } from '../../store/authStore';
import { toast } from 'react-hot-toast';
import { Plus, Trash2, Send, Square, Pencil, ChevronUp, Loader2, ShieldAlert } from 'lucide-react';

type Tab = 'problems' | 'contests' | 'tracks';

export default function AuthorDashboard() {
  const { user } = useAuthStore();
  const [activeTab, setActiveTab] = useState<Tab>('problems');

  const isAuthor = user?.roles?.some((r: string) => ['AUTHOR', 'ADMIN', 'SUPERADMIN'].includes(r));

  if (!isAuthor) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50">
        <div className="text-center">
          <ShieldAlert className="mx-auto h-12 w-12 text-gray-400" />
          <h1 className="mt-4 text-xl font-semibold text-gray-900">Access Denied</h1>
          <p className="mt-2 text-gray-600">Author privileges required</p>
        </div>
      </div>
    );
  }

  const tabs: { id: Tab; label: string }[] = [
    { id: 'problems', label: 'My Problems' },
    { id: 'contests', label: 'My Contests' },
    { id: 'tracks', label: 'My Tracks' },
  ];

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900">Author Dashboard</h1>
          <p className="mt-1 text-gray-600">Create and manage problems, contests, and learning tracks</p>
        </div>

        <div className="border-b border-gray-200 mb-6">
          <nav className="flex gap-6">
            {tabs.map((tab) => (
              <button
                key={tab.id}
                onClick={() => setActiveTab(tab.id)}
                className={`py-3 px-1 border-b-2 font-medium text-sm transition-colors ${
                  activeTab === tab.id
                    ? 'border-primary-600 text-primary-600'
                    : 'border-transparent text-gray-500 hover:text-gray-700'
                }`}
              >
                {tab.label}
              </button>
            ))}
          </nav>
        </div>

        {activeTab === 'problems' && <ProblemsTab />}
        {activeTab === 'contests' && <ContestsTab />}
        {activeTab === 'tracks' && <TracksTab />}
      </div>
    </div>
  );
}

/* ───────────────────────── Problems Tab ───────────────────────── */

function ProblemsTab() {
  const queryClient = useQueryClient();
  const [page, setPage] = useState(0);
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({
    title: '',
    slug: '',
    difficulty: 'EASY',
    description: '',
    maxScore: 100,
    timeLimitMs: 2000,
    memoryLimitKb: 262144,
  });

  const { data, isLoading } = useQuery({
    queryKey: ['author-problems', page],
    queryFn: () => apiHelpers.author.problems.list({ page, size: 20 }),
  });

  const createMutation = useMutation({
    mutationFn: (data: typeof form) => apiHelpers.problems.create(data),
    onSuccess: () => {
      toast.success('Problem created');
      queryClient.invalidateQueries({ queryKey: ['author-problems'] });
      setShowCreate(false);
      setForm({ title: '', slug: '', difficulty: 'EASY', description: '', maxScore: 100, timeLimitMs: 2000, memoryLimitKb: 262144 });
    },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Failed to create problem'),
  });

  const publishMutation = useMutation({
    mutationFn: (id: number) => apiHelpers.author.problems.publish(id),
    onSuccess: () => { toast.success('Problem published'); queryClient.invalidateQueries({ queryKey: ['author-problems'] }); },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Publish failed'),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => apiHelpers.author.problems.delete(id),
    onSuccess: () => { toast.success('Problem deleted'); queryClient.invalidateQueries({ queryKey: ['author-problems'] }); },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Delete failed'),
  });

  const handleCreate = (e: React.FormEvent) => {
    e.preventDefault();
    createMutation.mutate(form);
  };

  return (
    <div className="space-y-6">
      {/* Create toggle */}
      <div className="flex items-center justify-between">
        <h2 className="text-lg font-semibold text-gray-900">Problems</h2>
        <button
          onClick={() => setShowCreate(!showCreate)}
          className="flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
        >
          {showCreate ? <ChevronUp className="w-4 h-4" /> : <Plus className="w-4 h-4" />}
          {showCreate ? 'Cancel' : 'Create Problem'}
        </button>
      </div>

      {/* Create form */}
      {showCreate && (
        <form onSubmit={handleCreate} className="bg-white rounded-lg border border-gray-200 p-6 space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Title</label>
              <input
                required
                value={form.title}
                onChange={(e) => setForm({ ...form, title: e.target.value })}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Slug</label>
              <input
                required
                value={form.slug}
                onChange={(e) => setForm({ ...form, slug: e.target.value })}
                placeholder="e.g. two-sum"
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Difficulty</label>
              <select
                value={form.difficulty}
                onChange={(e) => setForm({ ...form, difficulty: e.target.value })}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              >
                <option value="EASY">Easy</option>
                <option value="MEDIUM">Medium</option>
                <option value="HARD">Hard</option>
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Max Score</label>
              <input
                type="number"
                required
                value={form.maxScore}
                onChange={(e) => setForm({ ...form, maxScore: Number(e.target.value) })}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Time Limit (ms)</label>
              <input
                type="number"
                required
                value={form.timeLimitMs}
                onChange={(e) => setForm({ ...form, timeLimitMs: Number(e.target.value) })}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Memory Limit (KB)</label>
              <input
                type="number"
                required
                value={form.memoryLimitKb}
                onChange={(e) => setForm({ ...form, memoryLimitKb: Number(e.target.value) })}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              />
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
            <textarea
              required
              rows={4}
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
            />
          </div>
          <div className="flex justify-end">
            <button
              type="submit"
              disabled={createMutation.isPending}
              className="flex items-center gap-2 px-6 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 disabled:opacity-50 transition-colors"
            >
              {createMutation.isPending ? <Loader2 className="w-4 h-4 animate-spin" /> : <Plus className="w-4 h-4" />}
              Create Problem
            </button>
          </div>
        </form>
      )}

      {/* Table */}
      <div className="bg-white rounded-lg border border-gray-200 overflow-hidden">
        {isLoading ? (
          <div className="flex items-center justify-center py-12">
            <Loader2 className="h-8 w-8 animate-spin text-primary-600" />
            <span className="ml-3 text-gray-600">Loading problems...</span>
          </div>
        ) : data?.data?.content?.length === 0 ? (
          <div className="p-12 text-center text-gray-500">No problems yet. Create your first one!</div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Title</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Slug</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Difficulty</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Score</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {data?.data?.content?.map((p: any) => (
                    <tr key={p.problemId} className="hover:bg-gray-50">
                      <td className="px-6 py-4 text-sm font-medium text-gray-900">{p.title}</td>
                      <td className="px-6 py-4 text-sm text-gray-500 font-mono">{p.slug}</td>
                      <td className="px-6 py-4">
                        <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                          p.difficulty === 'EASY' ? 'bg-green-100 text-green-700' :
                          p.difficulty === 'MEDIUM' ? 'bg-yellow-100 text-yellow-700' :
                          'bg-red-100 text-red-700'
                        }`}>{p.difficulty}</span>
                      </td>
                      <td className="px-6 py-4">
                        <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                          p.status === 'PUBLISHED' ? 'bg-green-100 text-green-700' : 'bg-yellow-100 text-yellow-700'
                        }`}>{p.status}</span>
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-900">{p.maxScore}</td>
                      <td className="px-6 py-4">
                        <div className="flex items-center gap-2">
                          <button title="Edit" className="text-blue-600 hover:text-blue-900">
                            <Pencil className="h-4 w-4" />
                          </button>
                          {p.status === 'DRAFT' && (
                            <button
                              title="Publish"
                              onClick={() => publishMutation.mutate(p.problemId)}
                              disabled={publishMutation.isPending}
                              className="text-green-600 hover:text-green-900 disabled:opacity-50"
                            >
                              <Send className="h-4 w-4" />
                            </button>
                          )}
                          <button
                            title="Delete"
                            onClick={() => { if (window.confirm('Delete this problem?')) deleteMutation.mutate(p.problemId); }}
                            disabled={deleteMutation.isPending}
                            className="text-red-600 hover:text-red-900 disabled:opacity-50"
                          >
                            <Trash2 className="h-4 w-4" />
                          </button>
                        </div>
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

/* ───────────────────────── Contests Tab ───────────────────────── */

function ContestsTab() {
  const queryClient = useQueryClient();
  const [page, setPage] = useState(0);
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({
    contestName: '',
    description: '',
    startTime: '',
    endTime: '',
    visibility: 'PUBLIC',
  });

  const { data, isLoading } = useQuery({
    queryKey: ['author-contests', page],
    queryFn: () => apiHelpers.author.contests.list({ page, size: 20 }),
  });

  const createMutation = useMutation({
    mutationFn: (data: typeof form) => apiHelpers.author.contests.create(data),
    onSuccess: () => {
      toast.success('Contest created');
      queryClient.invalidateQueries({ queryKey: ['author-contests'] });
      setShowCreate(false);
      setForm({ contestName: '', description: '', startTime: '', endTime: '', visibility: 'PUBLIC' });
    },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Failed to create contest'),
  });

  const publishMutation = useMutation({
    mutationFn: (id: number) => apiHelpers.author.contests.publish(id),
    onSuccess: () => { toast.success('Contest published'); queryClient.invalidateQueries({ queryKey: ['author-contests'] }); },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Publish failed'),
  });

  const endMutation = useMutation({
    mutationFn: (id: number) => apiHelpers.author.contests.end(id),
    onSuccess: () => { toast.success('Contest ended'); queryClient.invalidateQueries({ queryKey: ['author-contests'] }); },
    onError: (err: any) => toast.error(err.response?.data?.message || 'End failed'),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => apiHelpers.author.contests.delete(id),
    onSuccess: () => { toast.success('Contest deleted'); queryClient.invalidateQueries({ queryKey: ['author-contests'] }); },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Delete failed'),
  });

  const handleCreate = (e: React.FormEvent) => {
    e.preventDefault();
    createMutation.mutate(form);
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-lg font-semibold text-gray-900">Contests</h2>
        <button
          onClick={() => setShowCreate(!showCreate)}
          className="flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
        >
          {showCreate ? <ChevronUp className="w-4 h-4" /> : <Plus className="w-4 h-4" />}
          {showCreate ? 'Cancel' : 'Create Contest'}
        </button>
      </div>

      {showCreate && (
        <form onSubmit={handleCreate} className="bg-white rounded-lg border border-gray-200 p-6 space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Contest Name</label>
              <input
                required
                value={form.contestName}
                onChange={(e) => setForm({ ...form, contestName: e.target.value })}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Visibility</label>
              <select
                value={form.visibility}
                onChange={(e) => setForm({ ...form, visibility: e.target.value })}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              >
                <option value="PUBLIC">Public</option>
                <option value="RESTRICTED">Restricted</option>
                <option value="PRIVATE">Private</option>
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Start Time</label>
              <input
                type="datetime-local"
                required
                value={form.startTime}
                onChange={(e) => setForm({ ...form, startTime: e.target.value })}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">End Time</label>
              <input
                type="datetime-local"
                required
                value={form.endTime}
                onChange={(e) => setForm({ ...form, endTime: e.target.value })}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              />
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
            <textarea
              required
              rows={3}
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
            />
          </div>
          <div className="flex justify-end">
            <button
              type="submit"
              disabled={createMutation.isPending}
              className="flex items-center gap-2 px-6 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 disabled:opacity-50 transition-colors"
            >
              {createMutation.isPending ? <Loader2 className="w-4 h-4 animate-spin" /> : <Plus className="w-4 h-4" />}
              Create Contest
            </button>
          </div>
        </form>
      )}

      <div className="bg-white rounded-lg border border-gray-200 overflow-hidden">
        {isLoading ? (
          <div className="flex items-center justify-center py-12">
            <Loader2 className="h-8 w-8 animate-spin text-primary-600" />
            <span className="ml-3 text-gray-600">Loading contests...</span>
          </div>
        ) : data?.data?.content?.length === 0 ? (
          <div className="p-12 text-center text-gray-500">No contests yet. Create your first one!</div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Name</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Start</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">End</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Problems</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {data?.data?.content?.map((c: any) => (
                    <tr key={c.contestId} className="hover:bg-gray-50">
                      <td className="px-6 py-4 text-sm font-medium text-gray-900">{c.contestName}</td>
                      <td className="px-6 py-4">
                        <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                          c.status === 'RUNNING' ? 'bg-green-100 text-green-700' :
                          c.status === 'SCHEDULED' ? 'bg-blue-100 text-blue-700' :
                          c.status === 'COMPLETED' ? 'bg-gray-100 text-gray-700' :
                          'bg-yellow-100 text-yellow-700'
                        }`}>{c.status}</span>
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-500">{c.startTime ? new Date(c.startTime).toLocaleString() : '-'}</td>
                      <td className="px-6 py-4 text-sm text-gray-500">{c.endTime ? new Date(c.endTime).toLocaleString() : '-'}</td>
                      <td className="px-6 py-4 text-sm text-gray-900">{c.problems?.length ?? 0}</td>
                      <td className="px-6 py-4">
                        <div className="flex items-center gap-2">
                          {c.status === 'DRAFT' && (
                            <button
                              title="Publish"
                              onClick={() => publishMutation.mutate(c.contestId)}
                              disabled={publishMutation.isPending}
                              className="text-green-600 hover:text-green-900 disabled:opacity-50"
                            >
                              <Send className="h-4 w-4" />
                            </button>
                          )}
                          {c.status === 'RUNNING' && (
                            <button
                              title="End Contest"
                              onClick={() => { if (window.confirm('End this contest?')) endMutation.mutate(c.contestId); }}
                              disabled={endMutation.isPending}
                              className="text-orange-600 hover:text-orange-900 disabled:opacity-50"
                            >
                              <Square className="h-4 w-4" />
                            </button>
                          )}
                          <button
                            title="Delete"
                            onClick={() => { if (window.confirm('Delete this contest?')) deleteMutation.mutate(c.contestId); }}
                            disabled={deleteMutation.isPending}
                            className="text-red-600 hover:text-red-900 disabled:opacity-50"
                          >
                            <Trash2 className="h-4 w-4" />
                          </button>
                        </div>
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

/* ───────────────────────── Tracks Tab ───────────────────────── */

function TracksTab() {
  const queryClient = useQueryClient();
  const [page, setPage] = useState(0);
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({
    trackName: '',
    description: '',
    visibility: 'PUBLIC',
  });

  const { data, isLoading } = useQuery({
    queryKey: ['author-tracks', page],
    queryFn: () => apiHelpers.author.tracks.list({ page, size: 20 }),
  });

  const createMutation = useMutation({
    mutationFn: (data: typeof form) => apiHelpers.author.tracks.create(data),
    onSuccess: () => {
      toast.success('Track created');
      queryClient.invalidateQueries({ queryKey: ['author-tracks'] });
      setShowCreate(false);
      setForm({ trackName: '', description: '', visibility: 'PUBLIC' });
    },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Failed to create track'),
  });

  const publishMutation = useMutation({
    mutationFn: (id: number) => apiHelpers.author.tracks.publish(id),
    onSuccess: () => { toast.success('Track published'); queryClient.invalidateQueries({ queryKey: ['author-tracks'] }); },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Publish failed'),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => apiHelpers.author.tracks.delete(id),
    onSuccess: () => { toast.success('Track deleted'); queryClient.invalidateQueries({ queryKey: ['author-tracks'] }); },
    onError: (err: any) => toast.error(err.response?.data?.message || 'Delete failed'),
  });

  const handleCreate = (e: React.FormEvent) => {
    e.preventDefault();
    createMutation.mutate(form);
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-lg font-semibold text-gray-900">Learning Tracks</h2>
        <button
          onClick={() => setShowCreate(!showCreate)}
          className="flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
        >
          {showCreate ? <ChevronUp className="w-4 h-4" /> : <Plus className="w-4 h-4" />}
          {showCreate ? 'Cancel' : 'Create Track'}
        </button>
      </div>

      {showCreate && (
        <form onSubmit={handleCreate} className="bg-white rounded-lg border border-gray-200 p-6 space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Track Name</label>
              <input
                required
                value={form.trackName}
                onChange={(e) => setForm({ ...form, trackName: e.target.value })}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Visibility</label>
              <select
                value={form.visibility}
                onChange={(e) => setForm({ ...form, visibility: e.target.value })}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              >
                <option value="PUBLIC">Public</option>
                <option value="RESTRICTED">Restricted</option>
                <option value="PRIVATE">Private</option>
              </select>
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
            <textarea
              required
              rows={3}
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
            />
          </div>
          <div className="flex justify-end">
            <button
              type="submit"
              disabled={createMutation.isPending}
              className="flex items-center gap-2 px-6 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 disabled:opacity-50 transition-colors"
            >
              {createMutation.isPending ? <Loader2 className="w-4 h-4 animate-spin" /> : <Plus className="w-4 h-4" />}
              Create Track
            </button>
          </div>
        </form>
      )}

      <div className="bg-white rounded-lg border border-gray-200 overflow-hidden">
        {isLoading ? (
          <div className="flex items-center justify-center py-12">
            <Loader2 className="h-8 w-8 animate-spin text-primary-600" />
            <span className="ml-3 text-gray-600">Loading tracks...</span>
          </div>
        ) : data?.data?.content?.length === 0 ? (
          <div className="p-12 text-center text-gray-500">No tracks yet. Create your first one!</div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Name</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Visibility</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Problems</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Enrolled</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {data?.data?.content?.map((t: any) => (
                    <tr key={t.trackId} className="hover:bg-gray-50">
                      <td className="px-6 py-4 text-sm font-medium text-gray-900">{t.trackName}</td>
                      <td className="px-6 py-4">
                        <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                          t.visibility === 'PUBLIC' ? 'bg-green-100 text-green-700' :
                          t.visibility === 'RESTRICTED' ? 'bg-yellow-100 text-yellow-700' :
                          'bg-red-100 text-red-700'
                        }`}>{t.visibility}</span>
                      </td>
                      <td className="px-6 py-4">
                        <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                          t.status === 'PUBLISHED' ? 'bg-green-100 text-green-700' : 'bg-yellow-100 text-yellow-700'
                        }`}>{t.status}</span>
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-900">{t.problemCount ?? 0}</td>
                      <td className="px-6 py-4 text-sm text-gray-900">{t.enrollmentCount ?? 0}</td>
                      <td className="px-6 py-4">
                        <div className="flex items-center gap-2">
                          {t.status === 'DRAFT' && (
                            <button
                              title="Publish"
                              onClick={() => publishMutation.mutate(t.trackId)}
                              disabled={publishMutation.isPending}
                              className="text-green-600 hover:text-green-900 disabled:opacity-50"
                            >
                              <Send className="h-4 w-4" />
                            </button>
                          )}
                          <button
                            title="Delete"
                            onClick={() => { if (window.confirm('Delete this track?')) deleteMutation.mutate(t.trackId); }}
                            disabled={deleteMutation.isPending}
                            className="text-red-600 hover:text-red-900 disabled:opacity-50"
                          >
                            <Trash2 className="h-4 w-4" />
                          </button>
                        </div>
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

/* ───────────────────────── Shared Pagination ───────────────────────── */

function Pagination({ page, totalPages, onPageChange }: { page: number; totalPages: number; onPageChange: (p: number) => void }) {
  return (
    <div className="px-6 py-4 border-t border-gray-200 flex items-center justify-between">
      <span className="text-sm text-gray-700">Page {page + 1} of {totalPages}</span>
      <div className="flex gap-2">
        <button
          onClick={() => onPageChange(page - 1)}
          disabled={page === 0}
          className="px-3 py-1 text-sm border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
        >
          Previous
        </button>
        <button
          onClick={() => onPageChange(page + 1)}
          disabled={page >= totalPages - 1}
          className="px-3 py-1 text-sm border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
        >
          Next
        </button>
      </div>
    </div>
  );
}

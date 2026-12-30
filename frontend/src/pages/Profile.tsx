import React, { useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';
import { useAuthStore, getDisplayName } from '../store/authStore';
import { formatDistanceToNow } from 'date-fns';

interface ProfileStats {
  solvedProblems: number;
  totalSubmissions: number;
  acceptanceRate: number;
  contestsRegistered: number;
  contestsCompleted: number;
  tracksEnrolled: number;
  tracksCompleted: number;
  currentStreak: number;
  maxStreak: number;
}

const Profile: React.FC = () => {
  const { username } = useParams<{ username: string }>();
  const { user, isAuthenticated } = useAuthStore();
  const isOwnProfile = !username || (isAuthenticated && getDisplayName(user) === username);
  const canLoad = !!username || isAuthenticated;

  const { data: profile } = useQuery({
    queryKey: ['profile', username || 'me'],
    queryFn: () => apiHelpers.profile.get(),
    enabled: canLoad,
  });

  const { data: stats } = useQuery({
    queryKey: ['profile-stats', user?.userId],
    queryFn: () => apiHelpers.profile.stats.overall(user!.userId),
    enabled: isAuthenticated && !!user?.userId,
  });

  const { data: submissions } = useQuery({
    queryKey: ['profile-submissions', username || 'me'],
    queryFn: () => apiHelpers.submissions.list({ page: 0, size: 10 }),
    enabled: canLoad,
  });

  const { data: contests } = useQuery({
    queryKey: ['profile-contests', username || 'me'],
    queryFn: () => apiHelpers.contests.list({ page: 0, size: 5 }),
    enabled: canLoad,
  });

  const { data: tracks } = useQuery({
    queryKey: ['profile-tracks', username || 'me'],
    queryFn: () => apiHelpers.tracks.list({ page: 0, size: 5 }),
    enabled: canLoad,
  });

  const [activeTab, setActiveTab] = useState<'overview' | 'submissions' | 'contests' | 'tracks'>('overview');

  if (!profile) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-4 border-primary-600 border-t-transparent"></div>
      </div>
    );
  }

  const u = profile.data;
  const displayName = u.firstName && u.lastName ? `${u.firstName} ${u.lastName}` : u.firstName || u.email;
  const s = stats?.data as ProfileStats | undefined;

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Profile Header */}
      <header className="bg-gradient-to-br from-primary-900 via-primary-800 to-indigo-900 text-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
          <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-8">
            <div className="flex items-center gap-6">
              <div className="relative">
                <div className="w-32 h-32 rounded-full bg-white/10 flex items-center justify-center border-4 border-white/20">
                  {u.profileUrl ? (
                    <img src={u.profileUrl} alt={displayName} className="w-28 h-28 rounded-full" />
                  ) : (
                    <span className="text-4xl font-bold text-white/80">{displayName.charAt(0).toUpperCase()}</span>
                  )}
                </div>
                {isOwnProfile && (
                  <button className="absolute bottom-0 right-0 w-8 h-8 bg-primary-600 rounded-full flex items-center justify-center hover:bg-primary-700 transition-colors">
                    <svg className="w-4 h-4 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                    </svg>
                  </button>
                )}
              </div>
              <div>
                <div className="flex items-center gap-3">
                  <h1 className="text-3xl font-bold">{displayName}</h1>
                </div>
                <p className="text-primary-200 mt-1">
                  {u.roles?.has?.('AUTHOR') || (Array.isArray(u.roles) && u.roles.includes('AUTHOR')) ? 'Problem Author' : 'Competitive Programmer'}
                </p>
                <p className="text-primary-300 text-sm mt-2">
                  Member since {u.createdAt ? new Date(u.createdAt).toLocaleDateString('en-US', { month: 'long', year: 'numeric' }) : 'N/A'}
                </p>
                {u.bio && <p className="text-primary-100 mt-3 max-w-md">{u.bio}</p>}
                {u.collegeName && <p className="text-primary-200 text-sm mt-1">{u.collegeName}</p>}
                {u.cityName && u.countryName && <p className="text-primary-300 text-sm">{u.cityName}, {u.countryName}</p>}
              </div>
            </div>

            <div className="flex flex-wrap gap-3">
              {isOwnProfile && (
                <button className="px-6 py-2 bg-white text-primary-900 rounded-lg font-semibold hover:bg-primary-50 transition-colors">
                  Edit Profile
                </button>
              )}
            </div>
          </div>
        </div>
      </header>

      {/* Stats Bar */}
      <div className="-mt-6 px-4 sm:px-6 lg:px-8 pb-8">
        <div className="max-w-7xl mx-auto">
          <div className="bg-white rounded-2xl border border-gray-200 p-6 shadow-sm">
            <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-7 gap-6 text-center">
              <StatCard label="Solved" value={s?.solvedProblems || 0} />
              <StatCard label="Submissions" value={s?.totalSubmissions || 0} />
              <StatCard label="Acceptance" value={`${s?.acceptanceRate?.toFixed(1) || 0}%`} />
              <StatCard label="Contests" value={s?.contestsRegistered || 0} />
              <StatCard label="Tracks" value={s?.tracksCompleted || 0} />
              <StatCard label="Streak" value={`${s?.currentStreak || 0}d`} />
              <StatCard label="Max Streak" value={`${s?.maxStreak || 0}d`} />
            </div>
          </div>
        </div>
      </div>

      {/* Tabs */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="border-b border-gray-200 mb-6">
          <nav className="flex gap-8" aria-label="Tabs">
            {[
              { id: 'overview', label: 'Overview' },
              { id: 'submissions', label: 'Submissions', count: submissions?.data?.totalElements },
              { id: 'contests', label: 'Contests', count: contests?.data?.totalElements },
              { id: 'tracks', label: 'Tracks', count: tracks?.data?.totalElements },
            ].map((tab) => (
              <button
                key={tab.id}
                onClick={() => setActiveTab(tab.id as any)}
                className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
                  activeTab === tab.id
                    ? 'border-primary-600 text-primary-600'
                    : 'border-transparent text-gray-500 hover:text-gray-700'
                }`}
              >
                {tab.label}
                {tab.count !== undefined && tab.count > 0 && (
                  <span className="ml-2 px-2 py-0.5 bg-gray-100 text-gray-600 rounded-full text-xs">
                    {tab.count}
                  </span>
                )}
              </button>
            ))}
          </nav>
        </div>

        {/* Tab Content */}
        {activeTab === 'overview' && (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            {/* Recent Activity */}
            <div className="lg:col-span-2 space-y-6">
              <div className="bg-white rounded-xl border border-gray-200">
                <div className="p-6 border-b border-gray-200 flex items-center justify-between">
                  <h2 className="text-lg font-semibold text-gray-900">Recent Submissions</h2>
                  <button onClick={() => setActiveTab('submissions')} className="text-sm text-primary-600 hover:text-primary-700 font-medium">
                    View All
                  </button>
                </div>
                <div className="divide-y divide-gray-200">
                  {submissions?.data?.content?.length === 0 ? (
                    <div className="p-6 text-center text-gray-500">No submissions yet</div>
                  ) : (
                    submissions?.data?.content?.slice(0, 5).map((sub: any) => (
                      <div key={sub.submissionId} className="p-4 hover:bg-gray-50 flex items-center justify-between">
                        <div className="flex items-center gap-4">
                          <div className="w-10 h-10 rounded-lg bg-gray-100 flex items-center justify-center">
                            <span className="text-xs font-mono text-gray-600">{(sub.languageName || sub.language)?.toUpperCase()}</span>
                          </div>
                          <div>
                            <Link to={`/problems/${sub.problemSlug}`} className="font-medium text-gray-900 hover:text-primary-600">
                              {sub.problemTitle}
                            </Link>
                            <p className="text-sm text-gray-500">{formatDistanceToNow(new Date(sub.submittedAt), { addSuffix: true })}</p>
                          </div>
                        </div>
                        <span className={`px-3 py-1 rounded-full text-xs font-medium ${
                          (sub.verdict || sub.status) === 'ACCEPTED' ? 'bg-green-100 text-green-700' :
                          (sub.verdict || sub.status) === 'WRONG_ANSWER' ? 'bg-red-100 text-red-700' :
                          (sub.verdict || sub.status) === 'TIME_LIMIT_EXCEEDED' ? 'bg-orange-100 text-orange-700' :
                          (sub.verdict || sub.status) === 'COMPILATION_ERROR' ? 'bg-red-100 text-red-700' :
                          'bg-blue-100 text-blue-700'
                        }`}>
                          {sub.verdict || sub.status}
                        </span>
                      </div>
                    ))
                  )}
                </div>
              </div>
            </div>

            {/* Sidebar */}
            <div className="space-y-6">
              <div className="bg-white rounded-xl border border-gray-200 p-6">
                <h3 className="text-lg font-semibold text-gray-900 mb-4">Account Info</h3>
                <dl className="space-y-3 text-sm">
                  <div className="flex justify-between">
                    <dt className="text-gray-500">Email</dt>
                    <dd className="text-gray-900">{u.email}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-gray-500">Status</dt>
                    <dd>
                      <span className={`px-2 py-0.5 rounded-full text-xs font-medium ${
                        u.accountStatus === 'ACTIVE' ? 'bg-green-100 text-green-700' : 'bg-yellow-100 text-yellow-700'
                      }`}>
                        {u.accountStatus}
                      </span>
                    </dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-gray-500">Roles</dt>
                    <dd className="text-gray-900">{Array.isArray(u.roles) ? u.roles.join(', ') : [...(u.roles || [])].join(', ')}</dd>
                  </div>
                </dl>
              </div>
            </div>
          </div>
        )}

        {activeTab === 'submissions' && (
          <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Problem</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Language</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Score</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Time</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Memory</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Submitted</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {submissions?.data?.content?.map((sub: any) => (
                    <tr key={sub.submissionId} className="hover:bg-gray-50">
                      <td className="px-6 py-4">
                        <Link to={`/problems/${sub.problemSlug}`} className="font-medium text-gray-900 hover:text-primary-600">
                          {sub.problemTitle}
                        </Link>
                      </td>
                      <td className="px-6 py-4 text-sm font-mono text-gray-600">{sub.languageName || sub.language}</td>
                      <td className="px-6 py-4">
                        <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                          (sub.verdict || sub.status) === 'ACCEPTED' ? 'bg-green-100 text-green-700' :
                          (sub.verdict || sub.status) === 'WRONG_ANSWER' ? 'bg-red-100 text-red-700' :
                          (sub.verdict || sub.status) === 'TIME_LIMIT_EXCEEDED' ? 'bg-orange-100 text-orange-700' :
                          (sub.verdict || sub.status) === 'COMPILATION_ERROR' ? 'bg-red-100 text-red-700' :
                          'bg-blue-100 text-blue-700'
                        }`}>
                          {sub.verdict || sub.status}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-900">{sub.score ?? '-'}</td>
                      <td className="px-6 py-4 text-sm text-gray-500">{sub.executionTimeMs != null ? `${sub.executionTimeMs} ms` : '-'}</td>
                      <td className="px-6 py-4 text-sm text-gray-500">{sub.memoryUsedKb != null ? `${(sub.memoryUsedKb / 1024).toFixed(1)} MB` : '-'}</td>
                      <td className="px-6 py-4 text-sm text-gray-500">{new Date(sub.submittedAt).toLocaleString()}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {activeTab === 'contests' && (
          <div className="space-y-4">
            {contests?.data?.content?.map((contest: any) => (
              <Link key={contest.contestId} to={`/contests/${contest.contestId}`} className="block">
                <div className="bg-white rounded-xl border border-gray-200 p-6 hover:shadow-lg hover:border-primary-300 transition-all duration-200">
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-4">
                      <div className="w-12 h-12 rounded-lg bg-primary-100 flex items-center justify-center text-primary-600 font-bold">
                        C
                      </div>
                      <div>
                        <h3 className="font-semibold text-gray-900">{contest.contestName}</h3>
                        <p className="text-sm text-gray-500">{contest.problems?.length || 0} problems</p>
                      </div>
                    </div>
                    <span className={`px-3 py-1 rounded-full text-sm font-medium ${
                      contest.status === 'COMPLETED' ? 'bg-gray-100 text-gray-700' :
                      'bg-green-100 text-green-700'
                    }`}>
                      {contest.status}
                    </span>
                  </div>
                </div>
              </Link>
            ))}
            {contests?.data?.content?.length === 0 && (
              <div className="bg-white rounded-xl border border-gray-200 p-12 text-center text-gray-500">
                No contest participation yet
              </div>
            )}
          </div>
        )}

        {activeTab === 'tracks' && (
          <div className="space-y-4">
            {tracks?.data?.content?.map((track: any) => (
              <Link key={track.trackId} to={`/tracks/${track.trackId}`} className="block">
                <div className="bg-white rounded-xl border border-gray-200 p-6 hover:shadow-lg hover:border-primary-300 transition-all duration-200">
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-4">
                      <div className="w-12 h-12 rounded-lg bg-green-100 flex items-center justify-center text-green-600">
                        T
                      </div>
                      <div>
                        <h3 className="font-semibold text-gray-900">{track.trackName}</h3>
                        <div className="flex items-center gap-4 text-sm text-gray-500 mt-1">
                          <span>{track.problemCount} problems</span>
                          <span>{track.enrollmentCount} enrolled</span>
                          <span className={`px-2 py-0.5 rounded-full text-xs ${
                            track.visibility === 'PUBLIC' ? 'bg-green-100 text-green-700' :
                            track.visibility === 'RESTRICTED' ? 'bg-yellow-100 text-yellow-700' :
                            'bg-red-100 text-red-700'
                          }`}>
                            {track.visibility}
                          </span>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </Link>
            ))}
            {tracks?.data?.content?.length === 0 && (
              <div className="bg-white rounded-xl border border-gray-200 p-12 text-center text-gray-500">
                No tracks enrolled yet. <Link to="/tracks" className="text-primary-600 hover:underline">Browse tracks</Link>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

const StatCard: React.FC<{ label: string; value: number | string }> = ({
  label,
  value,
}) => (
  <div className="p-4">
    <p className="text-2xl font-bold text-gray-900">{value}</p>
    <p className="text-sm text-gray-500">{label}</p>
  </div>
);

export default Profile;

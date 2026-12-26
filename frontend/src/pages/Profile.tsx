import React, { useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';
import { useAuthStore } from '../store/authStore';
import { formatDistanceToNow } from 'date-fns';

interface ProfileStats {
  problemsSolved: number;
  totalSubmissions: number;
  acceptanceRate: number;
  contestsParticipated: number;
  tracksCompleted: number;
  currentStreak: number;
  maxStreak: number;
  rating: number;
  rank: number;
}

const Profile: React.FC = () => {
  const { username } = useParams<{ username: string }>();
  const navigate = useNavigate();
  const { user, isAuthenticated } = useAuthStore();
  const isOwnProfile = isAuthenticated && user?.username === username;

  const { data: profile } = useQuery({
    queryKey: ['profile', username],
    queryFn: () => apiHelpers.profile.get(), // Note: backend might need /users/{username} endpoint
    enabled: !!username,
  });

  const { data: stats } = useQuery({
    queryKey: ['profile-stats', username],
    queryFn: () => apiHelpers.profile.stats.overall(0), // Need userId - might need to fetch user first
    enabled: !!username,
  });

  const { data: submissions } = useQuery({
    queryKey: ['profile-submissions', username],
    queryFn: () => apiHelpers.submissions.list({ page: 0, size: 10 }),
    enabled: !!username,
  });

  const { data: contests } = useQuery({
    queryKey: ['profile-contests', username],
    queryFn: () => apiHelpers.contests.list({ page: 0, size: 5 }),
    enabled: !!username,
  });

  const { data: tracks } = useQuery({
    queryKey: ['profile-tracks', username],
    queryFn: () => apiHelpers.tracks.list({ page: 0, size: 5 }),
    enabled: !!username,
  });

  const [activeTab, setActiveTab] = useState<'overview' | 'submissions' | 'contests' | 'tracks'>('overview');

  if (!profile) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-4 border-primary-600 border-t-transparent"></div>
      </div>
    );
  }

  if (profile.data?.status === 'NOT_FOUND') {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center p-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-4">User Not Found</h1>
          <p className="text-gray-600 mb-4">The profile you're looking for doesn't exist.</p>
          <button onClick={() => navigate(-1)} className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700">
            Go Back
          </button>
        </div>
      </div>
    );
  }

  const u = profile.data;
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
                  {u.avatarUrl ? (
                    <img src={u.avatarUrl} alt={u.username} className="w-28 h-28 rounded-full" />
                  ) : (
                    <span className="text-4xl font-bold text-white/80">{u.username?.charAt(0).toUpperCase()}</span>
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
                  <h1 className="text-3xl font-bold">{u.username}</h1>
                  {u.isVerified && (
                    <svg className="w-5 h-5 text-yellow-400" fill="currentColor" viewBox="0 0 20 20">
                      <path fillRule="evenodd" d="M6.267 3.455a3.066 3.066 0 001.745-.723 3.066 3.066 0 013.976 0 3.066 3.066 0 001.745.723 3.066 3.066 0 012.812 2.812c.051.643.304 1.254.723 1.745a3.066 3.066 0 010 3.976 3.066 3.066 0 00-.723 1.745 3.066 3.066 0 01-2.812 2.812 3.066 3.066 0 00-1.745.723 3.066 3.066 0 01-3.976 0 3.066 3.066 0 00-1.745-.723 3.066 3.066 0 01-2.812-2.812 3.066 3.066 0 00-.723-1.745 3.066 3.066 0 010-3.976 3.066 3.066 0 00.723-1.745 3.066 3.066 0 012.812-2.812zm7.44 5.252a1 1 0 00-1.414-1.414L9 12.586 7.707 11.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                    </svg>
                  )}
                </div>
                <p className="text-primary-200 mt-1">{u.role === 'AUTHOR' ? 'Problem Author' : 'Competitive Programmer'}</p>
                <p className="text-primary-300 text-sm mt-2">Member since {new Date(u.createdAt).toLocaleDateString('en-US', { month: 'long', year: 'numeric' })}</p>
                {u.bio && <p className="text-primary-100 mt-3 max-w-md">{u.bio}</p>}
              </div>
            </div>

            <div className="flex flex-wrap gap-3">
              {isOwnProfile ? (
                <button className="px-6 py-2 bg-white text-primary-900 rounded-lg font-semibold hover:bg-primary-50 transition-colors">
                  Edit Profile
                </button>
              ) : (
                <button className="px-6 py-2 border-2 border-white text-white rounded-lg font-semibold hover:bg-white/10 transition-colors">
                  Follow
                </button>
              )}
              <button className="px-6 py-2 border-2 border-white/50 text-white rounded-lg font-semibold hover:bg-white/10 transition-colors">
                Message
              </button>
            </div>
          </div>
        </div>
      </header>

      {/* Stats Bar */}
      <div className="-mt-6 px-4 sm:px-6 lg:px-8 pb-8">
        <div className="max-w-7xl mx-auto">
          <div className="bg-white rounded-2xl border border-gray-200 p-6 shadow-sm">
            <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-8 gap-6 text-center">
              <StatCard label="Solved" value={s?.problemsSolved || 0} icon="🏆" />
              <StatCard label="Submissions" value={s?.totalSubmissions || 0} icon="📝" />
              <StatCard label="Acceptance" value={`${s?.acceptanceRate || 0}%`} icon="📊" />
              <StatCard label="Contests" value={s?.contestsParticipated || 0} icon="⚔️" />
              <StatCard label="Tracks" value={s?.tracksCompleted || 0} icon="📚" />
              <StatCard label="Streak" value={`${s?.currentStreak || 0}d`} icon="🔥" />
              <StatCard label="Max Streak" value={`${s?.maxStreak || 0}d`} icon="⚡" />
              <StatCard label="Rating" value={s?.rating || 0} icon="⭐" />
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
                            <span className="text-xs font-mono text-gray-600">{sub.language?.toUpperCase()}</span>
                          </div>
                          <div>
                            <Link to={`/problems/${sub.problemSlug}`} className="font-medium text-gray-900 hover:text-primary-600">
                              {sub.problemTitle}
                            </Link>
                            <p className="text-sm text-gray-500">{formatDistanceToNow(new Date(sub.submittedAt), { addSuffix: true })}</p>
                          </div>
                        </div>
                        <span className={`px-3 py-1 rounded-full text-xs font-medium ${
                          sub.status === 'ACCEPTED' ? 'bg-green-100 text-green-700' :
                          sub.status === 'WRONG_ANSWER' ? 'bg-red-100 text-red-700' :
                          sub.status === 'TIME_LIMIT_EXCEEDED' ? 'bg-orange-100 text-orange-700' :
                          sub.status === 'COMPILATION_ERROR' ? 'bg-red-100 text-red-700' :
                          'bg-blue-100 text-blue-700'
                        }`}>
                          {sub.status}
                        </span>
                      </div>
                    ))
                  )}
                </div>
              </div>
            </div>

            {/* Sidebar */}
            <div className="space-y-6">
              {/* Skills/Tags */}
              <div className="bg-white rounded-xl border border-gray-200 p-6">
                <h3 className="text-lg font-semibold text-gray-900 mb-4">Top Tags</h3>
                <div className="flex flex-wrap gap-2">
                  {u.topTags?.slice(0, 10).map((tag: any) => (
                    <span key={tag.name} className="px-3 py-1 bg-primary-50 text-primary-700 rounded-full text-sm">
                      {tag.name} <span className="text-primary-500">({tag.count})</span>
                    </span>
                  ))}
                </div>
              </div>

              {/* Badges */}
              <div className="bg-white rounded-xl border border-gray-200 p-6">
                <h3 className="text-lg font-semibold text-gray-900 mb-4">Badges</h3>
                <div className="flex flex-wrap gap-3">
                  {u.badges?.map((badge: any) => (
                    <div key={badge.id} className="flex items-center gap-2 px-3 py-2 bg-gray-50 rounded-lg">
                      <span className="text-2xl">{badge.icon}</span>
                      <div>
                        <p className="font-medium text-gray-900 text-sm">{badge.name}</p>
                        <p className="text-xs text-gray-500">{badge.description}</p>
                      </div>
                    </div>
                  ))}
                  {(!u.badges || u.badges.length === 0) && (
                    <p className="text-gray-500 text-sm">No badges yet. Keep solving to earn them!</p>
                  )}
                </div>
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
                      <td className="px-6 py-4 text-sm font-mono text-gray-600">{sub.language}</td>
                      <td className="px-6 py-4">
                        <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                          sub.status === 'ACCEPTED' ? 'bg-green-100 text-green-700' :
                          sub.status === 'WRONG_ANSWER' ? 'bg-red-100 text-red-700' :
                          sub.status === 'TIME_LIMIT_EXCEEDED' ? 'bg-orange-100 text-orange-700' :
                          sub.status === 'COMPILATION_ERROR' ? 'bg-red-100 text-red-700' :
                          'bg-blue-100 text-blue-700'
                        }`}>
                          {sub.status}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-900">{sub.score}%</td>
                      <td className="px-6 py-4 text-sm text-gray-500">{sub.timeMs} ms</td>
                      <td className="px-6 py-4 text-sm text-gray-500">{(sub.memoryKb / 1024).toFixed(1)} MB</td>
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
                        ⚔️
                      </div>
                      <div>
                        <h3 className="font-semibold text-gray-900">{contest.title}</h3>
                        <p className="text-sm text-gray-500">Rank: #{contest.rank} • Score: {contest.score}</p>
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
                        📚
                      </div>
                      <div>
                        <h3 className="font-semibold text-gray-900">{track.title}</h3>
                        <div className="flex items-center gap-4 text-sm text-gray-500 mt-1">
                          <span>Progress: {track.progressPercent}%</span>
                          <span>{track.completedProblems}/{track.totalProblems} solved</span>
                          <span className={`px-2 py-0.5 rounded-full text-xs ${
                            track.status === 'COMPLETED' ? 'bg-green-100 text-green-700' :
                            'bg-blue-100 text-blue-700'
                          }`}>
                            {track.status}
                          </span>
                        </div>
                      </div>
                    </div>
                    <div className="w-24 h-3 bg-gray-200 rounded-full overflow-hidden">
                      <div
                        className="h-full bg-primary-600 rounded-full transition-all duration-300"
                        style={{ width: `${track.progressPercent}%` }}
                      ></div>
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

const StatCard: React.FC<{ label: string; value: number | string; icon: string }> = ({
  label,
  value,
  icon,
}) => (
  <div className="p-4">
    <div className="text-3xl mb-2">{icon}</div>
    <p className="text-2xl font-bold text-gray-900">{value}</p>
    <p className="text-sm text-gray-500">{label}</p>
  </div>
);

export default Profile;
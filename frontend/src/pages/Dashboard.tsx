import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { useAuthStore, getDisplayName } from '../store/authStore';
import { apiHelpers } from '../services/api';
import { formatDistanceToNow } from 'date-fns';
import { Code, Trophy, BookOpen, PenLine, Shield, KeyRound } from 'lucide-react';

const Dashboard: React.FC = () => {
  const { user, isAuthenticated } = useAuthStore();
  const navigate = useNavigate();
  const isAuthor = user?.roles?.some((r: string) => ['AUTHOR'].includes(r));
  const isAdmin = user?.roles?.some((r: string) => ['ADMIN', 'SUPERADMIN'].includes(r));
  const isSuperadmin = user?.roles?.some((r: string) => ['SUPERADMIN'].includes(r));

  const { data: stats } = useQuery({
    queryKey: ['dashboard-stats', user?.userId],
    queryFn: () => apiHelpers.profile.stats.overall(user!.userId),
    enabled: isAuthenticated,
  });

  const { data: recentSubmissions } = useQuery({
    queryKey: ['recent-submissions', user?.userId],
    queryFn: () => apiHelpers.submissions.list({ page: 0, size: 5 }),
    enabled: isAuthenticated,
  });

  const { data: upcomingContests } = useQuery({
    queryKey: ['upcoming-contests'],
    queryFn: () => apiHelpers.contests.list({ status: 'SCHEDULED', size: 5 }),
  });

  const { data: activeTracks } = useQuery({
    queryKey: ['active-tracks', user?.userId],
    queryFn: () => apiHelpers.tracks.myEnrollments({ status: 'ACTIVE', page: 0, size: 3 }),
    enabled: isAuthenticated,
  });

  const { data: notifications } = useQuery({
    queryKey: ['notifications', user?.userId],
    queryFn: () => apiHelpers.profile.notifications.list({ page: 0, size: 5 }),
    enabled: isAuthenticated,
  });

  if (!isAuthenticated) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center p-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-4">Welcome to Sodak Platform</h1>
          <p className="text-gray-600 mb-8">Please log in to view your dashboard</p>
          <button
            onClick={() => navigate('/login')}
            className="px-6 py-3 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
          >
            Log In
          </button>
        </div>
      </div>
    );
  }

  const s = stats?.data;
  const statCards = [
    { label: 'Problems Solved', value: s?.solvedProblems || 0, icon: '🏆', color: 'bg-yellow-500' },
    { label: 'Contests', value: s?.contestsRegistered || 0, icon: '⚔️', color: 'bg-blue-500' },
    { label: 'Tracks Completed', value: s?.tracksCompleted || 0, icon: '📚', color: 'bg-green-500' },
    { label: 'Acceptance Rate', value: `${s?.acceptanceRate?.toFixed(1) || 0}%`, icon: '📊', color: 'bg-purple-500' },
    { label: 'Current Streak', value: `${s?.currentStreak || 0} days`, icon: '🔥', color: 'bg-orange-500' },
    { label: 'Submissions', value: s?.totalSubmissions || 0, icon: '📝', color: 'bg-red-500' },
  ];

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">
            <div className="flex items-center gap-4">
              <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
            </div>
            <div className="flex items-center gap-4">
              <span className="text-sm text-gray-600">Welcome, {getDisplayName(user)}</span>
              <div className="w-8 h-8 rounded-full bg-primary-100 flex items-center justify-center text-primary-700 font-medium">
                {getDisplayName(user).charAt(0).toUpperCase()}
              </div>
            </div>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Quick Actions — role-aware */}
        <div className="mb-8">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Quick Actions</h2>
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 xl:grid-cols-6 gap-3">
            <QuickAction to="/problems" icon={Code} label="Problems" color="bg-indigo-500" />
            <QuickAction to="/contests" icon={Trophy} label="Contests" color="bg-blue-500" />
            <QuickAction to="/tracks" icon={BookOpen} label="Tracks" color="bg-green-500" />
            {(isAuthor || isAdmin || isSuperadmin) && (
              <>
                <QuickAction to="/author" icon={PenLine} label="Author Panel" color="bg-amber-500" />
              </>
            )}
            {isAdmin && (
              <QuickAction to="/admin" icon={Shield} label="Admin Panel" color="bg-purple-500" />
            )}
            {isSuperadmin && (
              <QuickAction to="/superadmin" icon={KeyRound} label="Super Admin" color="bg-red-500" />
            )}
          </div>
        </div>

        {/* Stats Grid */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6 gap-4 mb-8">
          {statCards.map((stat) => (
            <Link
              key={stat.label}
              to={stat.label === 'Problems Solved' ? '/problems' :
                 stat.label === 'Contests' ? '/contests' :
                 stat.label === 'Tracks Completed' ? '/tracks' : '/submissions'}
              className="bg-white rounded-xl border border-gray-200 p-6 hover:shadow-md transition-shadow"
            >
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-500">{stat.label}</p>
                  <p className="text-3xl font-bold text-gray-900 mt-1">{stat.value}</p>
                </div>
                <div className={`w-12 h-12 rounded-xl ${stat.color} flex items-center justify-center text-2xl`}>
                  {stat.icon}
                </div>
              </div>
            </Link>
          ))}
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Left Column - Recent Activity */}
          <div className="lg:col-span-2 space-y-6">
            {/* Recent Submissions */}
            <div className="bg-white rounded-xl border border-gray-200">
              <div className="p-6 border-b border-gray-200 flex items-center justify-between">
                <h2 className="text-lg font-semibold text-gray-900">Recent Submissions</h2>
                <Link to="/submissions" className="text-sm text-primary-600 hover:text-primary-700 font-medium">
                  View All
                </Link>
              </div>
              <div className="divide-y divide-gray-200">
                {recentSubmissions?.data?.content?.length === 0 ? (
                  <div className="p-6 text-center text-gray-500">
                    <p>No submissions yet. <Link to="/problems" className="text-primary-600 hover:underline">Start solving!</Link></p>
                  </div>
                ) : (
                  recentSubmissions?.data?.content?.map((sub: any) => (
                    <Link key={sub.submissionId} to={`/submissions/${sub.submissionId}`} className="block p-4 hover:bg-gray-50 transition-colors">
                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-4">
                          <div className="w-10 h-10 rounded-lg bg-gray-100 flex items-center justify-center">
                            <span className="text-sm font-mono text-gray-600">{sub.language?.toUpperCase()}</span>
                          </div>
                          <div>
                            <p className="font-medium text-gray-900">{sub.problemTitle}</p>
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
                    </Link>
                  ))
                )}
              </div>
            </div>

            {/* Upcoming Contests */}
            <div className="bg-white rounded-xl border border-gray-200">
              <div className="p-6 border-b border-gray-200 flex items-center justify-between">
                <h2 className="text-lg font-semibold text-gray-900">Upcoming Contests</h2>
                <Link to="/contests" className="text-sm text-primary-600 hover:text-primary-700 font-medium">
                  View All
                </Link>
              </div>
              <div className="divide-y divide-gray-200">
                {upcomingContests?.data?.content?.length === 0 ? (
                  <div className="p-6 text-center text-gray-500">No upcoming contests</div>
                ) : (
                  upcomingContests?.data?.content?.map((contest: any) => (
                    <Link key={contest.contestId} to={`/contests/${contest.contestId}`} className="block p-4 hover:bg-gray-50 transition-colors">
                      <div className="flex items-center gap-4">
                        <div className="w-12 h-12 rounded-lg bg-primary-100 flex items-center justify-center text-primary-600 font-bold text-xl">
                          ⚔️
                        </div>
                        <div className="flex-1">
                          <p className="font-medium text-gray-900">{contest.contestName}</p>
                          <p className="text-sm text-gray-500">
                            Starts {formatDistanceToNow(new Date(contest.startTime), { addSuffix: true })}
                          </p>
                        </div>
                        <span className="px-2 py-1 bg-blue-100 text-blue-700 text-xs font-medium rounded">
                          {contest.status}
                        </span>
                      </div>
                    </Link>
                  ))
                )}
              </div>
            </div>
          </div>

          {/* Right Column - Tracks & Notifications */}
          <div className="space-y-6">
            {/* Active Tracks */}
            <div className="bg-white rounded-xl border border-gray-200">
              <div className="p-6 border-b border-gray-200 flex items-center justify-between">
                <h2 className="text-lg font-semibold text-gray-900">Your Tracks</h2>
                <Link to="/tracks" className="text-sm text-primary-600 hover:text-primary-700 font-medium">
                  View All
                </Link>
              </div>
              <div className="divide-y divide-gray-200">
                {activeTracks?.data?.content?.length === 0 ? (
                  <div className="p-6 text-center text-gray-500">
                    <p>No active tracks. <Link to="/tracks" className="text-primary-600 hover:underline">Browse tracks</Link></p>
                  </div>
                ) : (
                  activeTracks?.data?.content?.map((enrollment: any) => (
                    <Link key={enrollment.enrollmentId} to={`/tracks/${enrollment.trackId}`} className="block p-4 hover:bg-gray-50 transition-colors">
                      <div className="flex items-center justify-between">
                        <div className="flex-1">
                          <p className="font-medium text-gray-900">{enrollment.trackName}</p>
                          <p className="text-sm text-gray-500 mt-1">
                            {enrollment.totalProblems} problems
                            <span className={`ml-2 px-2 py-0.5 rounded-full text-xs font-medium ${
                              enrollment.status === 'COMPLETED' ? 'bg-green-100 text-green-700' :
                              'bg-blue-100 text-blue-700'
                            }`}>
                              {enrollment.status}
                            </span>
                          </p>
                        </div>
                      </div>
                    </Link>
                  ))
                )}
              </div>
            </div>

            {/* Notifications */}
            <div className="bg-white rounded-xl border border-gray-200">
              <div className="p-6 border-b border-gray-200 flex items-center justify-between">
                <h2 className="text-lg font-semibold text-gray-900">Notifications</h2>
                <Link to="/notifications" className="text-sm text-primary-600 hover:text-primary-700 font-medium">
                  View All
                </Link>
              </div>
              <div className="divide-y divide-gray-200">
                {notifications?.data?.content?.length === 0 ? (
                  <div className="p-6 text-center text-gray-500">No notifications</div>
                ) : (
                  notifications?.data?.content?.map((notif: any) => (
                    <div key={notif.notificationId} className="p-4 hover:bg-gray-50 transition-colors">
                      <div className="flex items-start gap-3">
                        <div className={`w-8 h-8 rounded-full flex items-center justify-center ${
                          notif.type === 'CONTEST' ? 'bg-blue-100 text-blue-600' :
                          notif.type === 'TRACK' ? 'bg-green-100 text-green-600' :
                          notif.type === 'SYSTEM' ? 'bg-purple-100 text-purple-600' :
                          'bg-gray-100 text-gray-600'
                        }`}>
                          <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 17h5l-1.405-1.405A2.032 2.032 0 0018 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
                          </svg>
                        </div>
                        <div className="flex-1 min-w-0">
                          <p className="text-sm font-medium text-gray-900 truncate">{notif.title}</p>
                          <p className="text-sm text-gray-500 truncate">{notif.message}</p>
                          <p className="text-xs text-gray-400 mt-1">{formatDistanceToNow(new Date(notif.createdAt), { addSuffix: true })}</p>
                        </div>
                        {!notif.isRead && <span className="w-2 h-2 bg-primary-600 rounded-full mt-2 flex-shrink-0"></span>}
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
};

const QuickAction: React.FC<{
  to: string;
  icon: React.ComponentType<{ className?: string }>;
  label: string;
  color: string;
}> = ({ to, icon: Icon, label, color }) => (
  <Link
    to={to}
    className="flex items-center gap-3 p-4 bg-white rounded-xl border border-gray-200 hover:shadow-md hover:border-primary-300 transition-all"
  >
    <div className={`w-10 h-10 rounded-lg ${color} flex items-center justify-center`}>
      <Icon className="w-5 h-5 text-white" />
    </div>
    <span className="font-medium text-gray-900 text-sm">{label}</span>
  </Link>
);

export default Dashboard;
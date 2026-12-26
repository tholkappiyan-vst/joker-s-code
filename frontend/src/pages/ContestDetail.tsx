import React, { useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';
import { useAuthStore } from '../store/authStore';
import { toast } from 'react-hot-toast';
import { formatDistanceToNow } from 'date-fns';

const ContestDetail: React.FC = () => {
  const { contestId } = useParams<{ contestId: string }>();
  const navigate = useNavigate();
  const { isAuthenticated, user } = useAuthStore();
  const queryClient = useQueryClient();

  const [activeTab, setActiveTab] = useState<'overview' | 'problems' | 'leaderboard' | 'register'>('overview');

  const contestIdNum = contestId ? parseInt(contestId) : 0;

  const { data: contest, isLoading, error } = useQuery({
    queryKey: ['contest', contestId],
    queryFn: () => apiHelpers.contests.get(contestIdNum),
    enabled: !!contestId,
  });

  const { data: registration } = useQuery({
    queryKey: ['contest-registration', contestId, user?.userId],
    queryFn: () => apiHelpers.contests.myStatus(contestIdNum),
    enabled: isAuthenticated && !!contestId,
  });

  const registerMutation = useMutation({
    mutationFn: () => apiHelpers.contests.register(contestIdNum),
    onSuccess: () => {
      toast.success('Registered successfully!');
      queryClient.invalidateQueries({ queryKey: ['contest-registration', contestId] });
      queryClient.invalidateQueries({ queryKey: ['contest', contestId] });
    },
    onError: (err: any) => {
      toast.error(err.response?.data?.message || 'Registration failed');
    },
  });

  const unregisterMutation = useMutation({
    mutationFn: () => apiHelpers.contests.unregister(contestIdNum),
    onSuccess: () => {
      toast.success('Unregistered successfully!');
      queryClient.invalidateQueries({ queryKey: ['contest-registration', contestId] });
      queryClient.invalidateQueries({ queryKey: ['contest', contestId] });
    },
    onError: (err: any) => {
      toast.error(err.response?.data?.message || 'Unregistration failed');
    },
  });

  const { data: leaderboard } = useQuery({
    queryKey: ['contest-leaderboard', contestId],
    queryFn: () => apiHelpers.contests.leaderboard(contestIdNum),
    enabled: !!contestId,
  });

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-4 border-primary-600 border-t-transparent"></div>
      </div>
    );
  }

  if (error || !contest) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center p-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-4">Contest Not Found</h1>
          <Link to="/contests" className="text-primary-600 hover:underline">Back to Contests</Link>
        </div>
      </div>
    );
  }

  const c = contest.data;
  const isRegistered = registration?.data?.status === 'REGISTERED';
  const isRunning = c.status === 'RUNNING';
  const isUpcoming = c.status === 'SCHEDULED';
  const isEnded = c.status === 'COMPLETED';

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-200 sticky top-0 z-40">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">
            <div className="flex items-center gap-4">
              <button
                onClick={() => navigate(-1)}
                className="p-2 rounded-lg hover:bg-gray-100 transition-colors"
              >
                <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
                </svg>
              </button>
              <div>
                <div className="flex items-center gap-2">
                  <p className="text-sm text-gray-500">Contest</p>
                  <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                    c.status === 'SCHEDULED' ? 'bg-blue-100 text-blue-700' :
                    c.status === 'RUNNING' ? 'bg-green-100 text-green-700' :
                    'bg-gray-100 text-gray-700'
                  }`}>
                    {c.status}
                  </span>
                </div>
                <h1 className="text-xl font-bold text-gray-900">{c.title}</h1>
              </div>
            </div>

            <div className="flex items-center gap-3">
              {isAuthenticated && isUpcoming && !isRegistered && (
                <button
                  onClick={() => registerMutation.mutate()}
                  disabled={registerMutation.isPending}
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 disabled:opacity-50 transition-colors"
                >
                  {registerMutation.isPending ? 'Registering...' : 'Register'}
                </button>
              )}
              {isAuthenticated && isUpcoming && isRegistered && (
                <button
                  onClick={() => unregisterMutation.mutate()}
                  disabled={unregisterMutation.isPending}
                  className="px-4 py-2 border border-gray-300 text-gray-700 rounded-lg font-medium hover:bg-gray-50 disabled:opacity-50 transition-colors"
                >
                  {unregisterMutation.isPending ? 'Unregistering...' : 'Unregister'}
                </button>
              )}
              {isAuthenticated && isRunning && isRegistered && (
                <button
                  onClick={() => setActiveTab('problems')}
                  className="px-4 py-2 bg-green-600 text-white rounded-lg font-medium hover:bg-green-700 transition-colors"
                >
                  Start Contest
                </button>
              )}
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Contest Info Bar */}
        <div className="bg-white rounded-xl border border-gray-200 p-6 mb-6">
          <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
            <div>
              <p className="text-sm text-gray-500">Duration</p>
              <p className="text-2xl font-bold text-gray-900">{c.durationMinutes} min</p>
            </div>
            <div>
              <p className="text-sm text-gray-500">Problems</p>
              <p className="text-2xl font-bold text-gray-900">{c.problemCount}</p>
            </div>
            <div>
              <p className="text-sm text-gray-500">Registrations</p>
              <p className="text-2xl font-bold text-gray-900">{c.registrationCount}</p>
            </div>
            <div>
              <p className="text-sm text-gray-500">
                {isUpcoming ? 'Starts' : isRunning ? 'Ends' : 'Ended'}
              </p>
              <p className="text-2xl font-bold text-gray-900">
                {formatDistanceToNow(new Date(isUpcoming || isRunning ? c.startTime : c.endTime), { addSuffix: true })}
              </p>
            </div>
          </div>
        </div>

        {/* Tabs */}
        <div className="border-b border-gray-200 mb-6">
          <nav className="flex gap-8" aria-label="Tabs">
            <button
              onClick={() => setActiveTab('overview')}
              className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
                activeTab === 'overview'
                  ? 'border-primary-600 text-primary-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700'
              }`}
            >
              Overview
            </button>
            {isRegistered && (
              <button
                onClick={() => setActiveTab('problems')}
                className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
                  activeTab === 'problems'
                    ? 'border-primary-600 text-primary-600'
                    : 'border-transparent text-gray-500 hover:text-gray-700'
                }`}
              >
                Problems
              </button>
            )}
            <button
              onClick={() => setActiveTab('leaderboard')}
              className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
                activeTab === 'leaderboard'
                  ? 'border-primary-600 text-primary-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700'
              }`}
            >
              Leaderboard
            </button>
          </nav>
        </div>

        {/* Tab Content */}
        {activeTab === 'overview' && (
          <div className="prose prose-lg max-w-none">
            <div dangerouslySetInnerHTML={{ __html: c.description }} />

            <div className="mt-8 pt-6 border-t border-gray-200 grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <h3 className="font-semibold text-gray-900 mb-2">Schedule</h3>
                <dl className="space-y-2 text-sm text-gray-600">
                  <div className="flex justify-between">
                    <dt>Registration Opens</dt>
                    <dd className="font-medium">{new Date(c.registrationStart).toLocaleString()}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt>Registration Closes</dt>
                    <dd className="font-medium">{new Date(c.registrationEnd).toLocaleString()}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt>Contest Starts</dt>
                    <dd className="font-medium">{new Date(c.startTime).toLocaleString()}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt>Contest Ends</dt>
                    <dd className="font-medium">{new Date(c.endTime).toLocaleString()}</dd>
                  </div>
                </dl>
              </div>
              <div>
                <h3 className="font-semibold text-gray-900 mb-2">Rules</h3>
                <ul className="list-disc list-inside space-y-1 text-sm text-gray-600">
                  <li>ICPC-style scoring with penalty time</li>
                  <li>Problems have different point values</li>
                  <li>Ranking by total points, then penalty time</li>
                  <li>Submissions allowed in: {c.allowedLanguages?.join(', ') || 'All languages'}</li>
                </ul>
              </div>
            </div>
          </div>
        )}

        {activeTab === 'problems' && (
          <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">#</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Problem</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Points</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Difficulty</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {c.problems?.map((cp: any, idx: number) => (
                    <tr key={cp.problemId} className="hover:bg-gray-50">
                      <td className="px-6 py-4 text-sm text-gray-900">{idx + 1}</td>
                      <td className="px-6 py-4">
                        <Link to={`/problems/${cp.slug}`} className="font-medium text-gray-900 hover:text-primary-600">
                          {cp.title}
                        </Link>
                        <p className="text-xs text-gray-500 font-mono">{cp.slug}</p>
                      </td>
                      <td className="px-6 py-4 text-sm font-medium text-gray-900">{cp.points} pts</td>
                      <td className="px-6 py-4">
                        <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                          cp.difficulty === 'EASY' ? 'bg-green-100 text-green-700' :
                          cp.difficulty === 'MEDIUM' ? 'bg-yellow-100 text-yellow-700' :
                          'bg-red-100 text-red-700'
                        }`}>
                          {cp.difficulty}
                        </span>
                      </td>
                      <td className="px-6 py-4">
                        {isRunning && isRegistered ? (
                          <Link
                            to={`/editor/${cp.problemId}?contest=${contestId}`}
                            className="px-3 py-1 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700 transition-colors"
                          >
                            Solve
                          </Link>
                        ) : (
                          <span className="text-sm text-gray-500">
                            {isUpcoming ? 'Contest not started' : isEnded ? 'Contest ended' : 'Not registered'}
                          </span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {activeTab === 'leaderboard' && (
          <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Rank</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">User</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Score</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Penalty</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Solved</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Last Submit</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {leaderboard?.data?.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="px-6 py-12 text-center text-gray-500">No submissions yet</td>
                    </tr>
                  ) : (
                    leaderboard?.data?.map((entry: any, idx: number) => (
                      <tr key={entry.userId} className={`hover:bg-gray-50 ${entry.userId === user?.userId ? 'bg-primary-50' : ''}`}>
                        <td className="px-6 py-4">
                          <span className={`font-bold text-lg ${
                            idx === 0 ? 'text-yellow-600' : idx === 1 ? 'text-gray-600' : idx === 2 ? 'text-orange-600' : 'text-gray-900'
                          }`}>
                            #{idx + 1}
                          </span>
                        </td>
                        <td className="px-6 py-4">
                          <div className="flex items-center gap-3">
                            <div className="w-8 h-8 rounded-full bg-primary-100 flex items-center justify-center text-primary-700 font-medium">
                              {entry.username?.charAt(0).toUpperCase()}
                            </div>
                            <div>
                              <Link to={`/profile/${entry.username}`} className="font-medium text-gray-900 hover:text-primary-600">
                                {entry.username}
                              </Link>
                              {entry.userId === user?.userId && (
                                <span className="ml-2 px-1.5 py-0.5 text-xs bg-primary-100 text-primary-700 rounded">You</span>
                              )}
                            </div>
                          </div>
                        </td>
                        <td className="px-6 py-4 text-lg font-bold text-gray-900">{entry.totalScore}</td>
                        <td className="px-6 py-4 text-sm text-gray-500">{entry.penaltyMinutes} min</td>
                        <td className="px-6 py-4 text-sm text-gray-900">{entry.solvedCount}/{c.problemCount}</td>
                        <td className="px-6 py-4 text-sm text-gray-500">
                          {entry.lastSubmissionTime ? formatDistanceToNow(new Date(entry.lastSubmissionTime), { addSuffix: true }) : '-'}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default ContestDetail;
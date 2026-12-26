import React, { useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';
import { useAuthStore } from '../store/authStore';
import { toast } from 'react-hot-toast';

const TrackDetail: React.FC = () => {
  const { trackId } = useParams<{ trackId: string }>();
  const navigate = useNavigate();
  const { isAuthenticated, user } = useAuthStore();
  const queryClient = useQueryClient();

  const [activeTab, setActiveTab] = useState<'overview' | 'problems' | 'progress'>('overview');

  const trackIdNum = trackId ? parseInt(trackId) : 0;

  const { data: track, isLoading, error } = useQuery({
    queryKey: ['track', trackId],
    queryFn: () => apiHelpers.tracks.get(trackIdNum),
    enabled: !!trackId,
  });

  const { data: enrollment } = useQuery({
    queryKey: ['track-enrollment', trackId, user?.userId],
    queryFn: () => apiHelpers.tracks.myStatus(trackIdNum),
    enabled: isAuthenticated && !!trackId,
  });

  const { data: problems } = useQuery({
    queryKey: ['track-problems', trackId, user?.userId],
    queryFn: () => apiHelpers.tracks.problem(trackIdNum, ''),
    enabled: !!trackId,
  });

  const enrollMutation = useMutation({
    mutationFn: () => apiHelpers.tracks.enroll(trackIdNum),
    onSuccess: () => {
      toast.success('Enrolled successfully!');
      queryClient.invalidateQueries({ queryKey: ['track-enrollment', trackId] });
      queryClient.invalidateQueries({ queryKey: ['track', trackId] });
      setActiveTab('problems');
    },
    onError: (err: any) => {
      toast.error(err.response?.data?.message || 'Enrollment failed');
    },
  });

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-4 border-primary-600 border-t-transparent"></div>
      </div>
    );
  }

  if (error || !track) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center p-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-4">Track Not Found</h1>
          <Link to="/tracks" className="text-primary-600 hover:underline">Back to Tracks</Link>
        </div>
      </div>
    );
  }

  const t = track.data;
  const isEnrolled = enrollment?.data?.status === 'ACTIVE' || enrollment?.data?.status === 'COMPLETED';
  const isCompleted = enrollment?.data?.status === 'COMPLETED';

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
                  <p className="text-sm text-gray-500">Track</p>
                  <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                    t.difficulty === 'BEGINNER' ? 'bg-green-100 text-green-700' :
                    t.difficulty === 'INTERMEDIATE' ? 'bg-yellow-100 text-yellow-700' :
                    'bg-red-100 text-red-700'
                  }`}>
                    {t.difficulty}
                  </span>
                  {t.isPublic && (
                    <span className="px-2 py-1 rounded-full text-xs font-medium bg-blue-100 text-blue-700">
                      Public
                    </span>
                  )}
                </div>
                <h1 className="text-xl font-bold text-gray-900">{t.title}</h1>
              </div>
            </div>

            <div className="flex items-center gap-3">
              {isAuthenticated && !isEnrolled && t.isPublic && (
                <button
                  onClick={() => enrollMutation.mutate()}
                  disabled={enrollMutation.isPending}
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 disabled:opacity-50 transition-colors"
                >
                  {enrollMutation.isPending ? 'Enrolling...' : 'Enroll'}
                </button>
              )}
              {isAuthenticated && isEnrolled && !isCompleted && (
                <button
                  onClick={() => setActiveTab('problems')}
                  className="px-4 py-2 bg-green-600 text-white rounded-lg font-medium hover:bg-green-700 transition-colors"
                >
                  Continue Learning
                </button>
              )}
              {isAuthenticated && isCompleted && (
                <span className="px-4 py-2 bg-green-100 text-green-700 rounded-lg font-medium">
                  Completed ✓
                </span>
              )}
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Track Info Bar */}
        <div className="bg-white rounded-xl border border-gray-200 p-6 mb-6">
          <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
            <div>
              <p className="text-sm text-gray-500">Problems</p>
              <p className="text-2xl font-bold text-gray-900">{t.problemCount}</p>
            </div>
            <div>
              <p className="text-sm text-gray-500">Estimated Time</p>
              <p className="text-2xl font-bold text-gray-900">{t.estimatedHours}h</p>
            </div>
            <div>
              <p className="text-sm text-gray-500">Enrolled</p>
              <p className="text-2xl font-bold text-gray-900">{t.enrollmentCount}</p>
            </div>
            <div>
              <p className="text-sm text-gray-500">Your Progress</p>
              <p className="text-2xl font-bold text-gray-900">
                {enrollment?.data?.progressPercent || 0}%
              </p>
            </div>
          </div>

          {isEnrolled && enrollment?.data && (
            <div className="mt-6">
              <div className="flex items-center justify-between text-sm mb-2">
                <span className="text-gray-500">Overall Progress</span>
                <span className="font-medium text-gray-900">{enrollment.data.progressPercent}%</span>
              </div>
              <div className="h-3 bg-gray-200 rounded-full overflow-hidden">
                <div
                  className="h-full bg-primary-600 rounded-full transition-all duration-500"
                  style={{ width: `${enrollment.data.progressPercent}%` }}
                ></div>
              </div>
              <p className="mt-2 text-sm text-gray-500">
                {enrollment.data.completedProblems} of {enrollment.data.totalProblems} problems completed
              </p>
            </div>
          )}
        </div>

        {/* Description */}
        <div className="prose prose-lg max-w-none mb-8">
          <div dangerouslySetInnerHTML={{ __html: t.description }} />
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
            {isEnrolled && (
              <>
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
                <button
                  onClick={() => setActiveTab('progress')}
                  className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
                    activeTab === 'progress'
                      ? 'border-primary-600 text-primary-600'
                      : 'border-transparent text-gray-500 hover:text-gray-700'
                  }`}
                >
                  Progress
                </button>
              </>
            )}
          </nav>
        </div>

        {/* Tab Content */}
        {activeTab === 'overview' && (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
            <div className="bg-white rounded-xl border border-gray-200 p-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Track Information</h3>
              <dl className="space-y-4">
                <div>
                  <dt className="text-sm text-gray-500">Author</dt>
                  <dd className="font-medium text-gray-900">{t.authorName}</dd>
                </div>
                <div>
                  <dt className="text-sm text-gray-500">Difficulty</dt>
                  <dd className="font-medium text-gray-900">
                    <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                      t.difficulty === 'BEGINNER' ? 'bg-green-100 text-green-700' :
                      t.difficulty === 'INTERMEDIATE' ? 'bg-yellow-100 text-yellow-700' :
                      'bg-red-100 text-red-700'
                    }`}>
                      {t.difficulty}
                    </span>
                  </dd>
                </div>
                <div>
                  <dt className="text-sm text-gray-500">Estimated Hours</dt>
                  <dd className="font-medium text-gray-900">{t.estimatedHours} hours</dd>
                </div>
                <div>
                  <dt className="text-sm text-gray-500">Status</dt>
                  <dd className="font-medium text-gray-900">
                    <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                      t.status === 'PUBLISHED' ? 'bg-green-100 text-green-700' :
                      t.status === 'DRAFT' ? 'bg-yellow-100 text-yellow-700' :
                      'bg-gray-100 text-gray-700'
                    }`}>
                      {t.status}
                    </span>
                  </dd>
                </div>
                <div>
                  <dt className="text-sm text-gray-500">Visibility</dt>
                  <dd className="font-medium text-gray-900">{t.isPublic ? 'Public' : 'Private'}</dd>
                </div>
                <div>
                  <dt className="text-sm text-gray-500">Created</dt>
                  <dd className="font-medium text-gray-900">{new Date(t.createdAt).toLocaleDateString()}</dd>
                </div>
              </dl>
            </div>

            <div className="bg-white rounded-xl border border-gray-200 p-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">What You'll Learn</h3>
              <ul className="space-y-3">
                {t.problems?.slice(0, 5).map((tp: any) => (
                  <li key={tp.problemId} className="flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
                    <span className="w-8 h-8 rounded-full bg-primary-100 text-primary-700 flex items-center justify-center font-bold">
                      {tp.problemOrder}
                    </span>
                    <div>
                      <p className="font-medium text-gray-900">{tp.title}</p>
                      <p className="text-sm text-gray-500">
                        {tp.difficulty} • ~{tp.estimatedMinutes} min
                        {tp.languageSlugs && tp.languageSlugs.length > 0 && (
                          <>
                            {' • '}
                            {tp.languageSlugs.join(', ')}
                          </>
                        )}
                      </p>
                    </div>
                    {tp.progress && (
                      <span className={`ml-auto px-2 py-1 rounded-full text-xs font-medium ${
                        tp.progress.status === 'COMPLETED' ? 'bg-green-100 text-green-700' :
                        tp.progress.status === 'ATTEMPTED' ? 'bg-yellow-100 text-yellow-700' :
                        'bg-gray-100 text-gray-700'
                      }`}>
                        {tp.progress.status}
                      </span>
                    )}
                  </li>
                ))}
                {t.problemCount > 5 && (
                  <li className="text-center text-primary-600 hover:underline cursor-default">
                    +{t.problemCount - 5} more problems...
                  </li>
                )}
              </ul>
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
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Difficulty</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Est. Time</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Languages</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {problems?.data?.map((tp: any) => (
                    <tr key={tp.problemId} className="hover:bg-gray-50">
                      <td className="px-6 py-4 text-sm text-gray-900">{tp.problemOrder}</td>
                      <td className="px-6 py-4">
                        <Link to={`/problems/${tp.slug}`} className="font-medium text-gray-900 hover:text-primary-600">
                          {tp.title}
                        </Link>
                        <p className="text-xs text-gray-500 font-mono">{tp.slug}</p>
                      </td>
                      <td className="px-6 py-4">
                        <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                          tp.difficulty === 'EASY' ? 'bg-green-100 text-green-700' :
                          tp.difficulty === 'MEDIUM' ? 'bg-yellow-100 text-yellow-700' :
                          'bg-red-100 text-red-700'
                        }`}>
                          {tp.difficulty}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-500">{tp.estimatedMinutes} min</td>
                      <td className="px-6 py-4">
                        <div className="flex flex-wrap gap-1">
                          {tp.languageSlugs?.map((lang: string) => (
                            <span key={lang} className="px-2 py-0.5 bg-gray-100 text-gray-600 rounded text-xs font-mono">
                              {lang}
                            </span>
                          ))}
                        </div>
                      </td>
                      <td className="px-6 py-4">
                        {tp.progress ? (
                          <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                            tp.progress.status === 'COMPLETED' ? 'bg-green-100 text-green-700' :
                            tp.progress.status === 'ATTEMPTED' ? 'bg-yellow-100 text-yellow-700' :
                            'bg-gray-100 text-gray-700'
                          }`}>
                            {tp.progress.status}
                          </span>
                        ) : (
                          <span className="text-sm text-gray-400">Not Started</span>
                        )}
                      </td>
                      <td className="px-6 py-4">
                        <Link
                          to={`/editor/${tp.problemId}?track=${trackId}`}
                          className="px-3 py-1 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700 transition-colors"
                        >
                          {tp.progress?.status === 'COMPLETED' ? 'Review' : 'Solve'}
                        </Link>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {activeTab === 'progress' && enrollment?.data && (
          <div className="space-y-6">
            <div className="bg-white rounded-xl border border-gray-200 p-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Detailed Progress</h3>
              <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                <div className="text-center p-4 bg-gray-50 rounded-lg">
                  <p className="text-4xl font-bold text-primary-600">{enrollment.data.progressPercent}%</p>
                  <p className="text-sm text-gray-500">Completion</p>
                </div>
                <div className="text-center p-4 bg-gray-50 rounded-lg">
                  <p className="text-4xl font-bold text-green-600">{enrollment.data.completedProblems}</p>
                  <p className="text-sm text-gray-500">Problems Solved</p>
                </div>
                <div className="text-center p-4 bg-gray-50 rounded-lg">
                  <p className="text-4xl font-bold text-gray-900">{enrollment.data.totalProblems}</p>
                  <p className="text-sm text-gray-500">Total Problems</p>
                </div>
              </div>
            </div>

            <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">#</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Problem</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Best Score</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Attempts</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Last Attempt</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Completed</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-200">
                    {problems?.data?.map((tp: any) => (
                      <tr key={tp.problemId} className="hover:bg-gray-50">
                        <td className="px-6 py-4 text-sm text-gray-900">{tp.problemOrder}</td>
                        <td className="px-6 py-4">
                          <Link to={`/problems/${tp.slug}`} className="font-medium text-gray-900 hover:text-primary-600">
                            {tp.title}
                          </Link>
                        </td>
                        <td className="px-6 py-4">
                          {tp.progress ? (
                            <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                              tp.progress.status === 'COMPLETED' ? 'bg-green-100 text-green-700' :
                              tp.progress.status === 'ATTEMPTED' ? 'bg-yellow-100 text-yellow-700' :
                              'bg-gray-100 text-gray-700'
                            }`}>
                              {tp.progress.status}
                            </span>
                          ) : (
                            <span className="px-2 py-1 rounded-full text-xs font-medium bg-gray-100 text-gray-700">
                              NOT_STARTED
                            </span>
                          )}
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-900">
                          {tp.progress?.bestScore !== undefined ? `${tp.progress.bestScore}%` : '-'}
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-500">{tp.progress?.attemptsCount || 0}</td>
                        <td className="px-6 py-4 text-sm text-gray-500">
                          {tp.progress?.lastAttemptAt ? new Date(tp.progress.lastAttemptAt).toLocaleString() : '-'}
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-500">
                          {tp.progress?.completedAt ? new Date(tp.progress.completedAt).toLocaleString() : '-'}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default TrackDetail;
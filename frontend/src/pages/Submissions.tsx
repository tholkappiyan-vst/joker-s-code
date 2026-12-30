import React from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';

const Submissions: React.FC = () => {
  const [searchParams, setSearchParams] = useSearchParams();

  const page = parseInt(searchParams.get('page') || '0');
  const size = parseInt(searchParams.get('size') || '20');

  const { data, isLoading } = useQuery({
    queryKey: ['my-submissions', { page, size }],
    queryFn: () => apiHelpers.submissions.list({ page, size }),
  });

  const updateParams = (updates: Record<string, string | null>) => {
    const newParams = new URLSearchParams(searchParams);
    Object.entries(updates).forEach(([key, value]) => {
      if (value === null || value === '') {
        newParams.delete(key);
      } else {
        newParams.set(key, value);
      }
    });
    if (updates.page !== undefined) newParams.set('page', '0');
    setSearchParams(newParams);
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'ACCEPTED': return 'bg-green-100 text-green-700';
      case 'WRONG_ANSWER': return 'bg-red-100 text-red-700';
      case 'TIME_LIMIT_EXCEEDED': return 'bg-orange-100 text-orange-700';
      case 'MEMORY_LIMIT_EXCEEDED': return 'bg-purple-100 text-purple-700';
      case 'RUNTIME_ERROR': return 'bg-red-100 text-red-700';
      case 'COMPILATION_ERROR': return 'bg-red-100 text-red-700';
      case 'PENDING':
      case 'RUNNING': return 'bg-blue-100 text-blue-700';
      default: return 'bg-gray-100 text-gray-700';
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">
            <h1 className="text-2xl font-bold text-gray-900">My Submissions</h1>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Submissions Table */}
        <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
          {isLoading ? (
            <div className="p-8 text-center">
              <div className="animate-spin rounded-full h-12 w-12 border-4 border-primary-600 border-t-transparent mx-auto"></div>
              <p className="mt-4 text-gray-500">Loading submissions...</p>
            </div>
          ) : data?.data?.content?.length === 0 ? (
            <div className="p-8 text-center text-gray-500">
              <svg className="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
              </svg>
              <h3 className="mt-2 text-sm font-medium text-gray-900">No submissions found</h3>
              <p className="mt-1 text-sm text-gray-500">Start solving problems to see your submissions here.</p>
              <button className="mt-4 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors">
                Browse Problems
              </button>
            </div>
          ) : (
            <>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">#</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Problem</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Language</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Verdict</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Score</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Time</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Memory</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Submitted</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-200">
                    {data?.data?.content?.map((sub: any, index: number) => (
                      <tr key={sub.submissionId} className="hover:bg-gray-50">
                        <td className="px-6 py-4 text-sm text-gray-900">
                          {(page * size) + index + 1}
                        </td>
                        <td className="px-6 py-4">
                          <Link to={`/problems/${sub.problemSlug}`} className="font-medium text-gray-900 hover:text-primary-600">
                            {sub.problemTitle || `#${sub.submissionId}`}
                          </Link>
                          {sub.problemSlug && <p className="text-xs text-gray-500 font-mono">{sub.problemSlug}</p>}
                        </td>
                        <td className="px-6 py-4 text-sm font-mono text-gray-600">{sub.languageName || '-'}</td>
                        <td className="px-6 py-4">
                          <span className={`px-2 py-1 rounded-full text-xs font-medium ${getStatusColor(sub.verdict || sub.status)}`}>
                            {sub.verdict || sub.status}
                          </span>
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-900">{sub.score}</td>
                        <td className="px-6 py-4 text-sm text-gray-500">{sub.executionTimeMs != null ? `${sub.executionTimeMs} ms` : '-'}</td>
                        <td className="px-6 py-4 text-sm text-gray-500">{sub.memoryUsedKb != null ? `${(sub.memoryUsedKb / 1024).toFixed(1)} MB` : '-'}</td>
                        <td className="px-6 py-4 text-sm text-gray-500">{sub.submittedAt ? new Date(sub.submittedAt).toLocaleString() : '-'}</td>
                        <td className="px-6 py-4">
                          <button className="px-3 py-1 text-sm text-primary-600 hover:text-primary-700 font-medium">
                            View
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              {/* Pagination */}
              {data && data.data.totalPages > 1 && (
                <div className="px-6 py-4 border-t border-gray-200">
                  <div className="flex items-center justify-between">
                    <p className="text-sm text-gray-700">
                      Showing {(page * size) + 1} to {Math.min((page + 1) * size, data.data.totalElements)} of {data.data.totalElements} submissions
                    </p>
                    <div className="flex gap-2">
                      <button
                        onClick={() => updateParams({ page: String(page - 1) })}
                        disabled={page === 0}
                        className="px-3 py-1 border border-gray-300 rounded-lg text-sm disabled:opacity-50 disabled:cursor-not-allowed hover:bg-gray-50"
                      >
                        Previous
                      </button>
                      <button
                        onClick={() => updateParams({ page: String(page + 1) })}
                        disabled={page >= data.data.totalPages - 1}
                        className="px-3 py-1 border border-gray-300 rounded-lg text-sm disabled:opacity-50 disabled:cursor-not-allowed hover:bg-gray-50"
                      >
                        Next
                      </button>
                    </div>
                  </div>
                </div>
              )}
            </>
          )}
        </div>
      </main>
    </div>
  );
};

export default Submissions;
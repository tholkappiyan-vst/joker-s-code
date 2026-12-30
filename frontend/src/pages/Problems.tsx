import React from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';
import { useAuthStore } from '../store/authStore';

const Problems: React.FC = () => {
  const { user } = useAuthStore();
  const isAuthorOrAdmin = user?.roles?.some((r: string) => ['ADMIN', 'SUPERADMIN', 'AUTHOR'].includes(r));
  const [searchParams, setSearchParams] = useSearchParams();

  const page = parseInt(searchParams.get('page') || '0');
  const size = parseInt(searchParams.get('size') || '20');
  const search = searchParams.get('search') || '';
  const difficulty = searchParams.get('difficulty') || '';
  const tag = searchParams.get('tag') || '';

  const { data, isLoading } = useQuery({
    queryKey: ['problems', { page, size, search, difficulty, tag }],
    queryFn: () => apiHelpers.problems.list({ page, size, search, difficulty, tagId: tag ? parseInt(tag) : undefined }),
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

  const difficulties = ['EASY', 'MEDIUM', 'HARD'];

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">
            <h1 className="text-2xl font-bold text-gray-900">Problems</h1>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Filters */}
        <div className="bg-white rounded-xl border border-gray-200 p-6 mb-6">
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <div className="lg:col-span-2 relative">
              <input
                type="text"
                value={search}
                onChange={(e) => updateParams({ search: e.target.value })}
                placeholder="Search problems by title, slug..."
                className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              />
              <svg className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
              </svg>
            </div>

            <select
              value={difficulty}
              onChange={(e) => updateParams({ difficulty: e.target.value })}
              className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
            >
              <option value="">All Difficulties</option>
              {difficulties.map((d) => (
                <option key={d} value={d}>{d}</option>
              ))}
            </select>

            <select
              value={tag}
              onChange={(e) => updateParams({ tag: e.target.value })}
              className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
            >
              <option value="">All Tags</option>
              <option value="1">Arrays</option>
              <option value="2">Strings</option>
              <option value="3">Dynamic Programming</option>
            </select>
          </div>
        </div>

        {/* Problems Table */}
        <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
          {isLoading ? (
            <div className="p-8 text-center">
              <div className="animate-spin rounded-full h-12 w-12 border-4 border-primary-600 border-t-transparent mx-auto"></div>
              <p className="mt-4 text-gray-500">Loading problems...</p>
            </div>
          ) : data?.data?.content?.length === 0 ? (
            <div className="p-8 text-center text-gray-500">
              <p>No problems found matching your filters.</p>
            </div>
          ) : (
            <>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">#</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Problem</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Difficulty</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Tags</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Score</th>
                      {isAuthorOrAdmin && (
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Test Cases</th>
                      )}
                      {isAuthorOrAdmin && (
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                      )}
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-200">
                    {data?.data?.content?.map((problem: any, index: number) => (
                      <tr key={problem.problemId} className="hover:bg-gray-50 transition-colors">
                        <td className="px-6 py-4 text-sm text-gray-900">
                          {(page * size) + index + 1}
                        </td>
                        <td className="px-6 py-4">
                          <Link to={`/problems/${problem.slug}`} className="font-medium text-gray-900 hover:text-primary-600">
                            {problem.title}
                          </Link>
                          <p className="text-xs text-gray-500 font-mono">{problem.slug}</p>
                        </td>
                        <td className="px-6 py-4">
                          <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                            problem.difficulty === 'EASY' ? 'bg-green-100 text-green-700' :
                            problem.difficulty === 'MEDIUM' ? 'bg-yellow-100 text-yellow-700' :
                            'bg-red-100 text-red-700'
                          }`}>
                            {problem.difficulty}
                          </span>
                        </td>
                        <td className="px-6 py-4">
                          <div className="flex flex-wrap gap-1">
                            {problem.tags?.slice(0, 3).map((tag: any) => (
                              <span key={tag.tagId} className="px-2 py-0.5 bg-gray-100 text-gray-600 rounded text-xs">
                                {tag.tagName}
                              </span>
                            ))}
                            {problem.tags && problem.tags.length > 3 && (
                              <span className="px-2 py-0.5 bg-gray-100 text-gray-500 rounded text-xs">
                                +{problem.tags.length - 3}
                              </span>
                            )}
                          </div>
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-900">
                          {problem.maxScore || 0} pts
                        </td>
                        {isAuthorOrAdmin && (
                          <td className="px-6 py-4 text-sm text-gray-500">
                            {problem.sampleTestcaseCount + problem.hiddenTestcaseCount} cases
                          </td>
                        )}
                        {isAuthorOrAdmin && (
                          <td className="px-6 py-4">
                            <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                              problem.status === 'PUBLISHED' ? 'bg-green-100 text-green-700' :
                              problem.status === 'DRAFT' ? 'bg-yellow-100 text-yellow-700' :
                              'bg-gray-100 text-gray-700'
                            }`}>
                              {problem.status}
                            </span>
                          </td>
                        )}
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
                      Showing {(page * size) + 1} to {Math.min((page + 1) * size, data.data.totalElements)} of {data.data.totalElements} problems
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

export default Problems;
import React, { useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';
import { useAuthStore } from '../store/authStore';

const ProblemDetail: React.FC = () => {
  const { slug } = useParams<{ slug: string }>();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuthStore();

  const [activeTab, setActiveTab] = useState<'description' | 'submissions' | 'editor'>('description');

  const { data: problem, isLoading, error } = useQuery({
    queryKey: ['problem', slug],
    queryFn: () => apiHelpers.problems.get(slug!),
    enabled: !!slug,
  });

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-4 border-primary-600 border-t-transparent"></div>
      </div>
    );
  }

  if (error || !problem) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center p-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-4">Problem Not Found</h1>
          <Link to="/problems" className="text-primary-600 hover:underline">Back to Problems</Link>
        </div>
      </div>
    );
  }

  const p = problem.data;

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
                <p className="text-sm text-gray-500">Problem</p>
                <h1 className="text-xl font-bold text-gray-900">{p.title}</h1>
              </div>
            </div>

            <div className="flex items-center gap-3">
              <span className={`px-3 py-1 rounded-full text-sm font-medium ${
                p.difficulty === 'EASY' ? 'bg-green-100 text-green-700' :
                p.difficulty === 'MEDIUM' ? 'bg-yellow-100 text-yellow-700' :
                'bg-red-100 text-red-700'
              }`}>
                {p.difficulty}
              </span>
              <span className="px-3 py-1 rounded-full text-sm font-medium bg-gray-100 text-gray-700">
                {p.acceptanceRate?.toFixed(1) || 0}% AC
              </span>
              {isAuthenticated && (
                <button
                  onClick={() => setActiveTab('editor')}
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
                >
                  Solve
                </button>
              )}
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Tabs */}
        <div className="border-b border-gray-200 mb-6">
          <nav className="flex gap-8" aria-label="Tabs">
            <button
              onClick={() => setActiveTab('description')}
              className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
                activeTab === 'description'
                  ? 'border-primary-600 text-primary-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700'
              }`}
            >
              Description
            </button>
            {isAuthenticated && (
              <button
                onClick={() => setActiveTab('editor')}
                className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
                  activeTab === 'editor'
                    ? 'border-primary-600 text-primary-600'
                    : 'border-transparent text-gray-500 hover:text-gray-700'
                }`}
              >
                Code Editor
              </button>
            )}
            <button
              onClick={() => setActiveTab('submissions')}
              className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
                activeTab === 'submissions'
                  ? 'border-primary-600 text-primary-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700'
              }`}
            >
              Submissions
            </button>
          </nav>
        </div>

        {/* Tab Content */}
        {activeTab === 'description' && (
          <div className="prose prose-lg max-w-none">
            <div className="mb-6 flex flex-wrap gap-2">
              {p.tags?.map((tag: any) => (
                <span key={tag.tagId} className="px-3 py-1 bg-primary-50 text-primary-700 rounded-full text-sm">
                  {tag.name}
                </span>
              ))}
            </div>

            <div dangerouslySetInnerHTML={{ __html: p.description }} />

            {p.constraints && (
              <div className="mt-8 pt-6 border-t border-gray-200">
                <h2 className="text-xl font-semibold text-gray-900 mb-4">Constraints</h2>
                <div dangerouslySetInnerHTML={{ __html: p.constraints }} />
              </div>
            )}

            {p.samples && p.samples.length > 0 && (
              <div className="mt-8 pt-6 border-t border-gray-200">
                <h2 className="text-xl font-semibold text-gray-900 mb-4">Sample I/O</h2>
                <div className="space-y-4">
                  {p.samples.map((sample: any, idx: number) => (
                    <div key={idx} className="border border-gray-200 rounded-lg overflow-hidden">
                      <div className="bg-gray-50 px-4 py-2 border-b border-gray-200 flex items-center justify-between">
                        <span className="font-medium">Sample {idx + 1}</span>
                      </div>
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-0">
                        <div className="p-4">
                          <p className="text-sm text-gray-500 mb-2">Input</p>
                          <pre className="bg-gray-900 text-green-300 p-4 rounded-b-none text-sm overflow-x-auto font-mono">
                            {sample.input}
                          </pre>
                        </div>
                        <div className="p-4 border-l border-gray-200">
                          <p className="text-sm text-gray-500 mb-2">Output</p>
                          <pre className="bg-gray-900 text-yellow-300 p-4 rounded-b-none text-sm overflow-x-auto font-mono">
                            {sample.output}
                          </pre>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            )}

            <div className="mt-8 pt-6 border-t border-gray-200 text-sm text-gray-500">
              <p>Time Limit: {p.timeLimit} ms</p>
              <p>Memory Limit: {p.memoryLimit} MB</p>
              <p>Created: {new Date(p.createdAt).toLocaleDateString()}</p>
            </div>
          </div>
        )}

        {activeTab === 'editor' && (
          <div className="h-[70vh]">
            <iframe
              src={`/editor/${p.problemId}`}
              className="w-full h-full border-0 rounded-xl"
              title="Code Editor"
            ></iframe>
          </div>
        )}

        {activeTab === 'submissions' && (
          <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
            <div className="p-6 border-b border-gray-200">
              <h2 className="text-lg font-semibold text-gray-900">All Submissions</h2>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">#</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">User</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Language</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Score</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Time</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Memory</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Submitted</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {p.recentSubmissions?.length === 0 ? (
                    <tr>
                      <td colSpan={8} className="px-6 py-12 text-center text-gray-500">
                        No submissions yet
                      </td>
                    </tr>
                  ) : (
                    p.recentSubmissions?.map((sub: any, idx: number) => (
                      <tr key={sub.submissionId} className="hover:bg-gray-50">
                        <td className="px-6 py-4 text-sm text-gray-900">{idx + 1}</td>
                        <td className="px-6 py-4">
                          <Link to={`/profile/${sub.username}`} className="font-medium text-gray-900 hover:text-primary-600">
                            {sub.username}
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
                        <td className="px-6 py-4 text-sm text-gray-500">
                          {new Date(sub.submittedAt).toLocaleString()}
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

export default ProblemDetail;
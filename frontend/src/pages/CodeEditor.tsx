import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import Editor from '@monaco-editor/react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';
import { toast } from 'react-hot-toast';

const LANGUAGE_MAP: Record<string, string> = {
  'python3': 'python',
  'java': 'java',
  'cpp': 'cpp',
  'c': 'c',
  'javascript': 'javascript',
  'typescript': 'typescript',
  'go': 'go',
  'rust': 'rust',
};

const DEFAULT_CODE: Record<string, string> = {
  'python3': `def solve():\n    # Write your solution here\n    pass\n\nif __name__ == "__main__":\n    solve()`,
  'java': `import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        // Write your solution here\n        sc.close();\n    }\n}`,
  'cpp': `#include <bits/stdc++.h>\nusing namespace std;\n\nint main() {\n    ios::sync_with_stdio(false);\n    cin.tie(nullptr);\n    // Write your solution here\n    return 0;\n}`,
  'c': `#include <stdio.h>\n\nint main() {\n    // Write your solution here\n    return 0;\n}`,
  'javascript': `function solve() {\n    // Write your solution here\n}\n\nsolve();`,
  'typescript': `function solve(): void {\n    // Write your solution here\n}\n\nsolve();`,
  'go': `package main\n\nimport "fmt"\n\nfunc main() {\n    // Write your solution here\n}`,
  'rust': `use std::io;\n\nfn main() {\n    // Write your solution here\n}`,
};

interface TestcaseResult {
  testcaseId: number;
  status: string;
  timeMs: number;
  memoryKb: number;
  output: string;
  expectedOutput: string;
  error?: string;
}

interface SubmissionResult {
  submissionId: string;
  status: string;
  score: number;
  timeMs: number;
  memoryKb: number;
  testcaseResults: TestcaseResult[];
}

const CodeEditor: React.FC = () => {
  const { problemId } = useParams<{ problemId: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [language, setLanguage] = useState('python3');
  const [code, setCode] = useState(DEFAULT_CODE.python3);
  const [isRunning, setIsRunning] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [runResult, setRunResult] = useState<SubmissionResult | null>(null);
  const [submissionResult, setSubmissionResult] = useState<SubmissionResult | null>(null);
  const [customInput, setCustomInput] = useState('');
  const [activeTab, setActiveTab] = useState<'code' | 'run' | 'submit'>('code');

  const { data: problem } = useQuery({
    queryKey: ['problem', problemId],
    queryFn: () => apiHelpers.problems.get(problemId!),
    enabled: !!problemId,
  });

  const runMutation = useMutation({
    mutationFn: ({ sourceCode, languageId, customInput }: { sourceCode: string; languageId: number; customInput?: string }) =>
      apiHelpers.problems.run(problemId!, { sourceCode, languageId, customInput }),
    onSuccess: (data) => {
      setRunResult(data.data);
      setActiveTab('run');
    },
    onError: (error: any) => {
      toast.error(error.response?.data?.message || 'Run failed');
    },
  });

  const submitMutation = useMutation({
    mutationFn: ({ sourceCode, languageId }: { sourceCode: string; languageId: number }) =>
      apiHelpers.problems.submit(problemId!, { sourceCode, languageId, verifiedRunId: 0 }),
    onSuccess: (data) => {
      setSubmissionResult(data.data);
      setActiveTab('submit');
      queryClient.invalidateQueries({ queryKey: ['submissions'] });
    },
    onError: (error: any) => {
      toast.error(error.response?.data?.message || 'Submit failed');
    },
  });

  useEffect(() => {
    if (problem) {
      const supportedLang = problem.data.supportedLanguages?.find((l: any) =>
        DEFAULT_CODE[l.slug] !== undefined
      );
      if (supportedLang) {
        setLanguage(supportedLang.slug);
        setCode(DEFAULT_CODE[supportedLang.slug]);
      }
    }
  }, [problem]);

  const getLanguageId = (lang: string): number => {
    const map: Record<string, number> = { 'python3': 1, 'java': 2, 'cpp': 3, 'c': 4, 'javascript': 5, 'typescript': 6, 'go': 7, 'rust': 8 };
    return map[lang] || 1;
  };

  const handleRun = useCallback(() => {
    if (!code.trim()) {
      toast.error('Please write some code first');
      return;
    }
    setIsRunning(true);
    runMutation.mutate({ sourceCode: code, languageId: getLanguageId(language), customInput }, {
      onSettled: () => setIsRunning(false),
    });
  }, [code, language, customInput, runMutation]);

  const handleSubmit = useCallback(() => {
    if (!code.trim()) {
      toast.error('Please write some code first');
      return;
    }
    setIsSubmitting(true);
    submitMutation.mutate({ sourceCode: code, languageId: getLanguageId(language) }, {
      onSettled: () => setIsSubmitting(false),
    });
  }, [code, language, submitMutation]);

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'ACCEPTED': return 'text-green-600 bg-green-100';
      case 'WRONG_ANSWER': return 'text-red-600 bg-red-100';
      case 'TIME_LIMIT_EXCEEDED': return 'text-orange-600 bg-orange-100';
      case 'MEMORY_LIMIT_EXCEEDED': return 'text-purple-600 bg-purple-100';
      case 'RUNTIME_ERROR': return 'text-red-600 bg-red-100';
      case 'COMPILATION_ERROR': return 'text-red-600 bg-red-100';
      case 'PENDING':
      case 'RUNNING': return 'text-blue-600 bg-blue-100';
      default: return 'text-gray-600 bg-gray-100';
    }
  };

  const renderResultPanel = () => {
    const result = activeTab === 'run' ? runResult : submissionResult;
    if (!result) return null;

    return (
      <div className="bg-gray-50 border-t border-gray-200 p-4">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-lg font-semibold text-gray-900">
            {activeTab === 'run' ? 'Run Result' : 'Submission Result'}
          </h3>
          <span className={`px-3 py-1 rounded-full text-sm font-medium ${getStatusColor(result.status)}`}>
            {result.status}
          </span>
        </div>

        {result.status === 'COMPILATION_ERROR' && result.testcaseResults?.[0]?.error && (
          <div className="bg-red-50 border border-red-200 rounded-lg p-4 mb-4">
            <pre className="text-red-800 text-sm overflow-x-auto">{result.testcaseResults[0].error}</pre>
          </div>
        )}

        <div className="grid grid-cols-3 gap-4 mb-4">
          <div className="bg-white p-3 rounded-lg border">
            <p className="text-xs text-gray-500">Score</p>
            <p className="text-2xl font-bold text-gray-900">{result.score}%</p>
          </div>
          <div className="bg-white p-3 rounded-lg border">
            <p className="text-xs text-gray-500">Time</p>
            <p className="text-2xl font-bold text-gray-900">{result.timeMs} ms</p>
          </div>
          <div className="bg-white p-3 rounded-lg border">
            <p className="text-xs text-gray-500">Memory</p>
            <p className="text-2xl font-bold text-gray-900">{(result.memoryKb / 1024).toFixed(1)} MB</p>
          </div>
        </div>

        {result.testcaseResults && result.testcaseResults.length > 0 && (
          <div className="space-y-2 max-h-64 overflow-y-auto">
            <h4 className="text-sm font-medium text-gray-700">Test Cases</h4>
            {result.testcaseResults.map((tc, idx) => (
              <div key={idx} className="bg-white border rounded-lg p-3">
                <div className="flex items-center justify-between mb-2">
                  <span className="text-sm font-medium">Test Case {tc.testcaseId}</span>
                  <span className={`px-2 py-0.5 rounded text-xs font-medium ${getStatusColor(tc.status)}`}>
                    {tc.status}
                  </span>
                </div>
                <div className="grid grid-cols-2 gap-2 text-xs">
                  <div>
                    <p className="text-gray-500">Time</p>
                    <p className="font-mono">{tc.timeMs} ms</p>
                  </div>
                  <div>
                    <p className="text-gray-500">Memory</p>
                    <p className="font-mono">{(tc.memoryKb / 1024).toFixed(1)} MB</p>
                  </div>
                </div>
                {tc.status !== 'ACCEPTED' && (
                  <div className="mt-2 space-y-1">
                    <p className="text-gray-500 text-xs">Expected:</p>
                    <pre className="bg-gray-100 p-2 rounded text-xs overflow-x-auto max-h-16">{tc.expectedOutput}</pre>
                    <p className="text-gray-500 text-xs">Got:</p>
                    <pre className="bg-gray-100 p-2 rounded text-xs overflow-x-auto max-h-16">{tc.output}</pre>
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    );
  };

  if (!problem) {
    return (
      <div className="flex items-center justify-center h-screen">
        <div className="animate-spin rounded-full h-12 w-12 border-4 border-primary-600 border-t-transparent"></div>
      </div>
    );
  }

  const supportedLanguages = problem.data.supportedLanguages || [];

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-200 sticky top-0 z-40">
        <div className="max-w-full mx-auto px-4">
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
                <h1 className="text-xl font-bold text-gray-900">{problem.data.title}</h1>
              </div>
            </div>

            <div className="flex items-center gap-3">
              <select
                value={language}
                onChange={(e) => {
                  setLanguage(e.target.value);
                  setCode(DEFAULT_CODE[e.target.value] || '');
                }}
                className="px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              >
                {supportedLanguages.map((lang: any) => (
                  <option key={lang.slug} value={lang.slug}>
                    {lang.name} ({lang.slug})
                  </option>
                ))}
              </select>

              <button
                onClick={handleRun}
                disabled={isRunning || isSubmitting}
                className="px-4 py-2 bg-blue-600 text-white rounded-lg font-medium hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors flex items-center gap-2"
              >
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M14.752 11.168l-3.197-2.132A1 1 0 0010 9.87v4.263a1 1 0 001.555.832l3.197-2.132a1 1 0 000-1.664z" />
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                {isRunning ? 'Running...' : 'Run Code'}
              </button>

              <button
                onClick={handleSubmit}
                disabled={isRunning || isSubmitting}
                className="px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors flex items-center gap-2"
              >
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                </svg>
                {isSubmitting ? 'Submitting...' : 'Submit'}
              </button>
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-full mx-auto px-4 py-4">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
          {/* Editor Panel */}
          <div className="lg:col-span-2 flex flex-col h-[calc(100vh-140px)] min-h-[500px]">
            <Editor
              height="100%"
              language={LANGUAGE_MAP[language] || 'python'}
              theme="vs-dark"
              value={code}
              onChange={(value) => setCode(value || '')}
              options={{
                minimap: { enabled: false },
                fontSize: 14,
                lineNumbers: 'on',
                scrollBeyondLastLine: false,
                automaticLayout: true,
                tabSize: 4,
                wordWrap: 'on',
                bracketPairColorization: { enabled: true },
                guides: { bracketPairs: true },
              }}
            />

            {renderResultPanel()}
          </div>

          {/* Sidebar */}
          <div className="lg:col-span-1 space-y-4">
            {/* Problem Description */}
            <div className="bg-white rounded-xl border border-gray-200 p-6 max-h-[calc(100vh-140px)] overflow-y-auto">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Problem</h3>
              <div className="prose prose-sm max-w-none text-gray-700">
                <div dangerouslySetInnerHTML={{ __html: problem.data.description }} />
              </div>

              {problem.data.constraints && (
                <div className="mt-6 pt-4 border-t border-gray-200">
                  <h4 className="font-medium text-gray-900 mb-2">Constraints</h4>
                  <div className="prose prose-sm max-w-none text-gray-700">
                    <div dangerouslySetInnerHTML={{ __html: problem.data.constraints }} />
                  </div>
                </div>
              )}

              <div className="mt-4 pt-4 border-t border-gray-200">
                <h4 className="font-medium text-gray-900 mb-2">Tags</h4>
                <div className="flex flex-wrap gap-2">
                  {problem.data.tags?.map((tag: any) => (
                    <span key={tag.tagId} className="px-2 py-1 bg-primary-50 text-primary-700 rounded-full text-xs">
                      {tag.name}
                    </span>
                  ))}
                </div>
              </div>
            </div>

            {/* Custom Input for Run */}
            <div className="bg-white rounded-xl border border-gray-200 p-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Custom Input</h3>
              <textarea
                value={customInput}
                onChange={(e) => setCustomInput(e.target.value)}
                placeholder="Enter custom input for testing..."
                className="w-full h-32 p-3 border border-gray-300 rounded-lg font-mono text-sm resize-none focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              />
              <p className="text-xs text-gray-500 mt-2">This input will be used when you click "Run Code"</p>
            </div>

            {/* Sample I/O */}
            {problem.data.samples && problem.data.samples.length > 0 && (
              <div className="bg-white rounded-xl border border-gray-200 p-6">
                <h3 className="text-lg font-semibold text-gray-900 mb-4">Sample I/O</h3>
                <div className="space-y-4">
                  {problem.data.samples.map((sample: any, idx: number) => (
                    <div key={idx} className="border border-gray-200 rounded-lg overflow-hidden">
                      <div className="bg-gray-50 px-3 py-2 border-b border-gray-200 flex items-center justify-between">
                        <span className="font-medium text-sm">Sample {idx + 1}</span>
                      </div>
                      <div className="grid grid-cols-2 gap-0">
                        <div className="p-3">
                          <p className="text-xs text-gray-500 mb-1">Input</p>
                          <pre className="bg-gray-900 text-green-300 p-3 rounded text-sm overflow-x-auto max-h-32 font-mono">
                            {sample.input}
                          </pre>
                        </div>
                        <div className="p-3 border-l border-gray-200">
                          <p className="text-xs text-gray-500 mb-1">Output</p>
                          <pre className="bg-gray-900 text-yellow-300 p-3 rounded text-sm overflow-x-auto max-h-32 font-mono">
                            {sample.output}
                          </pre>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default CodeEditor;
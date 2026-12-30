import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import Editor from '@monaco-editor/react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { apiHelpers } from '../services/api';
import { toast } from 'react-hot-toast';

const getMonacoLanguage = (langName: string): string => {
  const lower = langName.toLowerCase();
  if (lower.includes('python')) return 'python';
  if (lower.includes('java') && !lower.includes('javascript')) return 'java';
  if (lower.includes('c++') || lower.includes('cpp')) return 'cpp';
  if (lower.includes('typescript')) return 'typescript';
  if (lower.includes('javascript')) return 'javascript';
  if (lower.includes('go') || lower.includes('golang')) return 'go';
  if (lower.includes('rust')) return 'rust';
  if (lower === 'c') return 'c';
  return 'plaintext';
};

const getDefaultCode = (langName: string): string => {
  const monaco = getMonacoLanguage(langName);
  const defaults: Record<string, string> = {
    'python': `def solve():\n    # Write your solution here\n    pass\n\nif __name__ == "__main__":\n    solve()`,
    'java': `import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        // Write your solution here\n        sc.close();\n    }\n}`,
    'cpp': `#include <bits/stdc++.h>\nusing namespace std;\n\nint main() {\n    ios::sync_with_stdio(false);\n    cin.tie(nullptr);\n    // Write your solution here\n    return 0;\n}`,
    'c': `#include <stdio.h>\n\nint main() {\n    // Write your solution here\n    return 0;\n}`,
    'javascript': `function solve() {\n    // Write your solution here\n}\n\nsolve();`,
    'typescript': `function solve(): void {\n    // Write your solution here\n}\n\nsolve();`,
    'go': `package main\n\nimport "fmt"\n\nfunc main() {\n    // Write your solution here\n}`,
    'rust': `use std::io;\n\nfn main() {\n    // Write your solution here\n}`,
  };
  return defaults[monaco] || '// Write your solution here\n';
};

interface Language {
  languageId: number;
  languageName: string;
  judge0LanguageId: number;
  version: string;
  isActive: boolean;
}

interface RunResult {
  runId: number;
  status: string;
  stdout: string;
  stderr: string;
  executionTimeMs: number;
  memoryUsedKb: number;
  passedAllSamples: boolean;
  sourceHash: string;
}

interface SubmitResult {
  submissionId: number;
  status: string;
  verdict: string;
  score: number;
  executionTimeMs: number;
  memoryUsedKb: number;
  submittedAt: string;
  completedAt: string;
}

const CodeEditor: React.FC = () => {
  const { problemId: slug } = useParams<{ problemId: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [languageName, setLanguageName] = useState('Python');
  const [languageId, setLanguageId] = useState<number>(0);
  const [code, setCode] = useState(getDefaultCode('Python'));
  const [isRunning, setIsRunning] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [runResult, setRunResult] = useState<RunResult | null>(null);
  const [submitResult, setSubmitResult] = useState<SubmitResult | null>(null);
  const [customInput, setCustomInput] = useState('');
  const [activePanel, setActivePanel] = useState<'none' | 'run' | 'submit'>('none');

  const { data: problem } = useQuery({
    queryKey: ['problem', slug],
    queryFn: () => apiHelpers.problems.get(slug!),
    enabled: !!slug,
  });

  const { data: languages } = useQuery({
    queryKey: ['languages'],
    queryFn: () => apiHelpers.languages.list(),
  });

  const availableLanguages: Language[] = React.useMemo(() => {
    if (problem?.data?.supportedLanguages && problem.data.supportedLanguages.length > 0) {
      return problem.data.supportedLanguages;
    }
    return languages?.data || [];
  }, [languages, problem]);

  const runMutation = useMutation({
    mutationFn: ({ sourceCode, langId, customInput }: { sourceCode: string; langId: number; customInput?: string }) =>
      apiHelpers.problems.run(slug!, { sourceCode, languageId: langId, customInput }),
    onSuccess: (data) => {
      setRunResult(data.data);
      setActivePanel('run');
    },
    onError: (error: any) => {
      toast.error(error.response?.data?.message || 'Run failed');
    },
  });

  const submitMutation = useMutation({
    mutationFn: ({ sourceCode, langId, verifiedRunId }: { sourceCode: string; langId: number; verifiedRunId: number }) =>
      apiHelpers.problems.submit(slug!, { sourceCode, languageId: langId, verifiedRunId }),
    onSuccess: (data) => {
      setSubmitResult(data.data);
      setActivePanel('submit');
      queryClient.invalidateQueries({ queryKey: ['submissions'] });
    },
    onError: (error: any) => {
      toast.error(error.response?.data?.message || 'Submit failed');
    },
  });

  useEffect(() => {
    if (availableLanguages.length > 0) {
      const defaultLang = availableLanguages.find((l: Language) => getDefaultCode(l.languageName) !== '// Write your solution here\n');
      if (defaultLang) {
        setLanguageName(defaultLang.languageName);
        setLanguageId(defaultLang.languageId);
        setCode(getDefaultCode(defaultLang.languageName));
      } else {
        setLanguageName(availableLanguages[0].languageName);
        setLanguageId(availableLanguages[0].languageId);
        setCode(getDefaultCode(availableLanguages[0].languageName));
      }
    }
  }, [availableLanguages]);

  const handleRun = useCallback(() => {
    if (!code.trim()) {
      toast.error('Please write some code first');
      return;
    }
    setIsRunning(true);
    runMutation.mutate({ sourceCode: code, langId: languageId, customInput }, {
      onSettled: () => setIsRunning(false),
    });
  }, [code, languageId, customInput, runMutation]);

  const handleSubmit = useCallback(() => {
    if (!code.trim()) {
      toast.error('Please write some code first');
      return;
    }
    setIsSubmitting(true);
    const verifiedRunId = runResult?.runId || 0;
    submitMutation.mutate({ sourceCode: code, langId: languageId, verifiedRunId }, {
      onSettled: () => setIsSubmitting(false),
    });
  }, [code, languageId, runResult, submitMutation]);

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

  const renderRunPanel = () => {
    if (!runResult) return null;
    return (
      <div className="bg-gray-50 border-t border-gray-200 p-4">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-lg font-semibold text-gray-900">Run Result</h3>
          <span className={`px-3 py-1 rounded-full text-sm font-medium ${getStatusColor(runResult.status)}`}>
            {runResult.passedAllSamples ? 'All Samples Passed' : runResult.status}
          </span>
        </div>

        <div className="grid grid-cols-2 gap-4 mb-4">
          <div className="bg-white p-3 rounded-lg border">
            <p className="text-xs text-gray-500">Time</p>
            <p className="text-2xl font-bold text-gray-900">{runResult.executionTimeMs?.toFixed(1) || 0} ms</p>
          </div>
          <div className="bg-white p-3 rounded-lg border">
            <p className="text-xs text-gray-500">Memory</p>
            <p className="text-2xl font-bold text-gray-900">{((runResult.memoryUsedKb || 0) / 1024).toFixed(1)} MB</p>
          </div>
        </div>

        {runResult.stdout && (
          <div className="mb-4">
            <p className="text-xs text-gray-500 mb-1">Output</p>
            <pre className="bg-gray-900 text-green-300 p-3 rounded text-sm overflow-x-auto max-h-32 font-mono">{runResult.stdout}</pre>
          </div>
        )}

        {runResult.stderr && (
          <div>
            <p className="text-xs text-gray-500 mb-1">Error</p>
            <pre className="bg-red-50 border border-red-200 p-3 rounded text-sm overflow-x-auto max-h-32 text-red-800 font-mono">{runResult.stderr}</pre>
          </div>
        )}
      </div>
    );
  };

  const renderSubmitPanel = () => {
    if (!submitResult) return null;
    return (
      <div className="bg-gray-50 border-t border-gray-200 p-4">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-lg font-semibold text-gray-900">Submission Result</h3>
          <span className={`px-3 py-1 rounded-full text-sm font-medium ${getStatusColor(submitResult.verdict || submitResult.status)}`}>
            {submitResult.verdict || submitResult.status}
          </span>
        </div>

        <div className="grid grid-cols-3 gap-4 mb-4">
          <div className="bg-white p-3 rounded-lg border">
            <p className="text-xs text-gray-500">Score</p>
            <p className="text-2xl font-bold text-gray-900">{submitResult.score}</p>
          </div>
          <div className="bg-white p-3 rounded-lg border">
            <p className="text-xs text-gray-500">Time</p>
            <p className="text-2xl font-bold text-gray-900">{submitResult.executionTimeMs?.toFixed(1) || 0} ms</p>
          </div>
          <div className="bg-white p-3 rounded-lg border">
            <p className="text-xs text-gray-500">Memory</p>
            <p className="text-2xl font-bold text-gray-900">{((submitResult.memoryUsedKb || 0) / 1024).toFixed(1)} MB</p>
          </div>
        </div>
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
                value={languageId}
                onChange={(e) => {
                  const id = Number(e.target.value);
                  const lang = availableLanguages.find((l: Language) => l.languageId === id);
                  if (lang) {
                    setLanguageName(lang.languageName);
                    setLanguageId(lang.languageId);
                    setCode(getDefaultCode(lang.languageName));
                  }
                }}
                className="px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              >
                {availableLanguages.map((lang: Language) => (
                  <option key={lang.languageId} value={lang.languageId}>
                    {lang.languageName} {lang.version ? `(${lang.version})` : ''}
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
              language={getMonacoLanguage(languageName)}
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

            {activePanel === 'run' && renderRunPanel()}
            {activePanel === 'submit' && renderSubmitPanel()}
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

              <div className="mt-4 pt-4 border-t border-gray-200 text-sm text-gray-500">
                <p>Time Limit: {problem.data.timeLimitMs} ms</p>
                <p>Memory Limit: {problem.data.memoryLimitMb} MB</p>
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
          </div>
        </div>
      </div>
    </div>
  );
};

export default CodeEditor;
